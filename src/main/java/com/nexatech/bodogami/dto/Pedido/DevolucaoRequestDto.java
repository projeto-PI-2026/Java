package com.nexatech.bodogami.dto.Pedido;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;

import java.util.ArrayList;
import java.util.List;

public class DevolucaoRequestDto {

    @Size(max = 200)
    private String avaria;

    @Size(max = 200)
    private String pecaFaltante;

    @Size(max = 200)
    private String observacao;

    @Valid
    private List<DevolucaoItemRequestDto> itens = new ArrayList<>();

    public String getAvaria() {
        return avaria;
    }

    public void setAvaria(String avaria) {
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

    public List<DevolucaoItemRequestDto> getItens() {
        return itens;
    }

    public void setItens(List<DevolucaoItemRequestDto> itens) {
        this.itens = itens;
    }
}
