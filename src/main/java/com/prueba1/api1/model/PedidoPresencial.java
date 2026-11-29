package com.prueba1.api1.model;

import jakarta.persistence.*;

@Entity
public class PedidoPresencial extends Pedido {

    
    @Column
    private String identificadorFisico; //puede ser un numero de mesa

    public String getIdentificadorFisico() { return identificadorFisico; }
    public void setIdentificadorFisico(String identificadorFisico) { this.identificadorFisico = identificadorFisico; }
}