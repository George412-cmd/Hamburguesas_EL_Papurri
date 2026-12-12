package com.prueba1.api1.model;

import java.time.LocalDateTime;
import jakarta.persistence.*;

@Entity
public class PedidoParaLlevar extends Pedido {

    // sin nullable = false: en una sola tabla, los pedidos presenciales dejan esta columna vacía
    @Column
    private LocalDateTime horaEntrega;

    public LocalDateTime getHoraEntrega() { return horaEntrega; }
    public void setHoraEntrega(LocalDateTime horaEntrega) { this.horaEntrega = horaEntrega; }
}