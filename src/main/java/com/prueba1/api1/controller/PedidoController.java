package com.prueba1.api1.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.prueba1.api1.model.Cocina;
import com.prueba1.api1.model.DetallePedido;
import com.prueba1.api1.model.EstadoPedido;
import com.prueba1.api1.request.CobroRequest;
import com.prueba1.api1.request.PedidoFormularioRequest;
import com.prueba1.api1.response.PedidoResponse;
import com.prueba1.api1.service.CocinaService;
import com.prueba1.api1.service.PagoService;
import com.prueba1.api1.service.PedidoService;

@RestController
@RequestMapping("/api/pedidos")
public class PedidoController {

    private final PedidoService pedidoService;
    private final PagoService pagoService;
    private final CocinaService cocinaService;

    public PedidoController(PedidoService pedidoService,
                            PagoService pagoService,
                            CocinaService cocinaService) {
        this.pedidoService = pedidoService;
        this.pagoService = pagoService;
        this.cocinaService = cocinaService;
    }

    // ---------- crear ----------

    // Crea el pedido desde el formulario web y lo mete a la cola de cocina
    @PostMapping
    public ResponseEntity<PedidoResponse> crear(@RequestBody PedidoFormularioRequest request) {
        Cocina cocina = cocinaService.guardarDesdeFormulario(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(PedidoResponse.de(cocina.getPedido()));
    }

    // ---------- modificar ----------

    // Edita el pedido en su lugar (mismo id, sigue en la cola de cocina)
    @PutMapping("/{id}")
    public ResponseEntity<PedidoResponse> modificar(@PathVariable Long id,
                                                    @RequestBody PedidoFormularioRequest request) {
        return ResponseEntity.ok(PedidoResponse.de(pedidoService.modificarDesdeFormulario(id, request)));
    }

    // ---------- consultar ----------

    // Filtros opcionales y combinables: estado, desde, hasta (yyyy-MM-dd)
    @GetMapping
    public ResponseEntity<List<PedidoResponse>> listar(
            @RequestParam(required = false) EstadoPedido estado,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {

        return ResponseEntity.ok(pedidoService.buscar(estado, desde, hasta).stream()
                .map(PedidoResponse::de)
                .toList());
    }

    // Pedidos que el chef todavía no confirma
    @GetMapping("/pendientes-chef")
    public ResponseEntity<List<PedidoResponse>> listarPendientesDeChef() {
        List<PedidoResponse> respuesta = pedidoService.listarPendientesDeChef().stream()
                .map(PedidoResponse::de)
                .toList();
        return ResponseEntity.ok(respuesta);
    }

    @GetMapping("/{id}")
    public ResponseEntity<PedidoResponse> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(PedidoResponse.de(pedidoService.obtenerPorId(id)));
    }

    // ---------- cambios de estado ----------

    // PATCH: los checkboxes de llegantes.js llaman con PATCH (alterna marcado/desmarcado)
    @PatchMapping("/{id}/confirmar-chef")
    public ResponseEntity<PedidoResponse> confirmarChef(@PathVariable Long id) {
        return ResponseEntity.ok(PedidoResponse.de(pedidoService.confirmarChef(id)));
    }

    @PatchMapping("/{id}/confirmar-cocinero")
    public ResponseEntity<PedidoResponse> confirmarCocinero(@PathVariable Long id) {
        return ResponseEntity.ok(PedidoResponse.de(pedidoService.confirmarCocinero(id)));
    }

    @PutMapping("/{id}/entregado")
    public ResponseEntity<PedidoResponse> marcarEntregado(@PathVariable Long id) {
        return ResponseEntity.ok(PedidoResponse.de(pedidoService.marcarEntregado(id)));
    }

    // Cancela el pedido y lo saca de la cola
    @PutMapping("/{id}/cancelar")
    public ResponseEntity<PedidoResponse> cancelar(@PathVariable Long id) {
        return ResponseEntity.ok(PedidoResponse.de(pedidoService.cancelar(id)));
    }

    // Cobra el pedido: guarda extra y forma de pago, y lo deja Entregado
    @PatchMapping("/{id}/cobrar")
    public ResponseEntity<PedidoResponse> cobrar(@PathVariable Long id,
                                                 @RequestBody CobroRequest request) {
        return ResponseEntity.ok(PedidoResponse.de(pagoService.cobrar(id, request)));
    }

    // "Eliminar" del front: se cancela (queda en la BD con estado Cancelado, no se borra
    // fisicamente) y sale de la cola. Ya NO se usa para editar: editar es el PUT /{id}.
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        pedidoService.cancelar(id);
        return ResponseEntity.noContent().build();
    }
}