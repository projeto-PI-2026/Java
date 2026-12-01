package com.nexatech.bodogami.mapper;

import com.nexatech.bodogami.dto.Pedido.PagamentoResponseDto;
import com.nexatech.bodogami.entity.Pagamento;

public class PagamentoMapper {

    public static PagamentoResponseDto toResponse(Pagamento pagamento) {
        if (pagamento == null) {
            return null;
        }

        PagamentoResponseDto response = new PagamentoResponseDto();
        response.setId(pagamento.getId());
        response.setForma(pagamento.getForma());
        response.setStatus(pagamento.getStatus());
        response.setValor(pagamento.getValor());
        response.setData(pagamento.getData());

        if (pagamento.getPedido() != null) {
            response.setPedidoId(pagamento.getPedido().getId());
        }
        if (pagamento.getAluguel() != null) {
            response.setAluguelId(pagamento.getAluguel().getId());
        }

        return response;
    }
}
