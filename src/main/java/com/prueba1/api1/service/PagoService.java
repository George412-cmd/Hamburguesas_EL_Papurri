package com.prueba1.api1.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.prueba1.api1.model.EstadoPago;
import com.prueba1.api1.model.EstadoPedido;
import com.prueba1.api1.model.Pago;
import com.prueba1.api1.model.Pedido;
import com.prueba1.api1.repository.PagoRepository;
import com.prueba1.api1.repository.PedidoRepository;

@Service
public class PagoService {

    private final PagoRepository pagoRepository;
    private final PedidoRepository pedidoRepository;

    public PagoService(PagoRepository pagoRepository, PedidoRepository pedidoRepository) {
        this.pagoRepository = pagoRepository;
        this.pedidoRepository = pedidoRepository;
    }

    @Transactional
    public Pago registrarPago(Long pedidoId, BigDecimal monto) {
        if (pedidoId == null || pedidoId <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El id del pedido debe ser mayor a 0");
        }
        if (monto == null || monto.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El monto debe ser mayor a 0");
        }

        Pedido pedido = pedidoRepository.findById(pedidoId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Pedido no encontrado con id " + pedidoId));

        if (pedido.getEstadoPedido() == EstadoPedido.Cancelado) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "No se puede pagar un pedido cancelado");
        }
        if (pedido.getPago() != null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El pedido ya tiene un pago registrado");
        }
        if (monto.compareTo(pedido.getTotal()) != 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "El monto (" + monto + ") no coincide con el total del pedido (" + pedido.getTotal() + ")");
        }

        Pago pago = new Pago();
        pago.setFechaPago(LocalDateTime.now());
        pago.setEstadoPago(EstadoPago.Pendiente);
        pago.setMonto(monto);
        pago = pagoRepository.save(pago);

        pedido.setPago(pago);
        pedidoRepository.save(pedido);
        return pago;
    }

    @Transactional
    public Pago confirmarPago(Long pedidoId) {
        if (pedidoId == null || pedidoId <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El id del pedido debe ser mayor a 0");
        }
        Pedido pedido = pedidoRepository.findById(pedidoId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Pedido no encontrado con id " + pedidoId));

        Pago pago = pedido.getPago();
        if (pago == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "El pedido no tiene pago registrado");
        }
        if (pago.getEstadoPago() == EstadoPago.Confirmado) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El pago ya está confirmado");
        }

        pago.setEstadoPago(EstadoPago.Confirmado);
        return pagoRepository.save(pago);
    }
}