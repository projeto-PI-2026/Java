package com.nexatech.bodogami.service;

import com.nexatech.bodogami.entity.Aluguel;
import com.nexatech.bodogami.entity.ChecklistRetirada;
import com.nexatech.bodogami.entity.Cliente;
import com.nexatech.bodogami.entity.Exemplar;
import com.nexatech.bodogami.entity.ItemPedido;
import com.nexatech.bodogami.entity.Jogo;
import com.nexatech.bodogami.entity.Pedido;
import com.nexatech.bodogami.entity.enums.StatusAluguel;
import com.nexatech.bodogami.entity.enums.StatusPagamento;
import com.nexatech.bodogami.entity.enums.StatusPedido;
import com.nexatech.bodogami.repository.AluguelRepository;
import com.nexatech.bodogami.repository.ChecklistRetiradaRepository;
import com.nexatech.bodogami.repository.ExemplarRepository;
import com.nexatech.bodogami.repository.PagamentoRepository;
import com.nexatech.bodogami.repository.PedidoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AluguelServiceTest {

    @Mock
    private AluguelRepository aluguelRepository;

    @Mock
    private PedidoRepository pedidoRepository;

    @Mock
    private ChecklistRetiradaRepository checklistRepository;

    @Mock
    private PagamentoRepository pagamentoRepository;

    @Mock
    private ExemplarRepository exemplarRepository;

    @InjectMocks
    private AluguelService aluguelService;

    @Test
    void iniciaAluguelQuandoChecklistEPagamentoEstaoProntos() {
        Pedido pedido = pedidoComItem();
        ChecklistRetirada checklist = new ChecklistRetirada();
        checklist.setItemPedido(pedido.getItens().get(0));
        checklist.setConferido(true);

        Exemplar exemplar = new Exemplar();
        exemplar.setId(20);
        exemplar.setStatus("Disponível");
        exemplar.setEstadoConservacao("Novo");

        when(aluguelRepository.findByPedidoId(1)).thenReturn(Optional.empty());
        when(checklistRepository.findByPedidoId(1)).thenReturn(List.of(checklist));
        when(pagamentoRepository.existsByPedidoIdAndStatus(1, StatusPagamento.PAGO)).thenReturn(true);
        when(exemplarRepository.findByJogoIdAndStatusIn(10, List.of("Disponível")))
                .thenReturn(List.of(exemplar));
        when(aluguelRepository.save(any(Aluguel.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Aluguel aluguel = aluguelService.iniciarSePronto(pedido);

        assertEquals(StatusAluguel.ATIVO, aluguel.getStatus());
        assertEquals(StatusPedido.RETIRADO, pedido.getStatus());
        assertEquals("Alugado", exemplar.getStatus());
        verify(pedidoRepository).save(pedido);
    }

    @Test
    void naoIniciaAluguelSemPagamento() {
        Pedido pedido = pedidoComItem();
        ChecklistRetirada checklist = new ChecklistRetirada();
        checklist.setItemPedido(pedido.getItens().get(0));
        checklist.setConferido(true);

        when(aluguelRepository.findByPedidoId(1)).thenReturn(Optional.empty());
        when(checklistRepository.findByPedidoId(1)).thenReturn(List.of(checklist));
        when(pagamentoRepository.existsByPedidoIdAndStatus(1, StatusPagamento.PAGO)).thenReturn(false);

        assertNull(aluguelService.iniciarSePronto(pedido));
        verify(aluguelRepository, never()).save(any(Aluguel.class));
    }

    private Pedido pedidoComItem() {
        Cliente cliente = new Cliente();
        cliente.setId(1);

        Jogo jogo = new Jogo();
        jogo.setId(10);
        jogo.setNome("Catan");

        ItemPedido item = new ItemPedido();
        item.setId(1);
        item.setJogo(jogo);
        item.setQuantidade(1);
        item.setValorDiaria(new BigDecimal("10.00"));
        item.setDias(3);
        item.setSubtotal(new BigDecimal("30.00"));

        Pedido pedido = new Pedido();
        pedido.setId(1);
        pedido.setCliente(cliente);
        pedido.setStatus(StatusPedido.PAGO);
        pedido.setDataDevolucao(LocalDate.now().plusDays(3));
        pedido.setValorTotal(new BigDecimal("30.00"));
        pedido.adicionarItem(item);

        return pedido;
    }
}
