package com.prueba1.api1.repository;

import com.prueba1.api1.model.EstadoPedido;
import com.prueba1.api1.model.Pedido;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.prueba1.api1.model.EstadoPedido;

@Repository
public interface PedidoRepository extends JpaRepository <Pedido, Long> {
       List<Pedido> findByConfirmadoChefFalse();
       List<Pedido> findAllByOrderByFechaPedidoDesc();
       
       List<Pedido> findByEstadoPedidoOrderByFechaPedidoDesc(EstadoPedido estado);

       @Query("""
        SELECT p FROM Pedido p
        WHERE (:estado IS NULL OR p.estadoPedido = :estado)
          AND (:desde IS NULL OR p.fechaPedido >= :desde)
          AND (:hasta IS NULL OR p.fechaPedido < :hasta)
        ORDER BY p.fechaPedido DESC
        """)
List<Pedido> buscar(@Param("estado") EstadoPedido estado,
                    @Param("desde") LocalDateTime desde,
                    @Param("hasta") LocalDateTime hasta);

}