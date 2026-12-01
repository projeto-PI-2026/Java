package com.nexatech.bodogami.repository;

import com.nexatech.bodogami.entity.Exemplar;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ExemplarRepository extends JpaRepository<Exemplar, Integer> {

    List<Exemplar> findByJogoId(Integer idJogo);

    long countByJogoId(Integer idJogo);
}
