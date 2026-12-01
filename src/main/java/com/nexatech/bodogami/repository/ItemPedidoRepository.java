package com.nexatech.bodogami.repository;

import com.nexatech.bodogami.entity.ItemPedido;
import com.nexatech.bodogami.entity.enums.StatusPedido;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Collection;

public interface ItemPedidoRepository extends JpaRepository<ItemPedido, Integer> {

    @Query("""
            select coalesce(sum(item.quantidade), 0)
            from ItemPedido item
            where item.jogo.id = :jogoId
              and item.pedido.status in :statuses
              and item.pedido.dataRetirada < :fim
              and item.pedido.dataDevolucao > :inicio
            """)
    Long somarQuantidadeReservada(
            @Param("jogoId") Integer jogoId,
            @Param("statuses") Collection<StatusPedido> statuses,
            @Param("inicio") LocalDate inicio,
            @Param("fim") LocalDate fim
    );
}
