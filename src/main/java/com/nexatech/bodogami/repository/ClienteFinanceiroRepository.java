package com.nexatech.bodogami.repository;

import com.nexatech.bodogami.dto.HistoricoEventoDto;
import com.nexatech.bodogami.dto.InadimplenteResponseDto;
import com.nexatech.bodogami.model.Aluguel;
import com.nexatech.bodogami.model.Multa;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public class ClienteFinanceiroRepository {

    private final JdbcTemplate jdbcTemplate;

    public ClienteFinanceiroRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public String buscarNomeCliente(Integer idCliente) {
        List<String> nomes = jdbcTemplate.queryForList(
                "SELECT nome FROM cliente WHERE id_cliente = ?", String.class, idCliente);
        if (nomes.isEmpty()) {
            return null;
        }
        return nomes.get(0);
    }

    public boolean usuarioAtivo(Integer idUsuario) {
        Integer total = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM usuario WHERE id_usuario = ? AND ativo = 1", Integer.class, idUsuario);
        return total != null && total > 0;
    }


    public List<Multa> listarMultasPendentes(Integer idCliente) {
        String sql = "SELECT m.id_multa AS id, a.id_cliente AS id_cliente, m.id_aluguel AS id_aluguel, " +
                "a.codigo_retirada AS codigo_retirada, m.tipo, m.descricao, m.valor, m.data_vencimento, m.status " +
                "FROM multa m JOIN aluguel a ON a.id_aluguel = m.id_aluguel " +
                "WHERE a.id_cliente = ? AND m.status = 'PENDENTE' " +
                "ORDER BY m.data_vencimento, m.id_multa";

        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(Multa.class), idCliente);
    }

    public List<Multa> buscarMultasPorIds(List<Integer> ids) {
        StringBuilder marcadores = new StringBuilder();
        for (int i = 0; i < ids.size(); i++) {
            if (i > 0) {
                marcadores.append(", ");
            }
            marcadores.append("?");
        }

        String sql = "SELECT m.id_multa AS id, a.id_cliente AS id_cliente, m.id_aluguel AS id_aluguel, " +
                "m.tipo, m.descricao, m.valor, m.data_vencimento, m.status " +
                "FROM multa m JOIN aluguel a ON a.id_aluguel = m.id_aluguel " +
                "WHERE m.id_multa IN (" + marcadores + ") " +
                "ORDER BY m.data_vencimento, m.id_multa";

        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(Multa.class), ids.toArray());
    }

    public List<Aluguel> listarAlugueis(Integer idCliente) {
        String sql = "SELECT a.id_aluguel AS id, a.codigo_retirada, a.forma_retirada, a.status, " +
                "a.data_criacao, a.retirada_agendada, a.devolucao_agendada, a.data_retirada, " +
                "a.data_prevista_devolucao, a.data_devolucao, " +
                "(SELECT COUNT(*) FROM aluguel_item i WHERE i.id_aluguel = a.id_aluguel) AS quantidade_jogos, " +
                "(SELECT COALESCE(SUM(i.valor_unitario), 0) FROM aluguel_item i WHERE i.id_aluguel = a.id_aluguel) AS valor_total " +
                "FROM aluguel a WHERE a.id_cliente = ? AND a.status <> 'CANCELADO' " +
                "ORDER BY COALESCE(a.data_retirada, a.retirada_agendada, a.data_criacao) DESC, a.id_aluguel DESC";

        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(Aluguel.class), idCliente);
    }

    public List<InadimplenteResponseDto> listarInadimplentes(LocalDate hoje) {
        String sql = "SELECT c.id_cliente AS id, c.nome, c.cpf, c.email, c.telefone, c.cidade, c.bairro, " +
                "(SELECT p.nome FROM assinatura s JOIN plano_assinatura p ON p.id_plano = s.id_plano " +
                "WHERE s.id_cliente = c.id_cliente AND s.status = 'ATIVA' " +
                "ORDER BY s.data_inicio DESC, s.id_assinatura DESC LIMIT 1) AS plano, " +
                "(SELECT COUNT(*) FROM aluguel x WHERE x.id_cliente = c.id_cliente AND x.status <> 'CANCELADO') AS quantidade_alugueis, " +
                "COUNT(m.id_multa) AS quantidade_pendencias, " +
                "SUM(m.valor) AS valor_em_aberto " +
                "FROM cliente c " +
                "JOIN aluguel a ON a.id_cliente = c.id_cliente " +
                "JOIN multa m ON m.id_aluguel = a.id_aluguel AND m.status = 'PENDENTE' " +
                "WHERE c.id_cliente IN (SELECT a2.id_cliente FROM aluguel a2 " +
                "JOIN multa m2 ON m2.id_aluguel = a2.id_aluguel " +
                "WHERE m2.status = 'PENDENTE' AND m2.data_vencimento < ?) " +
                "GROUP BY c.id_cliente, c.nome, c.cpf, c.email, c.telefone, c.cidade, c.bairro " +
                "ORDER BY valor_em_aberto DESC, c.nome";

        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(InadimplenteResponseDto.class), hoje);
    }

    public List<HistoricoEventoDto> listarHistorico(Integer idCliente) {
        String sql = "SELECT * FROM (" +
                "SELECT 'ALUGUEL' AS tipo_evento, a.id_aluguel AS id_referencia, " +
                "COALESCE(a.data_retirada, a.retirada_agendada, a.data_criacao) AS data_evento, " +
                "CONCAT('Aluguel ', a.codigo_retirada, ' - jogos: ', COALESCE((SELECT GROUP_CONCAT(j.nome ORDER BY j.nome SEPARATOR ', ') " +
                "FROM aluguel_item i JOIN exemplar e ON e.id_exemplar = i.id_exemplar " +
                "JOIN jogo j ON j.id_jogo = e.id_jogo WHERE i.id_aluguel = a.id_aluguel), 'nenhum')) AS descricao, " +
                "(SELECT COALESCE(SUM(i2.valor_unitario), 0) FROM aluguel_item i2 WHERE i2.id_aluguel = a.id_aluguel) AS valor, " +
                "a.status AS status " +
                "FROM aluguel a WHERE a.id_cliente = ? " +
                "UNION ALL " +
                "SELECT 'MULTA', m.id_multa, CAST(m.data_vencimento AS DATETIME), " +
                "CONCAT('Multa por ', m.tipo, ' - vencimento ', DATE_FORMAT(m.data_vencimento, '%d/%m/%Y')), " +
                "m.valor, m.status " +
                "FROM multa m JOIN aluguel am ON am.id_aluguel = m.id_aluguel WHERE am.id_cliente = ? " +
                "UNION ALL " +
                "SELECT 'PAGAMENTO', p.id_pagamento, p.data_pagamento, " +
                "CONCAT('Pagamento ', p.tipo, ' via ', p.forma_pagamento, ' - comprovante ', p.numero_comprovante), " +
                "p.valor, CAST(NULL AS CHAR) " +
                "FROM pagamento p WHERE p.id_cliente = ? " +
                "UNION ALL " +
                "SELECT 'ASSINATURA', s.id_assinatura, CAST(s.data_inicio AS DATETIME), " +
                "CONCAT('Plano ', pl.nome), pl.valor_mensal, s.status " +
                "FROM assinatura s JOIN plano_assinatura pl ON pl.id_plano = s.id_plano WHERE s.id_cliente = ?" +
                ") AS historico ORDER BY data_evento DESC, tipo_evento, id_referencia DESC";

        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(HistoricoEventoDto.class),
                idCliente, idCliente, idCliente, idCliente);
    }


    public Integer inserirPagamento(Integer idCliente, Integer idUsuario, String numeroComprovante, String tipo,
                                    BigDecimal valor, String formaPagamento, LocalDateTime dataPagamento) {
        String sql = "INSERT INTO pagamento (id_cliente, id_usuario, numero_comprovante, tipo, valor, " +
                "forma_pagamento, data_pagamento) VALUES (?, ?, ?, ?, ?, ?, ?)";

        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(con -> {
            PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, idCliente);
            ps.setInt(2, idUsuario);
            ps.setString(3, numeroComprovante);
            ps.setString(4, tipo);
            ps.setBigDecimal(5, valor);
            ps.setString(6, formaPagamento);
            ps.setObject(7, dataPagamento);
            return ps;
        }, keyHolder);

        return keyHolder.getKey().intValue();
    }


    public int quitarMulta(Integer idMulta, Integer idPagamento) {
        return jdbcTemplate.update(
                "UPDATE multa SET status = 'PAGA', id_pagamento = ? WHERE id_multa = ? AND status = 'PENDENTE'",
                idPagamento, idMulta);
    }
}