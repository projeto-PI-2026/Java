package com.nexatech.bodogami.service;

import com.nexatech.bodogami.dto.Jogo.DisponibilidadeResponseDto;
import com.nexatech.bodogami.dto.Pedido.ChecklistItemRequestDto;
import com.nexatech.bodogami.dto.Pedido.ChecklistRequestDto;
import com.nexatech.bodogami.dto.Pedido.ItemPedidoRequestDto;
import com.nexatech.bodogami.dto.Pedido.PagamentoRequestDto;
import com.nexatech.bodogami.dto.Pedido.PedidoRequestDto;
import com.nexatech.bodogami.entity.Aluguel;
import com.nexatech.bodogami.entity.Cliente;
import com.nexatech.bodogami.entity.ItemPedido;
import com.nexatech.bodogami.entity.Jogo;
import com.nexatech.bodogami.entity.Pagamento;
import com.nexatech.bodogami.entity.Pedido;
import com.nexatech.bodogami.entity.enums.FormaPagamento;
import com.nexatech.bodogami.entity.enums.ModalidadeAluguel;
import com.nexatech.bodogami.entity.enums.ModalidadePedido;
import com.nexatech.bodogami.entity.enums.StatusAluguel;
import com.nexatech.bodogami.entity.enums.StatusPagamento;
import com.nexatech.bodogami.entity.enums.StatusPedido;
import com.nexatech.bodogami.exception.ClienteNaoEncontradoException;
import com.nexatech.bodogami.exception.PagamentoInvalidoException;
import com.nexatech.bodogami.exception.PedidoInvalidoException;
import com.nexatech.bodogami.repository.AluguelRepository;
import com.nexatech.bodogami.repository.ChecklistRetiradaRepository;
import com.nexatech.bodogami.repository.ClienteRepository;
import com.nexatech.bodogami.repository.PagamentoRepository;
import com.nexatech.bodogami.repository.PedidoRepository;
import com.nexatech.bodogami.service.strategy.JogoServiceStrategy;
import com.nexatech.bodogami.service.strategy.aluguel.ContextoCalculoAluguel;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
class PedidoServiceTest {

    private static final Integer ID_CLIENTE = 1;
    private static final Integer ID_PEDIDO = 7;
    private static final Integer ID_JOGO = 10;

    @Mock
    private PedidoRepository pedidoRepository;

    @Mock
    private ClienteRepository clienteRepository;

    @Mock
    private AluguelRepository aluguelRepository;

    @Mock
    private ChecklistRetiradaRepository checklistRepository;

    @Mock
    private PagamentoRepository pagamentoRepository;

    @Mock
    private JogoServiceStrategy jogoService;

    @Mock
    private ContextoCalculoAluguel contextoCalculoAluguel;

    @Mock
    private AluguelService aluguelService;

    @InjectMocks
    private PedidoService pedidoService;

    private Cliente cliente() {
        Cliente cliente = new Cliente();
        cliente.setId(ID_CLIENTE);
        return cliente;
    }

    private Jogo jogo() {
        Jogo jogo = new Jogo();
        jogo.setId(ID_JOGO);
        jogo.setNome("Catan");
        jogo.setValorAluguelDiaria(10.0);
        return jogo;
    }

    private PedidoRequestDto pedidoRequest() {
        ItemPedidoRequestDto item = new ItemPedidoRequestDto();
        item.setJogoId(ID_JOGO);
        item.setQuantidade(1);

        PedidoRequestDto dto = new PedidoRequestDto();
        dto.setClienteId(ID_CLIENTE);
        dto.setItens(List.of(item));
        dto.setModalidade(ModalidadePedido.PRESENCIAL);
        dto.setDataRetirada(LocalDate.now().plusDays(1));
        dto.setDataDevolucao(LocalDate.now().plusDays(4));
        dto.setModalidadeAluguel(ModalidadeAluguel.PADRAO);
        return dto;
    }

    private void mockarJogoDisponivel(Jogo jogo, long quantidadeDisponivel) {
        Mockito.when(jogoService.buscarPorId(ID_JOGO)).thenReturn(jogo);
        Mockito.when(jogoService.calcularDisponibilidade(Mockito.eq(ID_JOGO), Mockito.any(), Mockito.any()))
                .thenReturn(new DisponibilidadeResponseDto(
                        ID_JOGO,
                        "Catan",
                        LocalDate.now().plusDays(1),
                        LocalDate.now().plusDays(4),
                        quantidadeDisponivel,
                        0L,
                        quantidadeDisponivel,
                        quantidadeDisponivel > 0
                ));
    }

