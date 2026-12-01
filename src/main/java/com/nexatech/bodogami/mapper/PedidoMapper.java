package com.nexatech.bodogami.mapper;

import com.nexatech.bodogami.dto.Pedido.EnderecoDto;
import com.nexatech.bodogami.dto.Pedido.ItemPedidoResponseDto;
import com.nexatech.bodogami.dto.Pedido.PedidoResponseDto;
import com.nexatech.bodogami.entity.Endereco;
import com.nexatech.bodogami.entity.ItemPedido;
import com.nexatech.bodogami.entity.Pedido;

import java.util.List;

public class PedidoMapper {

    public static Endereco toEntity(EnderecoDto dto) {
        if (dto == null) {
            return null;
        }

        Endereco endereco = new Endereco();
        endereco.setCep(dto.getCep());
        endereco.setLogradouro(dto.getLogradouro());
        endereco.setNumero(dto.getNumero());
        endereco.setComplemento(dto.getComplemento());
        endereco.setBairro(dto.getBairro());
        endereco.setCidade(dto.getCidade());
        endereco.setUf(dto.getUf());

        return endereco;
    }

    public static EnderecoDto toDto(Endereco endereco) {
        if (endereco == null) {
            return null;
        }

        EnderecoDto dto = new EnderecoDto();
        dto.setCep(endereco.getCep());
        dto.setLogradouro(endereco.getLogradouro());
        dto.setNumero(endereco.getNumero());
        dto.setComplemento(endereco.getComplemento());
        dto.setBairro(endereco.getBairro());
        dto.setCidade(endereco.getCidade());
        dto.setUf(endereco.getUf());

        return dto;
    }

    public static PedidoResponseDto toResponse(Pedido pedido) {
        if (pedido == null) {
            return null;
        }

        PedidoResponseDto response = new PedidoResponseDto();
        response.setId(pedido.getId());
        response.setCodigo(pedido.getCodigo());
        response.setModalidade(pedido.getModalidade());
        response.setModalidadeAluguel(pedido.getModalidadeAluguel());
        response.setStatus(pedido.getStatus());
        response.setDataHora(pedido.getDataHora());
        response.setDataRetirada(pedido.getDataRetirada());
        response.setDataDevolucao(pedido.getDataDevolucao());
        response.setDias(pedido.getDias());
        response.setEndereco(toDto(pedido.getEndereco()));
        response.setValorTotal(pedido.getValorTotal());

        if (pedido.getCliente() != null) {
            response.setClienteId(pedido.getCliente().getId());
            response.setNomeCliente(pedido.getCliente().getNome());
        }

        response.setItens(toItemResponse(pedido.getItens()));

        return response;
    }

    public static List<ItemPedidoResponseDto> toItemResponse(List<ItemPedido> itens) {
        if (itens == null) {
            return List.of();
        }

        return itens.stream()
                .map(PedidoMapper::toItemResponse)
                .toList();
    }

    public static ItemPedidoResponseDto toItemResponse(ItemPedido item) {
        if (item == null) {
            return null;
        }

        ItemPedidoResponseDto response = new ItemPedidoResponseDto();
        response.setId(item.getId());
        response.setQuantidade(item.getQuantidade());
        response.setValorDiaria(item.getValorDiaria());
        response.setDias(item.getDias());
        response.setSubtotal(item.getSubtotal());

        if (item.getJogo() != null) {
            response.setJogoId(item.getJogo().getId());
            response.setNomeJogo(item.getJogo().getNome());
        }

        return response;
    }
}
