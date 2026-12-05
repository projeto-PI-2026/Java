package com.nexatech.bodogami.dto.Cliente;

public class InicioClienteResponseDto {

    private Long totalJogos;

    public InicioClienteResponseDto(Long totalJogos) {
        this.totalJogos = totalJogos;
    }

    public Long getTotalJogos() {
        return totalJogos;
    }
}