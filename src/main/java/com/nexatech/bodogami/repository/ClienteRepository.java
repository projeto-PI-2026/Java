package com.nexatech.bodogami.repository;

import com.nexatech.bodogami.dto.DashboardDistribuicaoGeograficaDto;
import com.nexatech.bodogami.entity.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.domain.Pageable;
import java.util.List;
import java.util.Optional;

public interface ClienteRepository extends JpaRepository<Cliente, Integer> {

    boolean existsByCpf(String cpf);

    boolean existsByEmail(String email);

    Optional<Cliente> findByEmail(String email);

    @Query("""
    SELECT new com.nexatech.bodogami.dto.DashboardDistribuicaoGeograficaDto(
        c.cidade,
        COUNT(c.id)
    )
    FROM Cliente c
    WHERE c.cidade IS NOT NULL
      AND c.cidade <> ''
    GROUP BY c.cidade
    ORDER BY COUNT(c.id) DESC
""")
    List<DashboardDistribuicaoGeograficaDto> buscarDistribuicaoGeografica(
            Pageable pageable
    );

}