package com.nexatech.bodogami.repository;

import com.nexatech.bodogami.dto.DashboardManutencaoDto;
import com.nexatech.bodogami.entity.Exemplar;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Collection;
import java.util.List;

public interface ExemplarRepository extends JpaRepository<Exemplar, Integer> {

    List<Exemplar> findByJogoId(Integer idJogo);

    List<Exemplar> findByJogoIdAndStatusIn(Integer idJogo, Collection<String> statuses);

    long countByJogoIdAndStatusIn(Integer idJogo, Collection<String> statuses);

    long countByJogoId(Integer idJogo);

    @Query("""
    SELECT new com.nexatech.bodogami.dto.DashboardManutencaoDto(
        e.codigoJogo,
        e.jogo.nome,
        e.estadoConservacao
    )
    FROM Exemplar e
    WHERE e.status = 'MANUTENCAO'
""")
    List<DashboardManutencaoDto> buscarExemplaresEmManutencao();
}