    private Pedido pedidoComItem(StatusPedido status) {
        ItemPedido item = new ItemPedido();
        item.setId(1);

        Pedido pedido = new Pedido();
        pedido.setId(ID_PEDIDO);
        pedido.setStatus(status);
        pedido.setValorTotal(new BigDecimal("30.00"));
        pedido.adicionarItem(item);
        return pedido;
    }

    private void assertPedidoInvalidoSemSalvar(PedidoRequestDto dto) {
        Assertions.assertThrows(
                PedidoInvalidoException.class,
                () -> pedidoService.criar(dto, ID_CLIENTE)
        );

        Mockito.verify(pedidoRepository, Mockito.never()).save(Mockito.any(Pedido.class));
    }

    @Nested
    @DisplayName("Teste criar")
    class CriarTest {

        @Test
        @DisplayName("Deve criar pedido com sucesso")
        void deveCriarPedidoComSucesso() {
            // Given
            Jogo jogo = jogo();

            Mockito.when(clienteRepository.findById(ID_CLIENTE)).thenReturn(Optional.of(cliente()));
            Mockito.when(aluguelRepository.findByClienteId(ID_CLIENTE)).thenReturn(List.of());
            mockarJogoDisponivel(jogo, 2L);
            Mockito.when(contextoCalculoAluguel.calcular(jogo, 3, ModalidadeAluguel.PADRAO))
                    .thenReturn(new BigDecimal("30.00"));
            Mockito.when(pedidoRepository.existsByCodigo(Mockito.anyString())).thenReturn(false);
            Mockito.when(pedidoRepository.save(Mockito.any(Pedido.class))).thenAnswer(invocacao -> {
                Pedido pedido = invocacao.getArgument(0);
                pedido.setId(ID_PEDIDO);
                return pedido;
            });

            // When
            Pedido resultado = pedidoService.criar(pedidoRequest(), ID_CLIENTE);

            // Then
            Assertions.assertEquals(ID_PEDIDO, resultado.getId());
            Assertions.assertEquals(StatusPedido.AGUARDANDO_PAGAMENTO, resultado.getStatus());
            Assertions.assertEquals(3, resultado.getDias());
            Assertions.assertEquals(new BigDecimal("30.00"), resultado.getValorTotal());
            Assertions.assertEquals(1, resultado.getItens().size());
            Assertions.assertTrue(resultado.getCodigo().startsWith("PED-"));
        }

        @Test
        @DisplayName("Deve lançar exceção quando cliente não for encontrado")
        void deveLancarExcecaoQuandoClienteNaoEncontrado() {
            // Given
            Mockito.when(clienteRepository.findById(ID_CLIENTE)).thenReturn(Optional.empty());

            // When / Then
            Assertions.assertThrows(
                    ClienteNaoEncontradoException.class,
                    () -> pedidoService.criar(pedidoRequest(), ID_CLIENTE)
            );

            Mockito.verify(pedidoRepository, Mockito.never()).save(Mockito.any(Pedido.class));
        }

        @Test
        @DisplayName("Deve lançar exceção quando data de retirada for nula")
        void deveLancarExcecaoQuandoDataRetiradaNula() {
            Mockito.when(clienteRepository.findById(ID_CLIENTE)).thenReturn(Optional.of(cliente()));
            PedidoRequestDto dto = pedidoRequest();
            dto.setDataRetirada(null);

            assertPedidoInvalidoSemSalvar(dto);
        }

        @Test
        @DisplayName("Deve lançar exceção quando data de retirada estiver no passado")
        void deveLancarExcecaoQuandoDataRetiradaNoPassado() {
            Mockito.when(clienteRepository.findById(ID_CLIENTE)).thenReturn(Optional.of(cliente()));
            PedidoRequestDto dto = pedidoRequest();
            dto.setDataRetirada(LocalDate.now().minusDays(1));

            assertPedidoInvalidoSemSalvar(dto);
        }

        @Test
        @DisplayName("Deve lançar exceção quando pedido de motoboy não possuir endereço")
        void deveLancarExcecaoQuandoMotoboySemEndereco() {
            Mockito.when(clienteRepository.findById(ID_CLIENTE)).thenReturn(Optional.of(cliente()));
            PedidoRequestDto dto = pedidoRequest();
            dto.setModalidade(ModalidadePedido.MOTOBOY);
            dto.setEndereco(null);

            assertPedidoInvalidoSemSalvar(dto);
        }

