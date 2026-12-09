package com.prueba1.api1.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.prueba1.api1.model.DetallePedido;
import com.prueba1.api1.model.EstadoPedido;
import com.prueba1.api1.model.Pedido;
import com.prueba1.api1.model.PedidoParaLlevar;
import com.prueba1.api1.model.Productos;
import com.prueba1.api1.repository.CocinaRepository;
import com.prueba1.api1.repository.PedidoRepository;
import com.prueba1.api1.repository.ProductosRepository;
import com.prueba1.api1.request.DetallePedidoRequest;
import com.prueba1.api1.request.PedidoFormularioRequest;
import com.prueba1.api1.request.PedidoParaLlevarRequest;
import com.prueba1.api1.request.PedidoPresencialRequest;

@Service
public class PedidoService {

    private static final int CANTIDAD_MAXIMA = 99;

    private final PedidoRepository pedidoRepository;
    private final ProductosRepository productosRepository;
    private final CocinaRepository cocinaRepository;

    public PedidoService(PedidoRepository pedidoRepository,
                         ProductosRepository productosRepository,
                         CocinaRepository cocinaRepository) {
        this.pedidoRepository = pedidoRepository;
        this.productosRepository = productosRepository;
        this.cocinaRepository = cocinaRepository;
    }

    // ---------- crear ----------

    @Transactional
    public Pedido crearParaLlevar(PedidoParaLlevarRequest req) {
        if (req == null) {
            throw badRequest("El pedido es obligatorio");
        }
        validarComunes(req.getNombreLugar(), req.getNombreCliente(), req.getExtras(), req.getDetalles());

        // el teléfono es opcional también en "para llevar"; si lo mandan se valida el formato
        if (req.getTelefonoCliente() != null && !req.getTelefonoCliente().isBlank()) {
            validarTelefono(req.getTelefonoCliente());
        }

        if (req.getHoraEntrega() == null) {
            throw badRequest("La hora de entrega es obligatoria en pedidos para llevar");
        }
        if (req.getHoraEntrega().isBefore(LocalDateTime.now())) {
            throw badRequest("La hora de entrega no puede estar en el pasado");
        }

        PedidoParaLlevar pedido = new PedidoParaLlevar();
        pedido.setHoraEntrega(req.getHoraEntrega());

        return armarYGuardar(pedido, req.getNombreLugar(), req.getNombreCliente(),
                req.getTelefonoCliente(), req.getExtras(), req.getDetalles());
    }



    // llena los datos comunes, calcula totales con los precios de la base y guarda
    private Pedido armarYGuardar(Pedido pedido, String nombreLugar, String nombreCliente,
                                 String telefono, BigDecimal extrasReq,
                                 List<DetallePedidoRequest> detalles) {

        pedido.setNombreLugar(nombreLugar.trim());
        pedido.setNombreCliente(nombreCliente.trim());
        pedido.setTelefonoCliente(telefono == null || telefono.isBlank() ? null : telefono.trim());
        pedido.setFechaPedido(LocalDateTime.now());
        pedido.setEstadoPedido(EstadoPedido.EnEspera);

        BigDecimal subtotal = BigDecimal.ZERO;

        for (DetallePedidoRequest item : detalles) {
            Productos producto = productosRepository.findById(item.getProductoId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND, "Producto no encontrado con id " + item.getProductoId()));

            // el precio sale de la base de datos, no de lo que mande la página
            BigDecimal precio = producto.getPrecio();
            BigDecimal subtotalItem = precio.multiply(BigDecimal.valueOf(item.getCantidad()));

            pedido.getDetalles().add(
                    new DetallePedido(item.getCantidad(), precio, subtotalItem, pedido, producto));
            subtotal = subtotal.add(subtotalItem);
        }

        BigDecimal extras = extrasReq == null ? BigDecimal.ZERO : extrasReq;

        pedido.setSubtotal(subtotal);
        pedido.setExtras(extras);
        pedido.setTotal(subtotal.add(extras));

