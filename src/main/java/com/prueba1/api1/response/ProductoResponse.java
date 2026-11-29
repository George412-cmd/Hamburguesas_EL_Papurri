package com.prueba1.api1.response;

import java.math.BigDecimal;

import com.prueba1.api1.model.Productos;

public class ProductoResponse {

    private long id;
    private String nombre;
    private BigDecimal precio;
    private String categoria;

    public static ProductoResponse de(Productos p) {
        ProductoResponse r = new ProductoResponse();
        r.setId(p.getId());
        r.setNombre(p.getNombre());
        r.setPrecio(p.getPrecio());
        r.setCategoria(p.getCategoria());
        return r;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public BigDecimal getPrecio() { return precio; }
    public void setPrecio(BigDecimal precio) { this.precio = precio; }

    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }
}