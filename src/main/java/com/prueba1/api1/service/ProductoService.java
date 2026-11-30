package com.prueba1.api1.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.prueba1.api1.model.Productos;
import com.prueba1.api1.repository.ProductosRepository;

@Service
public class ProductoService {

    @Autowired
    private ProductosRepository productosRepository;

    // Los nombres deben ser idénticos a "nombreCompleto" del JS del carrito
    public void cargarProductos() {
        if (productosRepository.count() == 0) {
            List<Productos> productos = List.of(
                new Productos("Hamburguesa sencilla", BigDecimal.valueOf(60), "HAMBURGUESA"),
                new Productos("Hamburguesa fit", BigDecimal.valueOf(60), "HAMBURGUESA"),
                new Productos("Hamburguesa hawaiana", BigDecimal.valueOf(95), "HAMBURGUESA"),
                new Productos("Hamburguesa perrona", BigDecimal.valueOf(110), "HAMBURGUESA"),
                new Productos("Hamburguesa doble", BigDecimal.valueOf(95), "HAMBURGUESA"),
                new Productos("Hamburguesa ranchera", BigDecimal.valueOf(115), "HAMBURGUESA"),
                new Productos("Hamburguesa de pollo", BigDecimal.valueOf(100), "HAMBURGUESA"),

                new Productos("Combo sencilla", BigDecimal.valueOf(90), "COMBO"),
                new Productos("Combo fit", BigDecimal.valueOf(90), "COMBO"),
                new Productos("Combo hawaiana", BigDecimal.valueOf(120), "COMBO"),
                new Productos("Combo perrona", BigDecimal.valueOf(140), "COMBO"),
                new Productos("Combo doble", BigDecimal.valueOf(120), "COMBO"),
                new Productos("Combo ranchera", BigDecimal.valueOf(145), "COMBO"),
                new Productos("Combo de pollo", BigDecimal.valueOf(130), "COMBO"),

                new Productos("Papas orden", BigDecimal.valueOf(60), "PAPA_BURRITO"),
                new Productos("Papas especiales", BigDecimal.valueOf(95), "PAPA_BURRITO"),
                new Productos("Papas superespeciales", BigDecimal.valueOf(125), "PAPA_BURRITO"),
                new Productos("Papurri sencilla", BigDecimal.valueOf(100), "PAPA_BURRITO"),
                new Productos("Papurri borracha", BigDecimal.valueOf(130), "PAPA_BURRITO"),
                new Productos("Burrito", BigDecimal.valueOf(25), "PAPA_BURRITO"),

                new Productos("Agua de limón 1/2 L", BigDecimal.valueOf(20), "BEBIDA"),
                new Productos("Agua de limón 1 L", BigDecimal.valueOf(40), "BEBIDA"),
                new Productos("Agua de jamaica 1/2 L", BigDecimal.valueOf(25), "BEBIDA"),
                new Productos("Agua de jamaica 1 L", BigDecimal.valueOf(40), "BEBIDA")
            );
            productosRepository.saveAll(productos);
        }
    }

    public Productos obtenerPorId(Long id) {
        if (id == null || id <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El id debe ser mayor a 0");
        }
        return productosRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Producto no encontrado con id " + id));
    }

    public List<Productos> listarTodos() {
        return productosRepository.findAll();
    }

    public List<Productos> obtenerPorCategoria(String categoria) {
        if (categoria == null || categoria.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La categoría es obligatoria");
        }
        return productosRepository.findByCategoria(categoria.trim());
    }

    public List<Productos> obtenerPorPrecioMenorA(BigDecimal precio) {
        if (precio == null || precio.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El precio debe ser mayor a 0");
        }
        return productosRepository.findByPrecioLessThan(precio);
    }

    public List<Productos> obtenerHamburguesas() {
        return productosRepository.findByCategoria("HAMBURGUESA");
    }

    public List<Productos> obtenerCombos() {
        return productosRepository.findByCategoria("COMBO");
    }

    public List<Productos> obtenerPapasBurritos() {
        return productosRepository.findByCategoria("PAPA_BURRITO");
    }

    public List<Productos> obtenerBebidas() {
        return productosRepository.findByCategoria("BEBIDA");
    }
}