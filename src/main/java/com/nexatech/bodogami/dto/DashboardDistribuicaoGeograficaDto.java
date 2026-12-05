package com.nexatech.bodogami.dto;

public class DashboardDistribuicaoGeograficaDto {

    private String cidade;
    private Long totalClientes;

    public DashboardDistribuicaoGeograficaDto(
            String cidade,
            Long totalClientes
    ) {
        this.cidade = cidade;
        this.totalClientes = totalClientes;
    }

    public String getCidade() {
        return cidade;
    }

    public Long getTotalClientes() {
        return totalClientes;
    }
}