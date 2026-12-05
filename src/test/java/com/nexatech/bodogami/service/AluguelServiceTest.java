package com.nexatech.bodogami.service;

import com.nexatech.bodogami.dto.Aluguel.InadimplenciaResponseDto;
import com.nexatech.bodogami.dto.Pedido.DevolucaoItemRequestDto;
import com.nexatech.bodogami.dto.Pedido.DevolucaoRequestDto;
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
import com.nexatech.bodogami.exception.AluguelInvalidoException;
import com.nexatech.bodogami.exception.AluguelNaoEncontradoException;
import com.nexatech.bodogami.exception.ExemplarIndisponivelException;
import com.nexatech.bodogami.repository.AluguelRepository;
import com.nexatech.bodogami.repository.ChecklistRetiradaRepository;
import com.nexatech.bodogami.repository.ClienteRepository;
import com.nexatech.bodogami.repository.DevolucaoRepository;
import com.nexatech.bodogami.repository.ExemplarRepository;
import com.nexatech.bodogami.repository.PagamentoRepository;
import com.nexatech.bodogami.repository.PedidoRepository;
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
class AluguelServiceTest {

    private static final Integer ID_PEDIDO = 1;
    private static final Integer ID_CLIENTE = 1;
    private static final Integer ID_JOGO = 10;
    private static final Integer ID_EXEMPLAR = 20;
    private static final List<String> STATUS_DISPONIVEL = List.of("Disponível");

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

    private Cliente cliente() {
        Cliente cliente = new Cliente();
        cliente.setId(ID_CLIENTE);
        cliente.setNome("Cliente");
        return cliente;
    }

    private Pedido pedidoComItem(int quantidade) {
        Jogo jogo = new Jogo();
        jogo.setId(ID_JOGO);
        jogo.setNome("Catan");

        ItemPedido item = new ItemPedido();
        item.setId(1);
        item.setJogo(jogo);
        item.setQuantidade(quantidade);

        Pedido pedido = new Pedido();
        pedido.setId(ID_PEDIDO);
        pedido.setCliente(cliente());
        pedido.setStatus(StatusPedido.PAGO);
        pedido.setDataDevolucao(LocalDate.now().plusDays(3));
        pedido.setValorTotal(new BigDecimal("30.00"));
        pedido.adicionarItem(item);

        return pedido;
    }

    private Exemplar exemplar(String status) {
        Exemplar exemplar = new Exemplar();
        exemplar.setId(ID_EXEMPLAR);
        exemplar.setStatus(status);
        exemplar.setEstadoConservacao("Novo");
        return exemplar;
    }

    private void mockarChecklistConferido(Pedido pedido) {
        ChecklistRetirada checklist = new ChecklistRetirada();
        checklist.setItemPedido(pedido.getItens().get(0));
        checklist.setConferido(true);

        Mockito.when(aluguelRepository.findByPedidoId(ID_PEDIDO)).thenReturn(Optional.empty());
        Mockito.when(checklistRepository.findByPedidoId(ID_PEDIDO)).thenReturn(List.of(checklist));
    }

    @Nested
    @DisplayName("Teste iniciar aluguel se pronto")
    class IniciarSeProntoTest {

        @Test
        @DisplayName("Deve iniciar aluguel quando checklist e pagamento estiverem concluídos")
        void deveIniciarAluguelQuandoChecklistEPagamentoConcluidos() {
            // Given
            Pedido pedido = pedidoComItem(1);
            Exemplar exemplar = exemplar("Disponível");

            mockarChecklistConferido(pedido);
            Mockito.when(pagamentoRepository.existsByPedidoIdAndStatus(ID_PEDIDO, StatusPagamento.PAGO))
                    .thenReturn(true);
            Mockito.when(exemplarRepository.findByJogoIdAndStatusIn(ID_JOGO, STATUS_DISPONIVEL))
                    .thenReturn(List.of(exemplar));
            Mockito.when(aluguelRepository.save(Mockito.any(Aluguel.class)))
                    .thenAnswer(invocacao -> invocacao.getArgument(0));

            // When
            Aluguel resultado = aluguelService.iniciarSePronto(pedido);

            // Then
            Assertions.assertEquals(StatusAluguel.ATIVO, resultado.getStatus());
            Assertions.assertEquals(pedido.getDataDevolucao(), resultado.getDataPrevista());
            Assertions.assertEquals(1, resultado.getItens().size());
            Assertions.assertEquals("Alugado", exemplar.getStatus());
            Assertions.assertEquals(StatusPedido.RETIRADO, pedido.getStatus());
            Mockito.verify(pedidoRepository).save(pedido);
        }

