package com.prueba1.api1.repository;

import com.prueba1.api1.model.PedidoPresencial;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import com.prueba1.api1.model.EstadoPedido;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PedidoPresencialRepository extends JpaRepository<PedidoPresencial, Long> {
PedidoPresencial findByIdentificadorFisico(String identificadorFisico);
List<PedidoPresencial> findByEstadoPedido(EstadoPedido estado);

List<PedidoPresencial> findByTotalGreaterThan(BigDecimal total);

List<PedidoPresencial> findByFechaPedidoBetween(
    LocalDateTime inicio,
    LocalDateTime fin
);
    List<PedidoPresencial> findByPagoIsNotNull();
    List<PedidoPresencial> findByPagoIsNull();
    List<PedidoPresencial> findByIdentificadorFisicoContaining(String texto);
}
