package com.nexatech.bodogami.dto.Pedido;

import com.nexatech.bodogami.entity.enums.StatusAluguel;

import java.time.LocalDateTime;

public class DevolucaoResponseDto {

    private Integer id;
    private Integer aluguelId;
    private LocalDateTime data;
    private String avaria;
    private String pecaFaltante;
    private String observacao;
    private Long diasAtraso;
    private StatusAluguel statusAluguel;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getAluguelId() {
        return aluguelId;
    }

    public void setAluguelId(Integer aluguelId) {
        this.aluguelId = aluguelId;
    }

    public LocalDateTime getData() {
        return data;
    }

    public void setData(LocalDateTime data) {
        this.data = data;
    }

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

    public Long getDiasAtraso() {
        return diasAtraso;
    }

    public void setDiasAtraso(Long diasAtraso) {
        this.diasAtraso = diasAtraso;
    }

    public StatusAluguel getStatusAluguel() {
        return statusAluguel;
    }

    public void setStatusAluguel(StatusAluguel statusAluguel) {
        this.statusAluguel = statusAluguel;
    }
}