        @Test
        @DisplayName("Deve não iniciar aluguel quando pagamento não estiver confirmado")
        void deveNaoIniciarAluguelSemPagamento() {
            // Given
            Pedido pedido = pedidoComItem(1);
            mockarChecklistConferido(pedido);
            Mockito.when(pagamentoRepository.existsByPedidoIdAndStatus(ID_PEDIDO, StatusPagamento.PAGO))
                    .thenReturn(false);

            // When / Then
            Assertions.assertNull(aluguelService.iniciarSePronto(pedido));
            Mockito.verify(aluguelRepository, Mockito.never()).save(Mockito.any(Aluguel.class));
        }

        @Test
        @DisplayName("Deve não iniciar aluguel quando pedido estiver cancelado")
        void deveNaoIniciarAluguelQuandoPedidoCancelado() {
            // Given
            Pedido pedido = pedidoComItem(1);
            pedido.setStatus(StatusPedido.CANCELADO);
            Mockito.when(aluguelRepository.findByPedidoId(ID_PEDIDO)).thenReturn(Optional.empty());

            // When / Then
            Assertions.assertNull(aluguelService.iniciarSePronto(pedido));
            Mockito.verifyNoInteractions(checklistRepository);
        }

        @Test
        @DisplayName("Deve não iniciar aluguel quando item do checklist não estiver conferido")
        void deveNaoIniciarAluguelQuandoChecklistNaoConferido() {
            // Given
            Pedido pedido = pedidoComItem(1);
            ChecklistRetirada checklist = new ChecklistRetirada();
            checklist.setItemPedido(pedido.getItens().get(0));
            checklist.setConferido(false);

            Mockito.when(aluguelRepository.findByPedidoId(ID_PEDIDO)).thenReturn(Optional.empty());
            Mockito.when(checklistRepository.findByPedidoId(ID_PEDIDO)).thenReturn(List.of(checklist));

            // When / Then
            Assertions.assertNull(aluguelService.iniciarSePronto(pedido));
            Mockito.verify(aluguelRepository, Mockito.never()).save(Mockito.any(Aluguel.class));
        }

        @Test
        @DisplayName("Deve lançar exceção quando não houver exemplares disponíveis suficientes")
        void deveLancarExcecaoQuandoExemplaresInsuficientes() {
            // Given
            Pedido pedido = pedidoComItem(2);
            mockarChecklistConferido(pedido);
            Mockito.when(pagamentoRepository.existsByPedidoIdAndStatus(ID_PEDIDO, StatusPagamento.PAGO))
                    .thenReturn(true);
            Mockito.when(exemplarRepository.findByJogoIdAndStatusIn(ID_JOGO, STATUS_DISPONIVEL))
                    .thenReturn(List.of(exemplar("Disponível")));

            // When / Then
            Assertions.assertThrows(
                    ExemplarIndisponivelException.class,
                    () -> aluguelService.iniciarSePronto(pedido)
            );

            Mockito.verify(aluguelRepository, Mockito.never()).save(Mockito.any(Aluguel.class));
        }
    }

    @Nested
    @DisplayName("Teste listar")
    class ListarTest {

        @Test
        @DisplayName("Deve listar aluguéis filtrando por cliente e status")
        void deveListarFiltrandoPorClienteEStatus() {
            // Given
            List<Aluguel> alugueis = List.of(new Aluguel());
            Mockito.when(aluguelRepository.findByClienteIdAndStatus(ID_CLIENTE, StatusAluguel.ATRASADO))
                    .thenReturn(alugueis);

            // When
            List<Aluguel> resultado = aluguelService.listar(ID_CLIENTE, StatusAluguel.ATRASADO);

            // Then
            Assertions.assertSame(alugueis, resultado);
            Mockito.verify(aluguelRepository, Mockito.never()).findAll();
        }

        @Test
        @DisplayName("Deve listar todos os aluguéis quando nenhum filtro for informado")
        void deveListarTodosQuandoSemFiltros() {
            // Given
            List<Aluguel> alugueis = List.of(new Aluguel(), new Aluguel());
            Mockito.when(aluguelRepository.findAll()).thenReturn(alugueis);

            // When
            List<Aluguel> resultado = aluguelService.listar(null, null);

            // Then
            Assertions.assertEquals(2, resultado.size());
        }
    }

    @Nested
    @DisplayName("Teste buscar por id")
    class BuscarPorIdTest {

        @Test
        @DisplayName("Deve lançar exceção quando aluguel não for encontrado")
        void deveLancarExcecaoQuandoAluguelNaoEncontrado() {
            // Given
            Mockito.when(aluguelRepository.findById(5)).thenReturn(Optional.empty());

            // When / Then
            Assertions.assertThrows(
                    AluguelNaoEncontradoException.class,
                    () -> aluguelService.buscarPorId(5)
            );
        }
    }

    @Nested
    @DisplayName("Teste inadimplência")
    class InadimplenciaTest {

