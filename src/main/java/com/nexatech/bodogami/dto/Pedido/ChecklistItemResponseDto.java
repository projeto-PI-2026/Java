package com.nexatech.bodogami.dto.Pedido;

public class ChecklistItemResponseDto {

    private Integer id;
    private Integer itemPedidoId;
    private Integer jogoId;
    private String nomeJogo;
    private Boolean conferido;
    private String observacao;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getItemPedidoId() {
        return itemPedidoId;
    }

    public void setItemPedidoId(Integer itemPedidoId) {
        this.itemPedidoId = itemPedidoId;
    }

    public Integer getJogoId() {
        return jogoId;
    }

    public void setJogoId(Integer jogoId) {
        this.jogoId = jogoId;
    }

    public String getNomeJogo() {
        return nomeJogo;
    }

    public void setNomeJogo(String nomeJogo) {
        this.nomeJogo = nomeJogo;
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
