package com.nexatech.bodogami.mapper;

import com.nexatech.bodogami.dto.Jogo.ExemplarRequestDto;
import com.nexatech.bodogami.dto.Jogo.ExemplarResponseDto;
import com.nexatech.bodogami.entity.Exemplar;

import java.util.List;

public class ExemplarMapper {

    public static Exemplar toEntity(ExemplarRequestDto request) {
        if (request == null) {
            return null;
        }

        Exemplar exemplar = new Exemplar();
        exemplar.setCodigoJogo(request.getCodigoJogo());
        exemplar.setEstadoConservacao(request.getEstadoConservacao());
        exemplar.setDataAquisicao(request.getDataAquisicao());
        exemplar.setStatus(request.getStatus());

        return exemplar;
    }

    public static ExemplarResponseDto toResponse(Exemplar exemplar) {
        if (exemplar == null) {
            return null;
        }

        ExemplarResponseDto response = new ExemplarResponseDto();
        response.setId(exemplar.getId());
        response.setCodigoJogo(exemplar.getCodigoJogo());
        response.setEstadoConservacao(exemplar.getEstadoConservacao());
        response.setStatus(exemplar.getStatus());
        response.setDataAquisicao(exemplar.getDataAquisicao());

        if (exemplar.getJogo() != null) {
            response.setJogoId(exemplar.getJogo().getId());
        }

        return response;
    }

    public static List<ExemplarResponseDto> toResponse(List<Exemplar> exemplares) {
        if (exemplares == null) {
            return null;
        }

        return exemplares.stream()
                .map(ExemplarMapper::toResponse)
                .toList();
    }
}
