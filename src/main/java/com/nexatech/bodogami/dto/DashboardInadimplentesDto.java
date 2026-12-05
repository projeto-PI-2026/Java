package com.nexatech.bodogami.dto;

public class DashboardInadimplentesDto {

    private Long totalInadimplentes;

    public DashboardInadimplentesDto(Long totalInadimplentes) {
        this.totalInadimplentes = totalInadimplentes;
    }

    public Long getTotalInadimplentes() {
        return totalInadimplentes;
    }
}