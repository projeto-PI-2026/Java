package com.nexatech.bodogami.dto.Pedido;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class ChecklistItemRequestDto {

    @NotNull
    private Integer itemPedidoId;

    @NotNull
    private Boolean conferido;

    @Size(max = 200)
    private String observacao;

    public Integer getItemPedidoId() {
        return itemPedidoId;
    }

    public void setItemPedidoId(Integer itemPedidoId) {
        this.itemPedidoId = itemPedidoId;
    }

    public Boolean getConferido() {
        return conferido;
    }

    public void setConferido(Boolean conferido) {
        this.conferido = conferido;
    }

    public String getObservacao() {
        return observacao;
    }

    public void setObservacao(String observacao) {
        this.observacao = observacao;
    }
}
