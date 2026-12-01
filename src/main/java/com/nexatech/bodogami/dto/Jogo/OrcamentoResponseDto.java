package com.nexatech.bodogami.dto.Jogo;

import com.nexatech.bodogami.entity.enums.ModalidadeAluguel;

import java.math.BigDecimal;

public class OrcamentoResponseDto {

    private Integer jogoId;
    private String nome;
    private BigDecimal valorDiaria;
    private Integer dias;
    private ModalidadeAluguel modalidade;
    private BigDecimal valorTotal;

    public OrcamentoResponseDto(
            Integer jogoId,
            String nome,
            BigDecimal valorDiaria,
            Integer dias,
            ModalidadeAluguel modalidade,
            BigDecimal valorTotal
    ) {
        this.jogoId = jogoId;
        this.nome = nome;
        this.valorDiaria = valorDiaria;
        this.dias = dias;
        this.modalidade = modalidade;
        this.valorTotal = valorTotal;
    }

    public Integer getJogoId() {
        return jogoId;
    }

    public String getNome() {
        return nome;
    }

    public BigDecimal getValorDiaria() {
        return valorDiaria;
    }

    public Integer getDias() {
        return dias;
    }

    public ModalidadeAluguel getModalidade() {
        return modalidade;
    }

    public BigDecimal getValorTotal() {
        return valorTotal;
    }
}
