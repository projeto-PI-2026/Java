package com.nexatech.bodogami.dto;

public class DashboardAtrasosDto {

    private Long totalAlugueisAtrasados;

    public DashboardAtrasosDto(Long totalAlugueisAtrasados) {
        this.totalAlugueisAtrasados = totalAlugueisAtrasados;
    }

    public Long getTotalAlugueisAtrasados() {
        return totalAlugueisAtrasados;
    }
}