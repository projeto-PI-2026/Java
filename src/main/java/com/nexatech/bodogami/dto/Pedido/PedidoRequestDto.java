package com.nexatech.bodogami.dto.Pedido;

import com.nexatech.bodogami.entity.enums.ModalidadeAluguel;
import com.nexatech.bodogami.entity.enums.ModalidadePedido;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PedidoRequestDto {

    private Integer clienteId;

    @NotEmpty
    @Valid
    private List<ItemPedidoRequestDto> itens = new ArrayList<>();

    @NotNull
    private ModalidadePedido modalidade;

    @NotNull
    private LocalDate dataRetirada;

    @NotNull
    private LocalDate dataDevolucao;

    @Valid
    private EnderecoDto endereco;

    private ModalidadeAluguel modalidadeAluguel;

    public Integer getClienteId() {
        return clienteId;
    }

    public void setClienteId(Integer clienteId) {
        this.clienteId = clienteId;
    }

    public List<ItemPedidoRequestDto> getItens() {
        return itens;
    }

    public void setItens(List<ItemPedidoRequestDto> itens) {
        this.itens = itens;
    }

    public ModalidadePedido getModalidade() {
        return modalidade;
    }

    public void setModalidade(ModalidadePedido modalidade) {
        this.modalidade = modalidade;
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

    public EnderecoDto getEndereco() {
        return endereco;
    }

    public void setEndereco(EnderecoDto endereco) {
        this.endereco = endereco;
    }

    public ModalidadeAluguel getModalidadeAluguel() {
        return modalidadeAluguel;
    }

    public void setModalidadeAluguel(ModalidadeAluguel modalidadeAluguel) {
        this.modalidadeAluguel = modalidadeAluguel;
    }
}
