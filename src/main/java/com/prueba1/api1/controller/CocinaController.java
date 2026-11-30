package com.prueba1.api1.controller;

import java.util.List;
import java.util.stream.IntStream;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.prueba1.api1.model.Cocina;
import com.prueba1.api1.request.PedidoParaLlevarRequest;
import com.prueba1.api1.request.PedidoPresencialRequest;
import com.prueba1.api1.response.CocinaResponse;
import com.prueba1.api1.service.CocinaService;

@RestController
@RequestMapping("/api/cocina")
public class CocinaController {

    private final CocinaService cocinaService;

    public CocinaController(CocinaService cocinaService) {
        this.cocinaService = cocinaService;
    }

    // Crea un pedido para llevar y lo mete a la cola
    @PostMapping("/para-llevar")
    public ResponseEntity<CocinaResponse> agregarParaLlevar(
            @RequestBody PedidoParaLlevarRequest request) {
        Cocina cocina = cocinaService.guardarParaLlevarEnCola(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(CocinaResponse.de(cocina, posicionEnCola()));
    }

    // Crea un pedido presencial y lo mete a la cola
    @PostMapping("/presencial")
    public ResponseEntity<CocinaResponse> agregarPresencial(
            @RequestBody PedidoPresencialRequest request) {
        Cocina cocina = cocinaService.guardarPresencialEnCola(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(CocinaResponse.de(cocina, posicionEnCola()));
    }

    // Lista toda la cola, en orden de llegada
    @GetMapping
    public ResponseEntity<List<CocinaResponse>> listarCola() {
        List<Cocina> cola = cocinaService.listarCola();
        List<CocinaResponse> respuesta = IntStream.range(0, cola.size())
                .mapToObj(i -> CocinaResponse.de(cola.get(i), i + 1))
                .toList();
        return ResponseEntity.ok(respuesta);
    }

    // Pedido que sigue por preparar (posición 1)
    @GetMapping("/siguiente")
    public ResponseEntity<CocinaResponse> obtenerSiguiente() {
        return ResponseEntity.ok(CocinaResponse.de(cocinaService.obtenerSiguiente(), 1));
    }

    // Saca un pedido de la cola (ya preparado o cancelado)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> sacarDeCola(@PathVariable Long id) {
        cocinaService.sacarDeCola(id);
        return ResponseEntity.noContent().build();
    }

    // El pedido recién creado es el último, así que su posición es el tamaño de la cola
    private int posicionEnCola() {
        return cocinaService.listarCola().size();
    }
}