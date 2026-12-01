package com.nexatech.bodogami.service;

import com.nexatech.bodogami.entity.Aluguel;
import com.nexatech.bodogami.entity.ChecklistRetirada;
import com.nexatech.bodogami.entity.Cliente;
import com.nexatech.bodogami.entity.Devolucao;
import com.nexatech.bodogami.entity.Exemplar;
import com.nexatech.bodogami.entity.ItemAluguel;
import com.nexatech.bodogami.entity.ItemPedido;
import com.nexatech.bodogami.entity.Jogo;
import com.nexatech.bodogami.entity.Pedido;
import com.nexatech.bodogami.entity.enums.StatusAluguel;
import com.nexatech.bodogami.entity.enums.StatusPagamento;
import com.nexatech.bodogami.entity.enums.StatusPedido;
import com.nexatech.bodogami.dto.Aluguel.InadimplenciaResponseDto;
import com.nexatech.bodogami.dto.Pedido.DevolucaoItemRequestDto;
import com.nexatech.bodogami.dto.Pedido.DevolucaoRequestDto;
import com.nexatech.bodogami.repository.AluguelRepository;
import com.nexatech.bodogami.repository.ChecklistRetiradaRepository;
import com.nexatech.bodogami.repository.ClienteRepository;
import com.nexatech.bodogami.repository.DevolucaoRepository;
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
import static org.junit.jupiter.api.Assertions.assertTrue;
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

    @Mock
    private ClienteRepository clienteRepository;

    @Mock
    private DevolucaoRepository devolucaoRepository;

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

    @Test
    void registraDevolucaoComAvariaEMarcaExemplarParaManutencao() {
        Pedido pedido = pedidoComItem();
        Exemplar exemplar = new Exemplar();
        exemplar.setId(20);
        exemplar.setStatus("Alugado");
        exemplar.setEstadoConservacao("Novo");

        ItemAluguel itemAluguel = new ItemAluguel();
        itemAluguel.setExemplar(exemplar);
        itemAluguel.setEstadoSaida("Novo");

        Aluguel aluguel = new Aluguel();
        aluguel.setId(5);
        aluguel.setPedido(pedido);
        aluguel.setCliente(pedido.getCliente());
        aluguel.setStatus(StatusAluguel.ATIVO);
        aluguel.setDataPrevista(LocalDate.now().plusDays(3));
        aluguel.setValorTotal(new BigDecimal("30.00"));
        aluguel.adicionarItem(itemAluguel);

        DevolucaoItemRequestDto itemRequest = new DevolucaoItemRequestDto();
        itemRequest.setExemplarId(20);
        itemRequest.setEstadoRetorno("BOM");
        itemRequest.setAvaria(true);

        DevolucaoRequestDto request = new DevolucaoRequestDto();
        request.setAvaria("Caixa danificada");
        request.setItens(List.of(itemRequest));

        when(pedidoRepository.findById(1)).thenReturn(Optional.of(pedido));
        when(aluguelRepository.findByPedidoId(1)).thenReturn(Optional.of(aluguel));
        when(aluguelRepository.findByStatus(StatusAluguel.ATIVO)).thenReturn(List.of(aluguel));
        when(aluguelRepository.save(any(Aluguel.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(devolucaoRepository.save(any(Devolucao.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Devolucao devolucao = aluguelService.registrarDevolucao(1, request);

        assertEquals(StatusAluguel.DEVOLVIDO, aluguel.getStatus());
        assertEquals(StatusPedido.DEVOLVIDO, pedido.getStatus());
        assertEquals("Manutenção", exemplar.getStatus());
        assertEquals("BOM", itemAluguel.getEstadoRetorno());
        assertEquals("Caixa danificada", devolucao.getAvaria());
    }

    @Test
    void inadimplenciaBloqueiaClienteComAluguelVencido() {
        Cliente cliente = new Cliente();
        cliente.setId(1);
        cliente.setNome("Cliente");

        Aluguel aluguel = new Aluguel();
        aluguel.setId(5);
        aluguel.setCliente(cliente);
        aluguel.setStatus(StatusAluguel.ATIVO);
        aluguel.setDataPrevista(LocalDate.now().minusDays(2));
        aluguel.setValorTotal(new BigDecimal("40.00"));

        when(clienteRepository.findById(1)).thenReturn(Optional.of(cliente));
        when(aluguelRepository.findByStatus(StatusAluguel.ATIVO)).thenReturn(List.of(aluguel));
        when(aluguelRepository.findByClienteId(1)).thenReturn(List.of(aluguel));

        InadimplenciaResponseDto inadimplencia = aluguelService.inadimplencia(1);

        assertTrue(inadimplencia.getBloqueado());
        assertEquals(1, inadimplencia.getQuantidadeAtrasos());
        assertEquals(0, new BigDecimal("40.00").compareTo(inadimplencia.getValorPendente()));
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
