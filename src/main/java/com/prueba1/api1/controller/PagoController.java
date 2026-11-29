package com.prueba1.api1.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.prueba1.api1.request.PagoRequest;
import com.prueba1.api1.response.PagoResponse;
import com.prueba1.api1.service.PagoService;

@RestController
@RequestMapping("/api/pagos")
public class PagoController {

    private final PagoService pagoService;

    public PagoController(PagoService pagoService) {
        this.pagoService = pagoService;
    }

    // Registra el pago de un pedido (queda en estado Pendiente)
    @PostMapping("/pedido/{pedidoId}")
    public ResponseEntity<PagoResponse> registrarPago(
            @PathVariable Long pedidoId,
            @RequestBody PagoRequest request) {
        PagoResponse respuesta = PagoResponse.de(
                pagoService.registrarPago(pedidoId, request.getMonto()));
        return ResponseEntity.status(HttpStatus.CREATED).body(respuesta);
    }

    // Confirma el pago ya registrado de un pedido
    @PutMapping("/pedido/{pedidoId}/confirmar")
    public ResponseEntity<PagoResponse> confirmarPago(@PathVariable Long pedidoId) {
        return ResponseEntity.ok(PagoResponse.de(pagoService.confirmarPago(pedidoId)));
    }
}