package com.nexatech.bodogami.dto.Pedido;

import com.nexatech.bodogami.entity.enums.FormaPagamento;
import com.nexatech.bodogami.entity.enums.StatusPagamento;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class PagamentoResponseDto {

    private Integer id;
    private Integer pedidoId;
    private Integer aluguelId;
    private FormaPagamento forma;
    private StatusPagamento status;
    private BigDecimal valor;
    private LocalDateTime data;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getPedidoId() {
        return pedidoId;
    }

    public void setPedidoId(Integer pedidoId) {
        this.pedidoId = pedidoId;
    }

    public Integer getAluguelId() {
        return aluguelId;
    }

    public void setAluguelId(Integer aluguelId) {
        this.aluguelId = aluguelId;
    }

    public FormaPagamento getForma() {
        return forma;
    }

    public void setForma(FormaPagamento forma) {
        this.forma = forma;
    }

    public StatusPagamento getStatus() {
        return status;
    }

    public void setStatus(StatusPagamento status) {
        this.status = status;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public void setValor(BigDecimal valor) {
        this.valor = valor;
    }

    public LocalDateTime getData() {
        return data;
    }

    public void setData(LocalDateTime data) {
        this.data = data;
    }
}
