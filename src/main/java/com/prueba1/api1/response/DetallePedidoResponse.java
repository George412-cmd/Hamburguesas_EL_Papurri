package com.prueba1.api1.response;

import java.math.BigDecimal;

import com.prueba1.api1.model.DetallePedido;

public class DetallePedidoResponse {

    private long id;
    private Integer cantidad;
    private BigDecimal precioUnitario;
    private BigDecimal subtotal;
    private long productoId;
    private String productoNombre;

    public static DetallePedidoResponse de(DetallePedido d) {
        DetallePedidoResponse r = new DetallePedidoResponse();
        r.setId(d.getId());
        r.setCantidad(d.getCantidad());
        r.setPrecioUnitario(d.getPrecioUnitario());
        r.setSubtotal(d.getSubtotal());
        r.setProductoId(d.getProducto().getId());
        r.setProductoNombre(d.getProducto().getNombre());
        return r;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public Integer getCantidad() {
        return cantidad;
    }

    public void setCantidad(Integer cantidad) {
        this.cantidad = cantidad;
    }

    public BigDecimal getPrecioUnitario() {
        return precioUnitario;
    }

    public void setPrecioUnitario(BigDecimal precioUnitario) {
        this.precioUnitario = precioUnitario;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal;
    }

    public long getProductoId() {
        return productoId;
    }

    public void setProductoId(long productoId) {
        this.productoId = productoId;
    }

    public String getProductoNombre() {
        return productoNombre;
    }

    public void setProductoNombre(String productoNombre) {
        this.productoNombre = productoNombre;
    }
}