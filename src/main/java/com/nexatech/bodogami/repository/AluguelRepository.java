package com.nexatech.bodogami.repository;

import com.nexatech.bodogami.entity.Aluguel;
import com.nexatech.bodogami.entity.enums.StatusAluguel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AluguelRepository extends JpaRepository<Aluguel, Integer> {

    List<Aluguel> findByClienteId(Integer clienteId);

    List<Aluguel> findByClienteIdAndStatus(Integer clienteId, StatusAluguel status);

    List<Aluguel> findByStatus(StatusAluguel status);

    Optional<Aluguel> findByPedidoId(Integer pedidoId);
}
