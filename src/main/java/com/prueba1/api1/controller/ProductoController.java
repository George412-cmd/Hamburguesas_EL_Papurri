package com.prueba1.api1.controller;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.prueba1.api1.model.Productos;
import com.prueba1.api1.response.ProductoResponse;
import com.prueba1.api1.service.ProductoService;

@RestController
@RequestMapping("/api/productos")
public class ProductoController {

    private final ProductoService productoService;

    public ProductoController(ProductoService productoService) {
        this.productoService = productoService;
    }

    // Catálogo completo
    @GetMapping
    public ResponseEntity<List<ProductoResponse>> listarTodos() {
        return ResponseEntity.ok(aResponse(productoService.listarTodos()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductoResponse> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(ProductoResponse.de(productoService.obtenerPorId(id)));
    }

    // Cualquier categoría: /api/productos/categoria/BEBIDA
    @GetMapping("/categoria/{categoria}")
    public ResponseEntity<List<ProductoResponse>> obtenerPorCategoria(@PathVariable String categoria) {
        return ResponseEntity.ok(aResponse(productoService.obtenerPorCategoria(categoria)));
    }

    // Productos más baratos que un precio: /api/productos/precio-menor?precio=100
    @GetMapping("/precio-menor")
    public ResponseEntity<List<ProductoResponse>> obtenerPorPrecioMenorA(@RequestParam BigDecimal precio) {
        return ResponseEntity.ok(aResponse(productoService.obtenerPorPrecioMenorA(precio)));
    }

    // ---------- atajos por categoría ----------

    @GetMapping("/hamburguesas")
    public ResponseEntity<List<ProductoResponse>> obtenerHamburguesas() {
        return ResponseEntity.ok(aResponse(productoService.obtenerHamburguesas()));
    }

    @GetMapping("/combos")
    public ResponseEntity<List<ProductoResponse>> obtenerCombos() {
        return ResponseEntity.ok(aResponse(productoService.obtenerCombos()));
    }

    @GetMapping("/papas-burritos")
    public ResponseEntity<List<ProductoResponse>> obtenerPapasBurritos() {
        return ResponseEntity.ok(aResponse(productoService.obtenerPapasBurritos()));
    }

    @GetMapping("/bebidas")
    public ResponseEntity<List<ProductoResponse>> obtenerBebidas() {
        return ResponseEntity.ok(aResponse(productoService.obtenerBebidas()));
    }

    private List<ProductoResponse> aResponse(List<Productos> productos) {
        return productos.stream().map(ProductoResponse::de).toList();
    }
}