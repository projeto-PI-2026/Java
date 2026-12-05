package com.nexatech.bodogami.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class Aluguel {

    private Integer id;
    private String codigoRetirada;
    private String formaRetirada;
    private String status;
    private LocalDateTime dataCriacao;
    private LocalDateTime retiradaAgendada;
    private LocalDateTime devolucaoAgendada;
    private LocalDateTime dataRetirada;
    private LocalDate dataPrevistaDevolucao;
    private LocalDateTime dataDevolucao;
    private Integer quantidadeJogos;
    private BigDecimal valorTotal;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getCodigoRetirada() {
        return codigoRetirada;
    }

    public void setCodigoRetirada(String codigoRetirada) {
        this.codigoRetirada = codigoRetirada;
    }

    public String getFormaRetirada() {
        return formaRetirada;
    }

    public void setFormaRetirada(String formaRetirada) {
        this.formaRetirada = formaRetirada;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getDataCriacao() {
        return dataCriacao;
    }

    public void setDataCriacao(LocalDateTime dataCriacao) {
        this.dataCriacao = dataCriacao;
    }

    public LocalDateTime getRetiradaAgendada() {
        return retiradaAgendada;
    }

    public void setRetiradaAgendada(LocalDateTime retiradaAgendada) {
        this.retiradaAgendada = retiradaAgendada;
    }

    public LocalDateTime getDevolucaoAgendada() {
        return devolucaoAgendada;
    }

    public void setDevolucaoAgendada(LocalDateTime devolucaoAgendada) {
        this.devolucaoAgendada = devolucaoAgendada;
    }

    public LocalDateTime getDataRetirada() {
        return dataRetirada;
    }

    public void setDataRetirada(LocalDateTime dataRetirada) {
        this.dataRetirada = dataRetirada;
    }

    public LocalDate getDataPrevistaDevolucao() {
        return dataPrevistaDevolucao;
    }

    public void setDataPrevistaDevolucao(LocalDate dataPrevistaDevolucao) {
        this.dataPrevistaDevolucao = dataPrevistaDevolucao;
    }

    public LocalDateTime getDataDevolucao() {
        return dataDevolucao;
    }

    public void setDataDevolucao(LocalDateTime dataDevolucao) {
        this.dataDevolucao = dataDevolucao;
    }

    public Integer getQuantidadeJogos() {
        return quantidadeJogos;
    }

    public void setQuantidadeJogos(Integer quantidadeJogos) {
        this.quantidadeJogos = quantidadeJogos;
    }

    public BigDecimal getValorTotal() {
        return valorTotal;
    }

    public void setValorTotal(BigDecimal valorTotal) {
        this.valorTotal = valorTotal;
    }
}
