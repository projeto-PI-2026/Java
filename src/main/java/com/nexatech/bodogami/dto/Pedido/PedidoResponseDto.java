package com.nexatech.bodogami.dto.Pedido;

import com.nexatech.bodogami.entity.enums.ModalidadeAluguel;
import com.nexatech.bodogami.entity.enums.ModalidadePedido;
import com.nexatech.bodogami.entity.enums.StatusPedido;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class PedidoResponseDto {

    private Integer id;
    private Integer clienteId;
    private String nomeCliente;
    private String codigo;
    private ModalidadePedido modalidade;
    private ModalidadeAluguel modalidadeAluguel;
    private StatusPedido status;
    private LocalDateTime dataHora;
    private LocalDate dataRetirada;
    private LocalDate dataDevolucao;
    private Integer dias;
    private EnderecoDto endereco;
    private BigDecimal valorTotal;
    private List<ItemPedidoResponseDto> itens = new ArrayList<>();

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getClienteId() {
        return clienteId;
    }

    public void setClienteId(Integer clienteId) {
        this.clienteId = clienteId;
    }

    public String getNomeCliente() {
        return nomeCliente;
    }

    public void setNomeCliente(String nomeCliente) {
        this.nomeCliente = nomeCliente;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public ModalidadePedido getModalidade() {
        return modalidade;
    }

    public void setModalidade(ModalidadePedido modalidade) {
        this.modalidade = modalidade;
    }

    public ModalidadeAluguel getModalidadeAluguel() {
        return modalidadeAluguel;
    }

    public void setModalidadeAluguel(ModalidadeAluguel modalidadeAluguel) {
        this.modalidadeAluguel = modalidadeAluguel;
    }

    public StatusPedido getStatus() {
        return status;
    }

    public void setStatus(StatusPedido status) {
        this.status = status;
    }

    public LocalDateTime getDataHora() {
        return dataHora;
    }

    public void setDataHora(LocalDateTime dataHora) {
        this.dataHora = dataHora;
    }

    public LocalDate getDataRetirada() {
        return dataRetirada;
    }

    public void setDataRetirada(LocalDate dataRetirada) {
        this.dataRetirada = dataRetirada;
    }

    public LocalDate getDataDevolucao() {
        return dataDevolucao;
    }

    public void setDataDevolucao(LocalDate dataDevolucao) {
        this.dataDevolucao = dataDevolucao;
    }

    public Integer getDias() {
        return dias;
    }

    public void setDias(Integer dias) {
        this.dias = dias;
    }

    public EnderecoDto getEndereco() {
        return endereco;
    }

    public void setEndereco(EnderecoDto endereco) {
        this.endereco = endereco;
    }

    public BigDecimal getValorTotal() {
        return valorTotal;
    }

    public void setValorTotal(BigDecimal valorTotal) {
        this.valorTotal = valorTotal;
    }

    public List<ItemPedidoResponseDto> getItens() {
        return itens;
    }

    public void setItens(List<ItemPedidoResponseDto> itens) {
        this.itens = itens;
    }
}
