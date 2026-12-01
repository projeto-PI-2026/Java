package com.nexatech.bodogami.repository;

import com.nexatech.bodogami.entity.Pagamento;
import com.nexatech.bodogami.entity.enums.StatusPagamento;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PagamentoRepository extends JpaRepository<Pagamento, Integer> {

    List<Pagamento> findByPedidoId(Integer pedidoId);

    boolean existsByPedidoIdAndStatus(Integer pedidoId, StatusPagamento status);
}
