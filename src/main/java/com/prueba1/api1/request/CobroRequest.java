package com.prueba1.api1.request;

import java.math.BigDecimal;

import com.prueba1.api1.model.FormaPago;

public class CobroRequest {

    private FormaPago formaDePago;
    private BigDecimal precioExtra;

    public FormaPago getFormaDePago() { return formaDePago; }
    public void setFormaDePago(FormaPago formaDePago) { this.formaDePago = formaDePago; }

    public BigDecimal getPrecioExtra() { return precioExtra; }
    public void setPrecioExtra(BigDecimal precioExtra) { this.precioExtra = precioExtra; }
}