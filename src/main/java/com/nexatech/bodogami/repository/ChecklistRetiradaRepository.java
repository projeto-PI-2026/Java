package com.nexatech.bodogami.repository;

import com.nexatech.bodogami.entity.ChecklistRetirada;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ChecklistRetiradaRepository extends JpaRepository<ChecklistRetirada, Integer> {

    List<ChecklistRetirada> findByPedidoId(Integer pedidoId);
}