        return pedidoRepository.save(pedido);
    }

    // ---------- modificar ----------

    // convierte el carrito del formulario (una fila por clic) en renglones con cantidad
    public List<DetallePedidoRequest> carritoADetalles(PedidoFormularioRequest req) {
        if (req == null || req.getProductos() == null || req.getProductos().isEmpty()) {
            throw badRequest("El carrito está vacío");
        }

        Map<Long, Integer> cantidades = new LinkedHashMap<>();
        for (PedidoFormularioRequest.ProductoCarrito item : req.getProductos()) {
            if (item == null || item.getNombre() == null || item.getNombre().isBlank()) {
                throw badRequest("Hay un producto sin nombre");
            }
            String nombre = item.getNombre().trim();
            Productos producto = productosRepository.findByNombreIgnoreCase(nombre)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND, "Producto no encontrado: " + nombre));
            cantidades.merge(producto.getId(), 1, Integer::sum);
        }

        List<DetallePedidoRequest> detalles = new ArrayList<>();
        cantidades.forEach((productoId, cantidad) -> {
            DetallePedidoRequest d = new DetallePedidoRequest();
            d.setProductoId(productoId);
            d.setCantidad(cantidad);
            detalles.add(d);
        });
        return detalles;
    }

    // edita el pedido en su lugar: mismo id, sigue en la cola de cocina
    @Transactional
    public Pedido modificarDesdeFormulario(Long id, PedidoFormularioRequest req) {
        if (req == null) {
            throw badRequest("El pedido es obligatorio");
        }
        Pedido pedido = obtenerPorId(id);

        if (pedido.getEstadoPedido() != EstadoPedido.EnEspera) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Solo se puede modificar un pedido en espera");
        }

        List<DetallePedidoRequest> detalles = carritoADetalles(req);

        // el lugar y los extras no vienen en el formulario: se conservan los actuales
        validarComunes(pedido.getNombreLugar(), req.getNombreCliente(), pedido.getExtras(), detalles);
        if (req.getTelefonoCliente() != null && !req.getTelefonoCliente().isBlank()) {
            validarTelefono(req.getTelefonoCliente());
        }

        pedido.setNombreCliente(req.getNombreCliente().trim());
        pedido.setTelefonoCliente(req.getTelefonoCliente() == null || req.getTelefonoCliente().isBlank()
                ? null : req.getTelefonoCliente().trim());

        // renglones activos actuales, por id de producto
        Map<Long, DetallePedido> activos = new HashMap<>();
        for (DetallePedido d : pedido.getDetalles()) {
            if (d.isActivo()) {
                activos.put(d.getProducto().getId(), d);
            }
        }

        Set<Long> enviados = new HashSet<>();
        for (DetallePedidoRequest item : detalles) {
            Long productoId = item.getProductoId();
            enviados.add(productoId);
            DetallePedido existente = activos.get(productoId);

            if (existente == null) {
                // producto nuevo en el pedido: precio actual de la base
                Productos producto = productosRepository.findById(productoId)
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND, "Producto no encontrado con id " + productoId));
                BigDecimal precio = producto.getPrecio();
                pedido.getDetalles().add(new DetallePedido(item.getCantidad(), precio,
                        precio.multiply(BigDecimal.valueOf(item.getCantidad())), pedido, producto));
            } else if (existente.getCantidad() != item.getCantidad()) {
                // misma línea, otra cantidad: se conserva el precio con el que se pidió
                existente.setCantidad(item.getCantidad());
                existente.setSubtotal(existente.getPrecioUnitario()
                        .multiply(BigDecimal.valueOf(item.getCantidad())));
            }
        }

        // los que ya no vienen se marcan como cancelados (no se borran)
        activos.forEach((productoId, detalle) -> {
            if (!enviados.contains(productoId)) {
                detalle.cancelar();
            }
        });

        // recalcula totales solo con los renglones activos
        BigDecimal subtotal = pedido.getDetallesActivos().stream()
                .map(DetallePedido::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        pedido.setSubtotal(subtotal);
        pedido.setTotal(subtotal.add(pedido.getExtras()));

        // al cambiar el pedido, chef y cocinero tienen que volver a confirmarlo
        pedido.setConfirmadoChef(false);
        pedido.setConfirmadoCocinero(false);

        return pedidoRepository.save(pedido);
    }

    // ---------- consultar ----------

    @Transactional(readOnly = true)
    public Pedido obtenerPorId(Long id) {
        if (id == null || id <= 0) {
            throw badRequest("El id debe ser mayor a 0");
        }
        return pedidoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Pedido no encontrado con id " + id));
    }

    @Transactional(readOnly = true)
    public List<Pedido> listarTodos() {
        return pedidoRepository.findAllByOrderByFechaPedidoDesc();
    }

    // filtra por estado y rango de fechas (todos opcionales)
    @Transactional(readOnly = true)
    public List<Pedido> buscar(EstadoPedido estado, LocalDate desde, LocalDate hasta) {
        if (desde != null && hasta != null && hasta.isBefore(desde)) {
            throw badRequest("La fecha 'hasta' no puede ser anterior a 'desde'");
        }
        // 'hasta' incluye todo ese día: se consulta hasta el inicio del día siguiente
        LocalDateTime inicio = (desde == null) ? null : desde.atStartOfDay();
        LocalDateTime fin = (hasta == null) ? null : hasta.plusDays(1).atStartOfDay();
        return pedidoRepository.buscar(estado, inicio, fin);
    }

    @Transactional(readOnly = true)
    public List<Pedido> listarPendientesDeChef() {
        return pedidoRepository.findByConfirmadoChefFalseAndEstadoPedido(EstadoPedido.EnEspera);
    }

    // ---------- cambios de estado ----------

    // alterna la confirmación (el checkbox marca y desmarca)
    @Transactional
    public Pedido confirmarChef(Long id) {
        Pedido pedido = obtenerPorId(id);
        validarEnEspera(pedido);
        pedido.setConfirmadoChef(!pedido.isConfirmadoChef());
        return cerrarSiEstaCompleto(pedido);
    }

    @Transactional
    public Pedido confirmarCocinero(Long id) {
        Pedido pedido = obtenerPorId(id);
        validarEnEspera(pedido);
        pedido.setConfirmadoCocinero(!pedido.isConfirmadoCocinero());
        return cerrarSiEstaCompleto(pedido);
    }

    @Transactional
    public Pedido marcarEntregado(Long id) {
        Pedido pedido = obtenerPorId(id);
        validarTransicion(pedido.getEstadoPedido(), EstadoPedido.Entregado);
        pedido.setEstadoPedido(EstadoPedido.Entregado);
        return pedidoRepository.save(pedido);
    }

    // cancelar de verdad (soft-delete): el pedido se queda en la base con estado Cancelado
    @Transactional
    public Pedido cancelar(Long id) {
        Pedido pedido = obtenerPorId(id);
        validarTransicion(pedido.getEstadoPedido(), EstadoPedido.Cancelado);

        pedido.setEstadoPedido(EstadoPedido.Cancelado);
        sacarDeCola(pedido.getId());
        return pedidoRepository.save(pedido);
    }

    // ---------- validaciones privadas ----------

    private void validarEnEspera(Pedido pedido) {
        if (pedido.getEstadoPedido() != EstadoPedido.EnEspera) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Solo se puede cambiar la confirmación de un pedido en espera");
        }
    }

    // cuando chef y cocinero ya confirmaron, el pedido pasa solo a Listo y sale de la cola
    private Pedido cerrarSiEstaCompleto(Pedido pedido) {
        if (pedido.isConfirmadoChef() && pedido.isConfirmadoCocinero()) {
            pedido.setEstadoPedido(EstadoPedido.Listo);
            pedido.setFechaListo(LocalDateTime.now());
            sacarDeCola(pedido.getId());
        }
        return pedidoRepository.save(pedido);
    }

    private void validarComunes(String nombreLugar, String nombreCliente,
                                BigDecimal extras, List<DetallePedidoRequest> detalles) {
        if (nombreLugar == null || nombreLugar.isBlank()) {
            throw badRequest("El nombre del lugar es obligatorio");
        }
        if (nombreCliente == null || nombreCliente.isBlank()) {
            throw badRequest("El nombre del cliente es obligatorio");
        }
        if (extras != null && extras.compareTo(BigDecimal.ZERO) < 0) {
            throw badRequest("Los extras no pueden ser negativos");
        }
        if (detalles == null || detalles.isEmpty()) {
            throw badRequest("El pedido debe tener al menos un producto");
        }

        Set<Long> repetidos = new HashSet<>();
        for (DetallePedidoRequest item : detalles) {
            if (item == null || item.getProductoId() <= 0) {
                throw badRequest("Cada producto debe tener un id válido");
            }
            if (item.getCantidad() == null || item.getCantidad() <= 0 || item.getCantidad() > CANTIDAD_MAXIMA) {
                throw badRequest("La cantidad debe estar entre 1 y " + CANTIDAD_MAXIMA);
            }
            if (!repetidos.add(item.getProductoId())) {
                throw badRequest("El producto " + item.getProductoId()
                        + " viene repetido; suma la cantidad en un solo renglón");
            }
        }
    }

    private void validarTelefono(String telefono) {
        if (!telefono.trim().matches("\\d{1,10}")) {
            throw badRequest("El teléfono debe tener máximo 10 dígitos");
        }
    }

    private void validarTransicion(EstadoPedido actual, EstadoPedido nuevo) {
        boolean permitido = switch (actual) {
            case EnEspera -> nuevo == EstadoPedido.Listo || nuevo == EstadoPedido.Cancelado;
            case Listo -> nuevo == EstadoPedido.Entregado;
            case Entregado, Cancelado -> false;
        };

        if (!permitido) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "No se puede pasar el pedido de " + actual + " a " + nuevo);
        }
    }

    private void sacarDeCola(Long pedidoId) {
        cocinaRepository.findByPedidoId(pedidoId).ifPresent(cocinaRepository::delete);
    }

    private ResponseStatusException badRequest(String mensaje) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, mensaje);
    }
}