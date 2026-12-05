package com.nexatech.bodogami.dto;

import java.math.BigDecimal;

public class DashboardFaturamentoDto {

    private BigDecimal faturamento;

    public DashboardFaturamentoDto(BigDecimal faturamento) {
        this.faturamento = faturamento;
    }

    public BigDecimal getFaturamento() {
        return faturamento;
    }
}