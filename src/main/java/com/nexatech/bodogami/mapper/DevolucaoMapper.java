package com.nexatech.bodogami.mapper;

import com.nexatech.bodogami.dto.Pedido.DevolucaoResponseDto;
import com.nexatech.bodogami.entity.Devolucao;

public class DevolucaoMapper {

    public static DevolucaoResponseDto toResponse(Devolucao devolucao, Long diasAtraso) {
        if (devolucao == null) {
            return null;
        }

        DevolucaoResponseDto response = new DevolucaoResponseDto();
        response.setId(devolucao.getId());
        response.setData(devolucao.getData());
        response.setAvaria(devolucao.getAvaria());
        response.setPecaFaltante(devolucao.getPecaFaltante());
        response.setObservacao(devolucao.getObservacao());
        response.setDiasAtraso(diasAtraso);

        if (devolucao.getAluguel() != null) {
            response.setAluguelId(devolucao.getAluguel().getId());
            response.setStatusAluguel(devolucao.getAluguel().getStatus());
        }

        return response;
    }
}
