package com.nexatech.bodogami.dto;

import java.time.LocalDate;

public class DashboardProximaRetiradaDto {

    private String codigoPedido;
    private String nomeCliente;
    private LocalDate dataRetirada;

    public DashboardProximaRetiradaDto(
            String codigoPedido,
            String nomeCliente,
            LocalDate dataRetirada
    ) {
        this.codigoPedido = codigoPedido;
        this.nomeCliente = nomeCliente;
        this.dataRetirada = dataRetirada;
    }

    public String getCodigoPedido() {
        return codigoPedido;
    }

    public String getNomeCliente() {
        return nomeCliente;
    }

    public LocalDate getDataRetirada() {
        return dataRetirada;
    }
}