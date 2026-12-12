package com.prueba1.api1.response;

import java.math.BigDecimal;
import java.text.Normalizer;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.hibernate.Hibernate;

import com.prueba1.api1.model.DetallePedido;
import com.prueba1.api1.model.EstadoPedido;
import com.prueba1.api1.model.Pedido;
import com.prueba1.api1.model.PedidoParaLlevar;
import com.prueba1.api1.model.PedidoPresencial;

public class PedidoResponse {

    private long id;
    private String tipo;                  // PARA_LLEVAR o PRESENCIAL
    private String nombreLugar;
    private String telefonoCliente;
    private String nombreCliente;
    private LocalDateTime fechaPedido;
    private EstadoPedido estadoPedido;
    private BigDecimal total;
    private BigDecimal extras;
    private BigDecimal subtotal;
    private boolean confirmadoChef;
    private boolean confirmadoCocinero;
    private LocalDateTime fechaListo;
    private LocalDateTime horaEntrega;    // solo para llevar
    private String identificadorFisico;   // solo presencial (mesa)
    private PagoResponse pago;            // null si todavía no tiene pago
    private List<DetallePedidoResponse> detallePedidos;
    private List<ProductoPedidoResponse> productos;   // NUEVO: una fila por unidad (lo usa el JS)

    public static PedidoResponse de(Pedido original) {
        Pedido p = (Pedido) Hibernate.unproxy(original);

        PedidoResponse r = new PedidoResponse();
        r.setId(p.getId());
        r.setNombreLugar(p.getNombreLugar());
        r.setTelefonoCliente(p.getTelefonoCliente());
        r.setNombreCliente(p.getNombreCliente());
        r.setFechaPedido(p.getFechaPedido());
        r.setEstadoPedido(p.getEstadoPedido());
        r.setSubtotal(p.getSubtotal());
        r.setExtras(p.getExtras());
        r.setTotal(p.getTotal());
        r.setConfirmadoChef(p.isConfirmadoChef());
        r.setConfirmadoCocinero(p.isConfirmadoCocinero());
        r.setFechaListo(p.getFechaListo());

        if (p instanceof PedidoParaLlevar llevar) {
            r.setTipo("PARA_LLEVAR");
            r.setHoraEntrega(llevar.getHoraEntrega());
        } else if (p instanceof PedidoPresencial presencial) {
            r.setTipo("PRESENCIAL");
            r.setIdentificadorFisico(presencial.getIdentificadorFisico());
        }

        if (p.getPago() != null) {
            r.setPago(PagoResponse.de(p.getPago()));
        }

        r.setDetallePedidos(p.getDetalles().stream()
                .map(DetallePedidoResponse::de)
                .toList());

        // lista plana para el front: un renglón por cada unidad pedida
        List<ProductoPedidoResponse> lista = new ArrayList<>();
        for (DetallePedido d : p.getDetalles()) {
            String nombre = d.getProducto().getNombre();
            for (int i = 0; i < d.getCantidad(); i++) {
                lista.add(new ProductoPedidoResponse(nombre, d.getPrecioUnitario(), imagenDe(nombre)));
            }
        }
        r.setProductos(lista);
        return r;
    }

    // La BD no guarda imagen: se deduce con la misma convención de nombres del JS
    private static String imagenDe(String nombre) {
        String n = Normalizer.normalize(nombre, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase();
        if (n.startsWith("agua de limon")) return "img/agua-limon.jpg";
        if (n.startsWith("agua de jamaica")) return "img/agua-jamaica.jpg";
        return "img/" + n.replaceAll("[^a-z0-9]+", "-").replaceAll("(^-|-$)", "") + ".jpg";
    }

    public static class ProductoPedidoResponse {
        private String nombre;
        private BigDecimal precio;
        private String imagen;

        public ProductoPedidoResponse(String nombre, BigDecimal precio, String imagen) {
            this.nombre = nombre;
            this.precio = precio;
            this.imagen = imagen;
        }

        public String getNombre() { return nombre; }
        public BigDecimal getPrecio() { return precio; }
        public String getImagen() { return imagen; }
    }

    // getters y setters
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }

    public String getNombreLugar() { return nombreLugar; }
    public void setNombreLugar(String nombreLugar) { this.nombreLugar = nombreLugar; }

    public String getTelefonoCliente() { return telefonoCliente; }
    public void setTelefonoCliente(String telefonoCliente) { this.telefonoCliente = telefonoCliente; }

    public String getNombreCliente() { return nombreCliente; }
    public void setNombreCliente(String nombreCliente) { this.nombreCliente = nombreCliente; }

    public LocalDateTime getFechaPedido() { return fechaPedido; }
    public void setFechaPedido(LocalDateTime fechaPedido) { this.fechaPedido = fechaPedido; }

    public EstadoPedido getEstadoPedido() { return estadoPedido; }
    public void setEstadoPedido(EstadoPedido estadoPedido) { this.estadoPedido = estadoPedido; }

    public BigDecimal getTotal() { return total; }
    public void setTotal(BigDecimal total) { this.total = total; }

    public BigDecimal getExtras() { return extras; }
    public void setExtras(BigDecimal extras) { this.extras = extras; }

    public BigDecimal getSubtotal() { return subtotal; }
    public void setSubtotal(BigDecimal subtotal) { this.subtotal = subtotal; }

    public boolean isConfirmadoChef() { return confirmadoChef; }
    public void setConfirmadoChef(boolean confirmadoChef) { this.confirmadoChef = confirmadoChef; }

    public boolean isConfirmadoCocinero() { return confirmadoCocinero; }
    public void setConfirmadoCocinero(boolean confirmadoCocinero) { this.confirmadoCocinero = confirmadoCocinero; }

    public LocalDateTime getFechaListo() { return fechaListo; }
    public void setFechaListo(LocalDateTime fechaListo) { this.fechaListo = fechaListo; }

    public LocalDateTime getHoraEntrega() { return horaEntrega; }
    public void setHoraEntrega(LocalDateTime horaEntrega) { this.horaEntrega = horaEntrega; }

    public String getIdentificadorFisico() { return identificadorFisico; }
    public void setIdentificadorFisico(String identificadorFisico) { this.identificadorFisico = identificadorFisico; }

    public PagoResponse getPago() { return pago; }
    public void setPago(PagoResponse pago) { this.pago = pago; }

    public List<DetallePedidoResponse> getDetallePedidos() { return detallePedidos; }
    public void setDetallePedidos(List<DetallePedidoResponse> detallePedidos) { this.detallePedidos = detallePedidos; }

    public List<ProductoPedidoResponse> getProductos() { return productos; }
    public void setProductos(List<ProductoPedidoResponse> productos) { this.productos = productos; }
}