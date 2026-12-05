package com.nexatech.bodogami.dto;

public class DashboardAlugueisDto {

    private Long totalAlugueisAtivos;

    public DashboardAlugueisDto(Long totalAlugueisAtivos) {
        this.totalAlugueisAtivos = totalAlugueisAtivos;
    }

    public Long getTotalAlugueisAtivos() {
        return totalAlugueisAtivos;
    }
}