        @Test
        @DisplayName("Deve bloquear cliente com aluguel vencido e somar valor pendente")
        void deveBloquearClienteComAluguelVencido() {
            // Given
            Aluguel vencido = new Aluguel();
            vencido.setCliente(cliente());
            vencido.setStatus(StatusAluguel.ATIVO);
            vencido.setDataPrevista(LocalDate.now().minusDays(2));
            vencido.setValorTotal(new BigDecimal("40.00"));

            Mockito.when(clienteRepository.findById(ID_CLIENTE)).thenReturn(Optional.of(cliente()));
            Mockito.when(aluguelRepository.findByStatus(StatusAluguel.ATIVO)).thenReturn(List.of(vencido));
            Mockito.when(aluguelRepository.findByClienteId(ID_CLIENTE)).thenReturn(List.of(vencido));

            // When
            InadimplenciaResponseDto resultado = aluguelService.inadimplencia(ID_CLIENTE);

            // Then
            Assertions.assertTrue(resultado.getBloqueado());
            Assertions.assertEquals(1, resultado.getQuantidadeAtrasos());
            Assertions.assertEquals(0, new BigDecimal("40.00").compareTo(resultado.getValorPendente()));
            Assertions.assertEquals(StatusAluguel.ATRASADO, vencido.getStatus());
        }
    }

    @Nested
    @DisplayName("Teste registrar devolução")
    class RegistrarDevolucaoTest {

        private Pedido pedido;
        private Exemplar exemplar;
        private Aluguel aluguel;

        private void prepararAluguelAtivo() {
            pedido = pedidoComItem(1);
            pedido.setStatus(StatusPedido.RETIRADO);
            exemplar = exemplar("Alugado");

            ItemAluguel itemAluguel = new ItemAluguel();
            itemAluguel.setExemplar(exemplar);
            itemAluguel.setEstadoSaida("Novo");

            aluguel = new Aluguel();
            aluguel.setPedido(pedido);
            aluguel.setStatus(StatusAluguel.ATIVO);
            aluguel.setDataPrevista(LocalDate.now().plusDays(3));
            aluguel.adicionarItem(itemAluguel);

            Mockito.when(pedidoRepository.findById(ID_PEDIDO)).thenReturn(Optional.of(pedido));
            Mockito.when(aluguelRepository.findByPedidoId(ID_PEDIDO)).thenReturn(Optional.of(aluguel));
            Mockito.when(devolucaoRepository.save(Mockito.any(Devolucao.class)))
                    .thenAnswer(invocacao -> invocacao.getArgument(0));
        }

        @Test
        @DisplayName("Deve registrar devolução sem avaria e liberar exemplar")
        void deveRegistrarDevolucaoSemAvaria() {
            // Given
            prepararAluguelAtivo();

            // When
            Devolucao resultado = aluguelService.registrarDevolucao(ID_PEDIDO, new DevolucaoRequestDto());

            // Then
            Assertions.assertSame(aluguel, resultado.getAluguel());
            Assertions.assertEquals(StatusAluguel.DEVOLVIDO, aluguel.getStatus());
            Assertions.assertEquals(StatusPedido.DEVOLVIDO, pedido.getStatus());
            Assertions.assertEquals("Disponível", exemplar.getStatus());
        }

        @Test
        @DisplayName("Deve enviar exemplar para manutenção quando item possuir avaria")
        void deveEnviarExemplarParaManutencaoQuandoItemComAvaria() {
            // Given
            prepararAluguelAtivo();
            DevolucaoItemRequestDto item = new DevolucaoItemRequestDto();
            item.setExemplarId(ID_EXEMPLAR);
            item.setEstadoRetorno("Danificado");
            item.setAvaria(true);

            DevolucaoRequestDto request = new DevolucaoRequestDto();
            request.setItens(List.of(item));

            // When
            aluguelService.registrarDevolucao(ID_PEDIDO, request);

            // Then
            Assertions.assertEquals("Manutenção", exemplar.getStatus());
            Assertions.assertEquals("Danificado", aluguel.getItens().get(0).getEstadoRetorno());
        }

        @Test
        @DisplayName("Deve lançar exceção quando aluguel já tiver sido devolvido")
        void deveLancarExcecaoQuandoAluguelJaDevolvido() {
            // Given
            Aluguel devolvido = new Aluguel();
            devolvido.setStatus(StatusAluguel.DEVOLVIDO);

            Mockito.when(pedidoRepository.findById(ID_PEDIDO)).thenReturn(Optional.of(pedidoComItem(1)));
            Mockito.when(aluguelRepository.findByPedidoId(ID_PEDIDO)).thenReturn(Optional.of(devolvido));

            // When / Then
            Assertions.assertThrows(
                    AluguelInvalidoException.class,
                    () -> aluguelService.registrarDevolucao(ID_PEDIDO, new DevolucaoRequestDto())
            );

            Mockito.verifyNoInteractions(devolucaoRepository);
        }
    }
}
