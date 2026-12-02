package com.nexatech.bodogami.repository;

import com.nexatech.bodogami.dto.DashboardJogoPopularDto;
import com.nexatech.bodogami.entity.ItemAluguel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.awt.print.Pageable;
import java.util.List;

public interface ItemAluguelRepository
        extends JpaRepository<ItemAluguel, Integer> {

    @Query("""
        SELECT new com.nexatech.bodogami.dto.DashboardJogoPopularDto(
            j.id,
            j.nome,
            COUNT(ia.id)
        )
        FROM ItemAluguel ia
        JOIN ia.exemplar e
        JOIN e.jogo j
        GROUP BY j.id, j.nome
        ORDER BY COUNT(ia.id) DESC
    """)
    List<DashboardJogoPopularDto> buscarJogosMaisAlugados(Pageable pageable);
}