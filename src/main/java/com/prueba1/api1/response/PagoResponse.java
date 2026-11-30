package com.prueba1.api1.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.prueba1.api1.model.EstadoPago;
import com.prueba1.api1.model.FormaPago;   
import com.prueba1.api1.model.Pago;

public class PagoResponse {

    private long id;
    private LocalDateTime fechaPago;
    private EstadoPago estadoPago;
    private BigDecimal monto;
    private FormaPago formaPago;           

    public static PagoResponse de(Pago p) {
        PagoResponse r = new PagoResponse();
        r.setId(p.getId());
        r.setFechaPago(p.getFechaPago());
        r.setEstadoPago(p.getEstadoPago());
        r.setMonto(p.getMonto());
        r.setFormaPago(p.getFormaPago());  
        return r;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public LocalDateTime getFechaPago() {
        return fechaPago;
    }

    public void setFechaPago(LocalDateTime fechaPago) {
        this.fechaPago = fechaPago;
    }

    public EstadoPago getEstadoPago() {
        return estadoPago;
    }

    public void setEstadoPago(EstadoPago estadoPago) {
        this.estadoPago = estadoPago;
    }

    public BigDecimal getMonto() {
        return monto;
    }

    public void setMonto(BigDecimal monto) {
        this.monto = monto;
    }

    // NUEVO
    public FormaPago getFormaPago() {
        return formaPago;
    }

    // NUEVO
    public void setFormaPago(FormaPago formaPago) {
        this.formaPago = formaPago;
    }
}