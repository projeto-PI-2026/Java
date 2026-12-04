package com.nexatech.bodogami.repository;

import com.nexatech.bodogami.dto.DashboardProximaRetiradaDto;
import com.nexatech.bodogami.entity.Pedido;
import com.nexatech.bodogami.entity.enums.StatusPedido;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Pageable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface PedidoRepository extends JpaRepository<Pedido, Integer> {


    Optional<Pedido> findByCodigo(String codigo);

    boolean existsByCodigo(String codigo);

    @Query("""
    SELECT COALESCE(SUM(p.valorTotal), 0)
    FROM Pedido p
    WHERE p.status = :status
""")
    BigDecimal somarFaturamentoPorStatus(
            @Param("status") StatusPedido status
    );

    @Query("""
    SELECT new com.nexatech.bodogami.dto.DashboardProximaRetiradaDto(
        p.codigo,
        p.cliente.nome,
        p.dataRetirada
    )
    FROM Pedido p
    WHERE p.status = :status
      AND p.dataRetirada >= :hoje
    ORDER BY p.dataRetirada ASC
""")
    List<DashboardProximaRetiradaDto> buscarProximasRetiradas(
            @Param("status") StatusPedido status,
            @Param("hoje") LocalDate hoje,
            Pageable pageable
    );
}
