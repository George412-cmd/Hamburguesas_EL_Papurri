package com.prueba1.api1.request;

import java.math.BigDecimal;
import java.util.List;

public class PedidoFormularioRequest {

    private String nombreCliente;
    private String telefonoCliente;
    private List<ProductoCarrito> productos;

    // Cada elemento del carrito: { nombre, precio, imagen }
    public static class ProductoCarrito {
        private String nombre;
        private BigDecimal precio;   // se ignora: el precio sale de la base de datos
        private String imagen;       // se ignora

        public String getNombre() { return nombre; }
        public void setNombre(String nombre) { this.nombre = nombre; }

        public BigDecimal getPrecio() { return precio; }
        public void setPrecio(BigDecimal precio) { this.precio = precio; }

        public String getImagen() { return imagen; }
        public void setImagen(String imagen) { this.imagen = imagen; }
    }

    public String getNombreCliente() { return nombreCliente; }
    public void setNombreCliente(String nombreCliente) { this.nombreCliente = nombreCliente; }

    public String getTelefonoCliente() { return telefonoCliente; }
    public void setTelefonoCliente(String telefonoCliente) { this.telefonoCliente = telefonoCliente; }

    public List<ProductoCarrito> getProductos() { return productos; }
    public void setProductos(List<ProductoCarrito> productos) { this.productos = productos; }
}