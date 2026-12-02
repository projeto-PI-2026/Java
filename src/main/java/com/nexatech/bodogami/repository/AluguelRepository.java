package com.nexatech.bodogami.repository;

import com.nexatech.bodogami.entity.Aluguel;
import com.nexatech.bodogami.entity.enums.StatusAluguel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface AluguelRepository extends JpaRepository<Aluguel, Integer> {

    List<Aluguel> findByClienteId(Integer clienteId);

    List<Aluguel> findByClienteIdAndStatus(Integer clienteId, StatusAluguel status);

    List<Aluguel> findByStatus(StatusAluguel status);

    Optional<Aluguel> findByPedidoId(Integer pedidoId);

    long countByStatus(StatusAluguel status);


    @Query("""
        SELECT COUNT(DISTINCT a.cliente.id)
        FROM Aluguel a
        WHERE a.status = :status
    """)
    long contarClientesDistintosPorStatus(@Param("status") StatusAluguel status);

    @Query("""
        SELECT COALESCE(SUM(a.valorTotal), 0)
        FROM Aluguel a
    """)

    BigDecimal somarFaturamento();
}
