package com.nexatech.bodogami.mapper;

import com.nexatech.bodogami.dto.Pedido.ChecklistItemResponseDto;
import com.nexatech.bodogami.entity.ChecklistRetirada;

import java.util.List;

public class ChecklistMapper {

    public static ChecklistItemResponseDto toResponse(ChecklistRetirada checklist) {
        if (checklist == null) {
            return null;
        }

        ChecklistItemResponseDto response = new ChecklistItemResponseDto();
        response.setId(checklist.getId());
        response.setConferido(checklist.getConferido());
        response.setObservacao(checklist.getObservacao());

        if (checklist.getItemPedido() != null) {
            response.setItemPedidoId(checklist.getItemPedido().getId());
            if (checklist.getItemPedido().getJogo() != null) {
                response.setJogoId(checklist.getItemPedido().getJogo().getId());
                response.setNomeJogo(checklist.getItemPedido().getJogo().getNome());
            }
        }

        return response;
    }

    public static List<ChecklistItemResponseDto> toResponse(List<ChecklistRetirada> checklists) {
        if (checklists == null) {
            return List.of();
        }

        return checklists.stream()
                .map(ChecklistMapper::toResponse)
                .toList();
    }
}
