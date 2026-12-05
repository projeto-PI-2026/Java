package com.nexatech.bodogami.dto.Jogo;

import java.time.LocalDate;

public class DisponibilidadeResponseDto {

    private Integer jogoId;
    private String nome;
    private LocalDate inicio;
    private LocalDate fim;
    private Long quantidadeTotal;
    private Long quantidadeReservada;
    private Long quantidadeDisponivel;
    private Boolean disponivel;

    public DisponibilidadeResponseDto(
            Integer jogoId,
            String nome,
            LocalDate inicio,
            LocalDate fim,
            Long quantidadeTotal,
            Long quantidadeReservada,
            Long quantidadeDisponivel,
            Boolean disponivel
    ) {
        this.jogoId = jogoId;
        this.nome = nome;
        this.inicio = inicio;
        this.fim = fim;
        this.quantidadeTotal = quantidadeTotal;
        this.quantidadeReservada = quantidadeReservada;
        this.quantidadeDisponivel = quantidadeDisponivel;
        this.disponivel = disponivel;
    }

    public Integer getJogoId() {
        return jogoId;
    }

    public String getNome() {
        return nome;
    }

    public LocalDate getInicio() {
        return inicio;
    }

    public LocalDate getFim() {
        return fim;
    }

    public Long getQuantidadeTotal() {
        return quantidadeTotal;
    }

    public Long getQuantidadeReservada() {
        return quantidadeReservada;
    }

    public Long getQuantidadeDisponivel() {
        return quantidadeDisponivel;
    }

    public Boolean getDisponivel() {
        return disponivel;
    }
}
