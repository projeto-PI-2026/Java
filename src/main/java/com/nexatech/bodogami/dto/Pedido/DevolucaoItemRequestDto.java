package com.nexatech.bodogami.dto.Pedido;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class DevolucaoItemRequestDto {

    @NotNull
    private Integer exemplarId;

    @Size(max = 45)
    private String estadoRetorno;

    private Boolean avaria;

    @Size(max = 200)
    private String pecaFaltante;

    @Size(max = 200)
    private String observacao;

    public Integer getExemplarId() {
        return exemplarId;
    }

    public void setExemplarId(Integer exemplarId) {
        this.exemplarId = exemplarId;
    }

    public String getEstadoRetorno() {
        return estadoRetorno;
    }

    public void setEstadoRetorno(String estadoRetorno) {
        this.estadoRetorno = estadoRetorno;
    }

    public Boolean getAvaria() {
        return avaria;
    }

    public void setAvaria(Boolean avaria) {
        this.avaria = avaria;
    }

    public String getPecaFaltante() {
        return pecaFaltante;
    }

    public void setPecaFaltante(String pecaFaltante) {
        this.pecaFaltante = pecaFaltante;
    }

    public String getObservacao() {
        return observacao;
    }

    public void setObservacao(String observacao) {
        this.observacao = observacao;
    }
}
