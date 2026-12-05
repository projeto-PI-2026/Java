package com.nexatech.bodogami.mapper;

import com.nexatech.bodogami.dto.Aluguel.AluguelResponseDto;
import com.nexatech.bodogami.dto.Aluguel.ItemAluguelResponseDto;
import com.nexatech.bodogami.entity.Aluguel;
import com.nexatech.bodogami.entity.ItemAluguel;
import com.nexatech.bodogami.entity.enums.StatusAluguel;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

public class AluguelMapper {

    public static AluguelResponseDto toResponse(Aluguel aluguel) {
        if (aluguel == null) {
            return null;
        }

        AluguelResponseDto response = new AluguelResponseDto();
        response.setId(aluguel.getId());
        response.setStatus(aluguel.getStatus());
        response.setDataRetirada(aluguel.getDataRetirada());
        response.setDataPrevista(aluguel.getDataPrevista());
        response.setDataDevolucao(aluguel.getDataDevolucao());
        response.setDiasAtraso(calcularDiasAtraso(aluguel));
        response.setValorTotal(aluguel.getValorTotal());
        response.setItens(toItemResponse(aluguel.getItens()));

        if (aluguel.getPedido() != null) {
            response.setPedidoId(aluguel.getPedido().getId());
        }
        if (aluguel.getCliente() != null) {
            response.setClienteId(aluguel.getCliente().getId());
            response.setNomeCliente(aluguel.getCliente().getNome());
        }

        return response;
    }

    public static List<AluguelResponseDto> toResponse(List<Aluguel> alugueis) {
        if (alugueis == null) {
            return List.of();
        }

        return alugueis.stream()
                .map(AluguelMapper::toResponse)
                .toList();
    }

    public static ItemAluguelResponseDto toItemResponse(ItemAluguel item) {
        if (item == null) {
            return null;
        }

        ItemAluguelResponseDto response = new ItemAluguelResponseDto();
        response.setId(item.getId());
        response.setEstadoSaida(item.getEstadoSaida());
        response.setEstadoRetorno(item.getEstadoRetorno());

        if (item.getExemplar() != null) {
            response.setExemplarId(item.getExemplar().getId());
            response.setCodigoJogo(item.getExemplar().getCodigoJogo());
            if (item.getExemplar().getJogo() != null) {
                response.setJogoId(item.getExemplar().getJogo().getId());
                response.setNomeJogo(item.getExemplar().getJogo().getNome());
            }
        }

        return response;
    }

    public static List<ItemAluguelResponseDto> toItemResponse(List<ItemAluguel> itens) {
        if (itens == null) {
            return List.of();
        }

        return itens.stream()
                .map(AluguelMapper::toItemResponse)
                .toList();
    }

    public static Long calcularDiasAtraso(Aluguel aluguel) {
        if (aluguel.getDataPrevista() == null) {
            return 0L;
        }

        LocalDate referencia = aluguel.getStatus() == StatusAluguel.DEVOLVIDO
                && aluguel.getDataDevolucao() != null
                ? aluguel.getDataDevolucao()
                : LocalDate.now();

        return Math.max(0L, ChronoUnit.DAYS.between(aluguel.getDataPrevista(), referencia));
    }
}
