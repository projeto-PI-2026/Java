package com.nexatech.bodogami.dto.Jogo;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public class ExemplarRequestDto {

    @NotBlank(message = "Informe o código do exemplar")
    @Size(max = 45)
    private String codigoJogo;

    @NotBlank(message = "Informe o estado de conservação")
    @Size(max = 45)
    private String estadoConservacao;

    private LocalDateTime dataAquisicao;

    @Size(max = 45)
    private String status;

    public String getCodigoJogo() {
        return codigoJogo;
    }

    public void setCodigoJogo(String codigoJogo) {
        this.codigoJogo = codigoJogo;
    }

    public String getEstadoConservacao() {
        return estadoConservacao;
    }

    public void setEstadoConservacao(String estadoConservacao) {
        this.estadoConservacao = estadoConservacao;
    }

    public LocalDateTime getDataAquisicao() {
        return dataAquisicao;
    }

    public void setDataAquisicao(LocalDateTime dataAquisicao) {
        this.dataAquisicao = dataAquisicao;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