        @Test
        @DisplayName("Deve lançar exceção quando cliente possuir aluguel em atraso")
        void deveLancarExcecaoQuandoClienteInadimplente() {
            // Given
            Aluguel atrasado = new Aluguel();
            atrasado.setStatus(StatusAluguel.ATIVO);
            atrasado.setDataPrevista(LocalDate.now().minusDays(1));

            Mockito.when(clienteRepository.findById(ID_CLIENTE)).thenReturn(Optional.of(cliente()));
            Mockito.when(aluguelRepository.findByClienteId(ID_CLIENTE)).thenReturn(List.of(atrasado));

            // When / Then
            assertPedidoInvalidoSemSalvar(pedidoRequest());
        }

        @Test
        @DisplayName("Deve lançar exceção quando lista de itens estiver vazia")
        void deveLancarExcecaoQuandoItensVazios() {
            Mockito.when(clienteRepository.findById(ID_CLIENTE)).thenReturn(Optional.of(cliente()));
            Mockito.when(aluguelRepository.findByClienteId(ID_CLIENTE)).thenReturn(List.of());
            PedidoRequestDto dto = pedidoRequest();
            dto.setItens(List.of());

            assertPedidoInvalidoSemSalvar(dto);
        }

        @Test
        @DisplayName("Deve lançar exceção quando jogo não possuir disponibilidade suficiente")
        void deveLancarExcecaoQuandoJogoSemDisponibilidade() {
            // Given
            Mockito.when(clienteRepository.findById(ID_CLIENTE)).thenReturn(Optional.of(cliente()));
            Mockito.when(aluguelRepository.findByClienteId(ID_CLIENTE)).thenReturn(List.of());
            mockarJogoDisponivel(jogo(), 0L);

            // When / Then
            assertPedidoInvalidoSemSalvar(pedidoRequest());
        }
    }

    @Nested
    @DisplayName("Teste salvar checklist")
    class SalvarChecklistTest {

        private ChecklistRequestDto checklistRequest(Integer itemPedidoId) {
            ChecklistItemRequestDto item = new ChecklistItemRequestDto();
            item.setItemPedidoId(itemPedidoId);
            item.setConferido(true);

            ChecklistRequestDto dto = new ChecklistRequestDto();
            dto.setItens(List.of(item));
            return dto;
        }

        @Test
        @DisplayName("Deve salvar checklist e tentar iniciar o aluguel")
        void deveSalvarChecklistEIniciarAluguel() {
            // Given
            Pedido pedido = pedidoComItem(StatusPedido.PAGO);
            Mockito.when(pedidoRepository.findById(ID_PEDIDO)).thenReturn(Optional.of(pedido));
            Mockito.when(checklistRepository.findByPedidoId(ID_PEDIDO)).thenReturn(List.of());

            // When
            pedidoService.salvarChecklist(ID_PEDIDO, checklistRequest(1));

            // Then
            Mockito.verify(checklistRepository).saveAll(Mockito.anyList());
            Mockito.verify(aluguelService).iniciarSePronto(pedido);
        }

        @Test
        @DisplayName("Deve lançar exceção quando item do checklist não pertencer ao pedido")
        void deveLancarExcecaoQuandoItemNaoPertenceAoPedido() {
            // Given
            Pedido pedido = pedidoComItem(StatusPedido.PAGO);
            Mockito.when(pedidoRepository.findById(ID_PEDIDO)).thenReturn(Optional.of(pedido));
            Mockito.when(checklistRepository.findByPedidoId(ID_PEDIDO)).thenReturn(List.of());

            // When / Then
            Assertions.assertThrows(
                    PedidoInvalidoException.class,
                    () -> pedidoService.salvarChecklist(ID_PEDIDO, checklistRequest(99))
            );

            Mockito.verify(checklistRepository, Mockito.never()).saveAll(Mockito.anyList());
        }
    }

    @Nested
    @DisplayName("Teste registrar pagamento")
    class RegistrarPagamentoTest {

        private PagamentoRequestDto pagamentoRequest(BigDecimal valor) {
            PagamentoRequestDto dto = new PagamentoRequestDto();
            dto.setForma(FormaPagamento.PIX);
            dto.setValor(valor);
            return dto;
        }

