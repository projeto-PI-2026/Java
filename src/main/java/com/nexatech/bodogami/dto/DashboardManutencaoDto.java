package com.nexatech.bodogami.dto;

public class DashboardManutencaoDto {

    private String codigoExemplar;
    private String nomeJogo;
    private String estadoConservacao;

    public DashboardManutencaoDto(
            String codigoExemplar,
            String nomeJogo,
            String estadoConservacao
    ) {
        this.codigoExemplar = codigoExemplar;
        this.nomeJogo = nomeJogo;
        this.estadoConservacao = estadoConservacao;
    }

    public String getCodigoExemplar() {
        return codigoExemplar;
    }

    public String getNomeJogo() {
        return nomeJogo;
    }

    public String getEstadoConservacao() {
        return estadoConservacao;
    }
}