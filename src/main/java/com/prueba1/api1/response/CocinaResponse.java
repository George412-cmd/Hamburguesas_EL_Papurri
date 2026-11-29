package com.prueba1.api1.response;

import java.time.LocalDateTime;
import java.util.List;

import org.hibernate.Hibernate;

import com.prueba1.api1.model.Cocina;
import com.prueba1.api1.model.DetallePedido;
import com.prueba1.api1.model.Pedido;
import com.prueba1.api1.model.PedidoParaLlevar;
import com.prueba1.api1.model.PedidoPresencial;

public class CocinaResponse {

    private long id;
    private long pedidoId;
    private int posicion;
    private LocalDateTime fechaIngreso;
    private String nombreCliente;
    private String tipo;                  // PARA_LLEVAR o PRESENCIAL
    private String identificadorFisico;   // solo presencial (mesa)
    private LocalDateTime horaEntrega;    // solo para llevar
    private List<DetalleCocinaResponse> detalles;

    //conversión desde la entidad 

    public static CocinaResponse de(Cocina c, int posicion) {
        // Cocina.pedido es LAZY: viene como proxy y el instanceof fallaría sin unproxy
        Pedido pedido = (Pedido) Hibernate.unproxy(c.getPedido());

        CocinaResponse r = new CocinaResponse();
        r.setId(c.getId());
        r.setPedidoId(pedido.getId());
        r.setPosicion(posicion);
        r.setFechaIngreso(c.getFechaIngreso());
        r.setNombreCliente(pedido.getNombreCliente());

        if (pedido instanceof PedidoParaLlevar llevar) {
            r.setTipo("PARA_LLEVAR");
            r.setHoraEntrega(llevar.getHoraEntrega());
        } else if (pedido instanceof PedidoPresencial presencial) {
            r.setTipo("PRESENCIAL");
            r.setIdentificadorFisico(presencial.getIdentificadorFisico());
        }

        r.setDetalles(pedido.getDetalles().stream()
                .map(DetalleCocinaResponse::de)
                .toList());
        return r;
    }

    //  qué preparar 

    public static class DetalleCocinaResponse {
        private String producto;
        private int cantidad;

        public static DetalleCocinaResponse de(DetallePedido d) {
            DetalleCocinaResponse r = new DetalleCocinaResponse();
            r.setProducto(d.getProducto().getNombre());
            r.setCantidad(d.getCantidad());
            return r;
        }

        public String getProducto() {
            return producto;
        }

        public void setProducto(String producto) {
            this.producto = producto;
        }

        public int getCantidad() {
            return cantidad;
        }

        public void setCantidad(int cantidad) {
            this.cantidad = cantidad;
        }
    }

    

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getPedidoId() {
        return pedidoId;
    }

    public void setPedidoId(long pedidoId) {
        this.pedidoId = pedidoId;
    }

    public int getPosicion() {
        return posicion;
    }

    public void setPosicion(int posicion) {
        this.posicion = posicion;
    }

    public LocalDateTime getFechaIngreso() {
        return fechaIngreso;
    }

    public void setFechaIngreso(LocalDateTime fechaIngreso) {
        this.fechaIngreso = fechaIngreso;
    }

    public String getNombreCliente() {
        return nombreCliente;
    }

    public void setNombreCliente(String nombreCliente) {
        this.nombreCliente = nombreCliente;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public String getIdentificadorFisico() {
        return identificadorFisico;
    }

    public void setIdentificadorFisico(String identificadorFisico) {
        this.identificadorFisico = identificadorFisico;
    }

    public LocalDateTime getHoraEntrega() {
        return horaEntrega;
    }

    public void setHoraEntrega(LocalDateTime horaEntrega) {
        this.horaEntrega = horaEntrega;
    }

    public List<DetalleCocinaResponse> getDetalles() {
        return detalles;
    }

    public void setDetalles(List<DetalleCocinaResponse> detalles) {
        this.detalles = detalles;
    }
}