        @Test
        @DisplayName("Deve registrar pagamento integral e marcar pedido como pago")
        void deveRegistrarPagamentoEMarcarPedidoComoPago() {
            // Given
            Pedido pedido = pedidoComItem(StatusPedido.AGUARDANDO_PAGAMENTO);
            Mockito.when(pedidoRepository.findById(ID_PEDIDO)).thenReturn(Optional.of(pedido));
            Mockito.when(pagamentoRepository.existsByPedidoIdAndStatus(ID_PEDIDO, StatusPagamento.PAGO))
                    .thenReturn(false);
            Mockito.when(pagamentoRepository.save(Mockito.any(Pagamento.class)))
                    .thenAnswer(invocacao -> invocacao.getArgument(0));

            // When
            Pagamento resultado = pedidoService.registrarPagamento(ID_PEDIDO, pagamentoRequest(null));

            // Then
            Assertions.assertEquals(StatusPagamento.PAGO, resultado.getStatus());
            Assertions.assertEquals(new BigDecimal("30.00"), resultado.getValor());
            Assertions.assertEquals(StatusPedido.PAGO, pedido.getStatus());
            Mockito.verify(pedidoRepository).save(pedido);
        }

        @Test
        @DisplayName("Deve lançar exceção quando pedido já possuir pagamento confirmado")
        void deveLancarExcecaoQuandoPedidoJaPago() {
            // Given
            Mockito.when(pedidoRepository.findById(ID_PEDIDO))
                    .thenReturn(Optional.of(pedidoComItem(StatusPedido.PAGO)));
            Mockito.when(pagamentoRepository.existsByPedidoIdAndStatus(ID_PEDIDO, StatusPagamento.PAGO))
                    .thenReturn(true);

            // When / Then
            Assertions.assertThrows(
                    PagamentoInvalidoException.class,
                    () -> pedidoService.registrarPagamento(ID_PEDIDO, pagamentoRequest(null))
            );

            Mockito.verify(pagamentoRepository, Mockito.never()).save(Mockito.any(Pagamento.class));
        }

        @Test
        @DisplayName("Deve lançar exceção quando valor do pagamento não for integral")
        void deveLancarExcecaoQuandoPagamentoNaoIntegral() {
            // Given
            Mockito.when(pedidoRepository.findById(ID_PEDIDO))
                    .thenReturn(Optional.of(pedidoComItem(StatusPedido.AGUARDANDO_PAGAMENTO)));
            Mockito.when(pagamentoRepository.existsByPedidoIdAndStatus(ID_PEDIDO, StatusPagamento.PAGO))
                    .thenReturn(false);

            // When / Then
            Assertions.assertThrows(
                    PedidoInvalidoException.class,
                    () -> pedidoService.registrarPagamento(ID_PEDIDO, pagamentoRequest(new BigDecimal("10.00")))
            );

            Mockito.verify(pagamentoRepository, Mockito.never()).save(Mockito.any(Pagamento.class));
        }
    
        @Test
        @DisplayName("Deve lançar exceção quando forma de pagamento for nula")
        void deveLancarExcecaoQuandoFormaPagamentoNula() {
            // Given
            Mockito.when(pedidoRepository.findById(ID_PEDIDO))
                    .thenReturn(Optional.of(pedidoComItem(StatusPedido.AGUARDANDO_PAGAMENTO)));
            PagamentoRequestDto dto = pagamentoRequest(null);
            dto.setForma(null);

            // When / Then
            Assertions.assertThrows(
                    PedidoInvalidoException.class,
                    () -> pedidoService.registrarPagamento(ID_PEDIDO, dto)
            );

            Mockito.verifyNoInteractions(pagamentoRepository);
        }

        @Test
        @DisplayName("Deve lançar exceção quando pedido estiver cancelado")
        void deveLancarExcecaoQuandoPedidoCancelado() {
            // Given
            Mockito.when(pedidoRepository.findById(ID_PEDIDO))
                    .thenReturn(Optional.of(pedidoComItem(StatusPedido.CANCELADO)));

            // When / Then
            Assertions.assertThrows(
                    PedidoInvalidoException.class,
                    () -> pedidoService.registrarPagamento(ID_PEDIDO, pagamentoRequest(null))
            );

            Mockito.verifyNoInteractions(pagamentoRepository);
        }
    }
}
