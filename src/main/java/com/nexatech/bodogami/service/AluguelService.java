package com.nexatech.bodogami.service;

import com.nexatech.bodogami.entity.Aluguel;
import com.nexatech.bodogami.entity.ChecklistRetirada;
import com.nexatech.bodogami.entity.Exemplar;
import com.nexatech.bodogami.entity.ItemAluguel;
import com.nexatech.bodogami.entity.ItemPedido;
import com.nexatech.bodogami.entity.Pedido;
import com.nexatech.bodogami.entity.enums.StatusAluguel;
import com.nexatech.bodogami.entity.enums.StatusPagamento;
import com.nexatech.bodogami.entity.enums.StatusPedido;
import com.nexatech.bodogami.exception.ExemplarIndisponivelException;
import com.nexatech.bodogami.exception.PedidoInvalidoException;
import com.nexatech.bodogami.repository.AluguelRepository;
import com.nexatech.bodogami.repository.ChecklistRetiradaRepository;
import com.nexatech.bodogami.repository.ExemplarRepository;
import com.nexatech.bodogami.repository.PagamentoRepository;
import com.nexatech.bodogami.repository.PedidoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class AluguelService {

    private static final List<String> STATUS_EXEMPLAR_DISPONIVEL = List.of("Disponível");

    private final AluguelRepository aluguelRepository;
    private final PedidoRepository pedidoRepository;
    private final ChecklistRetiradaRepository checklistRepository;
    private final PagamentoRepository pagamentoRepository;
    private final ExemplarRepository exemplarRepository;

    public AluguelService(
            AluguelRepository aluguelRepository,
            PedidoRepository pedidoRepository,
            ChecklistRetiradaRepository checklistRepository,
            PagamentoRepository pagamentoRepository,
            ExemplarRepository exemplarRepository
    ) {
        this.aluguelRepository = aluguelRepository;
        this.pedidoRepository = pedidoRepository;
        this.checklistRepository = checklistRepository;
        this.pagamentoRepository = pagamentoRepository;
        this.exemplarRepository = exemplarRepository;
    }

    @Transactional
    public Aluguel iniciarSePronto(Pedido pedido) {
        if (pedido == null || pedido.getId() == null) {
            return null;
        }

        Aluguel existente = aluguelRepository.findByPedidoId(pedido.getId()).orElse(null);
        if (existente != null) {
            return existente;
        }

        if (pedido.getStatus() == StatusPedido.CANCELADO || pedido.getStatus() == StatusPedido.DEVOLVIDO) {
            return null;
        }

        if (!checklistCompleto(pedido) || !pagamentoConfirmado(pedido)) {
            return null;
        }

        Aluguel aluguel = new Aluguel();
        aluguel.setPedido(pedido);
        aluguel.setCliente(pedido.getCliente());
        aluguel.setStatus(StatusAluguel.ATIVO);
        aluguel.setDataRetirada(LocalDate.now());
        aluguel.setDataPrevista(pedido.getDataDevolucao());
        aluguel.setValorTotal(pedido.getValorTotal());

        for (ItemPedido item : pedido.getItens()) {
            List<Exemplar> disponiveis = exemplarRepository.findByJogoIdAndStatusIn(
                    item.getJogo().getId(),
                    STATUS_EXEMPLAR_DISPONIVEL
            );

            if (disponiveis.size() < item.getQuantidade()) {
                throw new ExemplarIndisponivelException(
                        "Não há exemplares disponíveis para o jogo " + item.getJogo().getNome()
                );
            }

            for (int i = 0; i < item.getQuantidade(); i++) {
                Exemplar exemplar = disponiveis.get(i);
                exemplar.setStatus("Alugado");
                exemplarRepository.save(exemplar);

                ItemAluguel itemAluguel = new ItemAluguel();
                itemAluguel.setExemplar(exemplar);
                itemAluguel.setEstadoSaida(exemplar.getEstadoConservacao());
                aluguel.adicionarItem(itemAluguel);
            }
        }

        Aluguel aluguelSalvo = aluguelRepository.save(aluguel);
        pedido.setStatus(StatusPedido.RETIRADO);
        pedidoRepository.save(pedido);

        return aluguelSalvo;
    }

    private boolean checklistCompleto(Pedido pedido) {
        List<ChecklistRetirada> checklists = checklistRepository.findByPedidoId(pedido.getId());
        if (checklists.isEmpty()) {
            return false;
        }

        Map<Integer, ChecklistRetirada> porItem = checklists.stream()
                .filter(checklist -> checklist.getItemPedido() != null)
                .collect(Collectors.toMap(
                        checklist -> checklist.getItemPedido().getId(),
                        Function.identity(),
                        (primeiro, segundo) -> segundo
                ));

        for (ItemPedido item : pedido.getItens()) {
            ChecklistRetirada checklist = porItem.get(item.getId());
            if (checklist == null || !Boolean.TRUE.equals(checklist.getConferido())) {
                return false;
            }
        }

        return true;
    }

    private boolean pagamentoConfirmado(Pedido pedido) {
        return pagamentoRepository.existsByPedidoIdAndStatus(
                pedido.getId(),
                StatusPagamento.PAGO
        );
    }
}
