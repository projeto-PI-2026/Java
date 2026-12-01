package com.nexatech.bodogami.dto.Aluguel;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class InadimplenciaResponseDto {

    private Integer clienteId;
    private String nome;
    private Boolean bloqueado;
    private Integer quantidadeAtrasos;
    private BigDecimal valorPendente;
    private List<AluguelResponseDto> alugueis = new ArrayList<>();

    public Integer getClienteId() {
        return clienteId;
    }

    public void setClienteId(Integer clienteId) {
        this.clienteId = clienteId;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public Boolean getBloqueado() {
        return bloqueado;
    }

    public void setBloqueado(Boolean bloqueado) {
        this.bloqueado = bloqueado;
    }

    public Integer getQuantidadeAtrasos() {
        return quantidadeAtrasos;
    }

    public void setQuantidadeAtrasos(Integer quantidadeAtrasos) {
        this.quantidadeAtrasos = quantidadeAtrasos;
    }

    public BigDecimal getValorPendente() {
        return valorPendente;
    }

    public void setValorPendente(BigDecimal valorPendente) {
        this.valorPendente = valorPendente;
    }

    public List<AluguelResponseDto> getAlugueis() {
        return alugueis;
    }

    public void setAlugueis(List<AluguelResponseDto> alugueis) {
        this.alugueis = alugueis;
    }
}
