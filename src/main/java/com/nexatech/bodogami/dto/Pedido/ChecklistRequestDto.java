package com.nexatech.bodogami.dto.Pedido;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

import java.util.ArrayList;
import java.util.List;

public class ChecklistRequestDto {

    @NotEmpty
    @Valid
    private List<ChecklistItemRequestDto> itens = new ArrayList<>();

    public List<ChecklistItemRequestDto> getItens() {
        return itens;
    }

    public void setItens(List<ChecklistItemRequestDto> itens) {
        this.itens = itens;
    }
}
