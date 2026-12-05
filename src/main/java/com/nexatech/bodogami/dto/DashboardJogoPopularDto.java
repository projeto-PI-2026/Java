package com.nexatech.bodogami.dto;

public class DashboardJogoPopularDto {

    private Integer idJogo;
    private String nomeJogo;
    private Long totalAlugueis;

    public DashboardJogoPopularDto(
            Integer idJogo,
            String nomeJogo,
            Long totalAlugueis
    ) {
        this.idJogo = idJogo;
        this.nomeJogo = nomeJogo;
        this.totalAlugueis = totalAlugueis;
    }

    public Integer getIdJogo() {
        return idJogo;
    }

    public String getNomeJogo() {
        return nomeJogo;
    }

    public Long getTotalAlugueis() {
        return totalAlugueis;
    }
}