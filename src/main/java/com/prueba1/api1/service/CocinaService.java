package com.prueba1.api1.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.prueba1.api1.model.Cocina;
import com.prueba1.api1.model.Pedido;
import com.prueba1.api1.model.Productos;
import com.prueba1.api1.repository.CocinaRepository;
import com.prueba1.api1.repository.ProductosRepository;
import com.prueba1.api1.request.DetallePedidoRequest;
import com.prueba1.api1.request.PedidoFormularioRequest;
import com.prueba1.api1.request.PedidoParaLlevarRequest;
import com.prueba1.api1.request.PedidoPresencialRequest;

@Service
public class CocinaService {

    private final PedidoService pedidoService;
    private final CocinaRepository cocinaRepository;
    private final ProductosRepository productosRepository;

    public CocinaService(PedidoService pedidoService,
                         CocinaRepository cocinaRepository,
                         ProductosRepository productosRepository) {
        this.pedidoService = pedidoService;
        this.cocinaRepository = cocinaRepository;
        this.productosRepository = productosRepository;
    }

    // Pedido del formulario web: carrito por nombre, tipo "para llevar"
    @Transactional
    public Cocina guardarDesdeFormulario(PedidoFormularioRequest req) {
        if (req == null || req.getProductos() == null || req.getProductos().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El carrito está vacío");
        }

        // el carrito trae una fila por clic: se cuentan las repeticiones de cada producto
        Map<Long, Integer> cantidades = new LinkedHashMap<>();
        for (PedidoFormularioRequest.ProductoCarrito item : req.getProductos()) {
            if (item == null || item.getNombre() == null || item.getNombre().isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Hay un producto sin nombre");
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

        PedidoParaLlevarRequest pedido = new PedidoParaLlevarRequest();
        pedido.setNombreLugar("Mostrador");
        pedido.setNombreCliente(req.getNombreCliente());
        pedido.setTelefonoCliente(req.getTelefonoCliente());
        pedido.setExtras(BigDecimal.ZERO);
        pedido.setHoraEntrega(LocalDateTime.now().plusMinutes(20));
        pedido.setDetalles(detalles);

        return guardarParaLlevarEnCola(pedido);
    }

    @Transactional
    public Cocina guardarParaLlevarEnCola(PedidoParaLlevarRequest req) {
        Pedido pedido = pedidoService.crearParaLlevar(req);
        return cocinaRepository.save(new Cocina(pedido));
    }

    @Transactional
    public Cocina guardarPresencialEnCola(PedidoPresencialRequest req) {
        Pedido pedido = pedidoService.crearPresencial(req);
        return cocinaRepository.save(new Cocina(pedido));
    }

    @Transactional(readOnly = true)
    public List<Cocina> listarCola() {
        return cocinaRepository.findAllByOrderByFechaIngresoAsc();
    }

    @Transactional(readOnly = true)
    public Cocina obtenerSiguiente() {
        return cocinaRepository.findAllByOrderByFechaIngresoAsc().stream()
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "No hay pedidos en la cola de cocina"));
    }

    @Transactional
    public void sacarDeCola(Long id) {
        if (id == null || id <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El id debe ser mayor a 0");
        }
        Cocina cocina = cocinaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "No existe el registro de cocina con id " + id));
        cocinaRepository.delete(cocina);
    }
}