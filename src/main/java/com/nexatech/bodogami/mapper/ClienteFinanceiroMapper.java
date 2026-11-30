package com.nexatech.bodogami.mapper;

import com.nexatech.bodogami.dto.AluguelResponseDto;
import com.nexatech.bodogami.dto.PendenciaResponseDto;
import com.nexatech.bodogami.model.Aluguel;
import com.nexatech.bodogami.model.Multa;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ClienteFinanceiroMapper {

    public static PendenciaResponseDto toPendenciaDto(Multa multa, LocalDate hoje) {
        if (multa == null) {
            return null;
        }

        PendenciaResponseDto dto = new PendenciaResponseDto();
        dto.setIdMulta(multa.getId());
        dto.setTipo(multa.getTipo());
        dto.setDescricao(multa.getDescricao());
        dto.setValor(multa.getValor());
        dto.setDataVencimento(multa.getDataVencimento());
        dto.setStatus(multa.getStatus());
        dto.setVencida(multa.estaVencida(hoje));
        dto.setIdAluguel(multa.getIdAluguel());
        dto.setCodigoRetirada(multa.getCodigoRetirada());

        return dto;
    }

    public static List<PendenciaResponseDto> toPendenciaDto(List<Multa> multas, LocalDate hoje) {
        List<PendenciaResponseDto> dtos = new ArrayList<>();
        for (Multa multa : multas) {
            dtos.add(toPendenciaDto(multa, hoje));
        }
        return dtos;
    }

    public static AluguelResponseDto toAluguelDto(Aluguel aluguel) {
        if (aluguel == null) {
            return null;
        }

        AluguelResponseDto dto = new AluguelResponseDto();
        dto.setId(aluguel.getId());
        dto.setCodigoRetirada(aluguel.getCodigoRetirada());
        dto.setFormaRetirada(aluguel.getFormaRetirada());
        dto.setStatus(aluguel.getStatus());
        dto.setRetiradaAgendada(aluguel.getRetiradaAgendada());
        dto.setDevolucaoAgendada(aluguel.getDevolucaoAgendada());
        dto.setDataRetirada(aluguel.getDataRetirada());
        dto.setDataPrevistaDevolucao(aluguel.getDataPrevistaDevolucao());
        dto.setDataDevolucao(aluguel.getDataDevolucao());
        dto.setQuantidadeJogos(aluguel.getQuantidadeJogos());
        dto.setValorTotal(aluguel.getValorTotal());

        return dto;
    }

    public static List<AluguelResponseDto> toAluguelDto(List<Aluguel> alugueis) {
        List<AluguelResponseDto> dtos = new ArrayList<>();
        for (Aluguel aluguel : alugueis) {
            dtos.add(toAluguelDto(aluguel));
        }
        return dtos;
    }
}