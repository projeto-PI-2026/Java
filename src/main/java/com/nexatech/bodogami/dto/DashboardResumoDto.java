
package com.nexatech.bodogami.dto;

import java.math.BigDecimal;

public class DashboardResumoDto {

    private BigDecimal faturamento;
    private long alugueisAtivos;
    private long atrasos;
    private long inadimplentes;

    public DashboardResumoDto(
            BigDecimal faturamento,
            long alugueisAtivos,
            long atrasos,
            long inadimplentes
    ) {
        this.faturamento = faturamento;
        this.alugueisAtivos = alugueisAtivos;
        this.atrasos = atrasos;
        this.inadimplentes = inadimplentes;
    }

    public BigDecimal getFaturamento() {
        return faturamento;
    }

    public long getAlugueisAtivos() {
        return alugueisAtivos;
    }

    public long getAtrasos() {
        return atrasos;
    }

    public long getInadimplentes() {
        return inadimplentes;
    }
}
