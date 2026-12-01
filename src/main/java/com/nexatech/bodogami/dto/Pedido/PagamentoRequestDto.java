package com.nexatech.bodogami.dto.Pedido;

import com.nexatech.bodogami.entity.enums.FormaPagamento;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public class PagamentoRequestDto {

    @NotNull
    private FormaPagamento forma;

    @Positive
    private BigDecimal valor;

    public FormaPagamento getForma() {
        return forma;
    }

    public void setForma(FormaPagamento forma) {
        this.forma = forma;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public void setValor(BigDecimal valor) {
        this.valor = valor;
    }
}
