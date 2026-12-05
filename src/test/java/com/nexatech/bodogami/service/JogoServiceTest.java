package com.nexatech.bodogami.service;

import com.nexatech.bodogami.dto.Jogo.DisponibilidadeResponseDto;
import com.nexatech.bodogami.dto.Jogo.OrcamentoResponseDto;
import com.nexatech.bodogami.entity.Exemplar;
import com.nexatech.bodogami.entity.Genero;
import com.nexatech.bodogami.entity.Jogo;
import com.nexatech.bodogami.entity.TipoJogo;
import com.nexatech.bodogami.entity.enums.ModalidadeAluguel;
import com.nexatech.bodogami.exception.ExemplarIndisponivelException;
import com.nexatech.bodogami.exception.ExemplarNaoEncontradoException;
import com.nexatech.bodogami.exception.JogoInvalidoException;
import com.nexatech.bodogami.exception.JogoNaoEncontradoException;
import com.nexatech.bodogami.repository.ExemplarRepository;
import com.nexatech.bodogami.repository.GeneroRepository;
import com.nexatech.bodogami.repository.ItemPedidoRepository;
import com.nexatech.bodogami.repository.JogoRepository;
import com.nexatech.bodogami.repository.TipoJogoRepository;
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
class JogoServiceTest {

    private static final Integer ID_JOGO = 1;

    @Mock
    private JogoRepository jogoRepository;

    @Mock
    private TipoJogoRepository tipoJogoRepository;

    @Mock
    private GeneroRepository generoRepository;

    @Mock
    private ExemplarRepository exemplarRepository;

    @Mock
    private ItemPedidoRepository itemPedidoRepository;

    @Mock
    private ContextoCalculoAluguel contextoCalculoAluguel;

    @InjectMocks
    private JogoService jogoService;

    private TipoJogo tipoJogo(Integer id) {
        TipoJogo tipo = new TipoJogo();
        tipo.setId(id);
        return tipo;
    }

    private Jogo jogoParaSalvar() {
        Jogo jogo = new Jogo();
        jogo.setNome("Catan");
        jogo.setValorAluguelDiaria(10.0);
        jogo.setMinJogadores(3);
        jogo.setMaxJogadores(4);
        jogo.setIdadeMin(10);
        jogo.setTipoJogo(tipoJogo(1));
        return jogo;
    }

    private Jogo mockarJogoExistente() {
        Jogo jogo = new Jogo();
        jogo.setId(ID_JOGO);
        jogo.setNome("Catan");
        jogo.setValorAluguelDiaria(10.0);

        Mockito.when(jogoRepository.findById(ID_JOGO)).thenReturn(Optional.of(jogo));
        Mockito.when(exemplarRepository.countByJogoId(ID_JOGO)).thenReturn(2L);
        return jogo;
    }

    private Exemplar exemplar(String status, Jogo jogo) {
        Exemplar exemplar = new Exemplar();
        exemplar.setId(10);
        exemplar.setStatus(status);
        exemplar.setJogo(jogo);
        return exemplar;
    }

    @Nested
    @DisplayName("Teste buscar")
    class BuscarTest {

        @Test
        @DisplayName("Deve retornar jogo com a quantidade de exemplares")
        void deveRetornarJogoComQuantidade() {
            // Given
            mockarJogoExistente();

            // When
            Jogo resultado = jogoService.buscarPorId(ID_JOGO);

            // Then
            Assertions.assertEquals(ID_JOGO, resultado.getId());
            Assertions.assertEquals(2, resultado.getQuantidade());
        }

        @Test
        @DisplayName("Deve lançar exceção quando jogo não for encontrado")
        void deveLancarExcecaoQuandoJogoNaoEncontrado() {
            // Given
            Mockito.when(jogoRepository.findById(ID_JOGO)).thenReturn(Optional.empty());

            // When / Then
            Assertions.assertThrows(
                    JogoNaoEncontradoException.class,
                    () -> jogoService.buscarPorId(ID_JOGO)
            );
        }

        @Test
        @DisplayName("Deve lançar exceção quando nome da busca estiver em branco")
        void deveLancarExcecaoQuandoNomeEmBranco() {
            Assertions.assertThrows(
                    JogoInvalidoException.class,
                    () -> jogoService.buscarPorNome("   ")
            );

            Mockito.verifyNoInteractions(jogoRepository);
        }
    }

    @Nested
    @DisplayName("Teste calcular disponibilidade")
    class CalcularDisponibilidadeTest {

        private final LocalDate inicio = LocalDate.of(2026, 12, 1);
        private final LocalDate fim = LocalDate.of(2026, 12, 8);

        @Test
        @DisplayName("Deve calcular disponibilidade descontando as reservas")
        void deveCalcularDisponibilidadeDescontandoReservas() {
            // Given
            mockarJogoExistente();
            Mockito.when(exemplarRepository.countByJogoIdAndStatusIn(Mockito.eq(ID_JOGO), Mockito.anyList()))
                    .thenReturn(3L);
            Mockito.when(itemPedidoRepository.somarQuantidadeReservada(
                            Mockito.eq(ID_JOGO), Mockito.anyList(), Mockito.eq(inicio), Mockito.eq(fim)))
                    .thenReturn(1L);

            // When
            DisponibilidadeResponseDto resultado = jogoService.calcularDisponibilidade(ID_JOGO, inicio, fim);

            // Then
            Assertions.assertEquals(3L, resultado.getQuantidadeTotal());
            Assertions.assertEquals(1L, resultado.getQuantidadeReservada());
            Assertions.assertEquals(2L, resultado.getQuantidadeDisponivel());
            Assertions.assertTrue(resultado.getDisponivel());
        }

        @Test
        @DisplayName("Deve lançar exceção quando data de fim for anterior ao início")
        void deveLancarExcecaoQuandoPeriodoInvalido() {
            Assertions.assertThrows(
                    JogoInvalidoException.class,
                    () -> jogoService.calcularDisponibilidade(ID_JOGO, fim, inicio)
            );

            Mockito.verifyNoInteractions(jogoRepository, itemPedidoRepository);
        }
    }

    @Nested
    @DisplayName("Teste calcular orçamento")
    class CalcularOrcamentoTest {

        @Test
        @DisplayName("Deve calcular orçamento com modalidade padrão quando modalidade for nula")
        void deveCalcularOrcamentoComModalidadePadrao() {
            // Given
            Jogo jogo = mockarJogoExistente();
            Mockito.when(contextoCalculoAluguel.calcular(jogo, 3, ModalidadeAluguel.PADRAO))
                    .thenReturn(new BigDecimal("30.00"));

            // When
            OrcamentoResponseDto resultado = jogoService.calcularOrcamento(ID_JOGO, 3, null);

            // Then
            Assertions.assertEquals(ModalidadeAluguel.PADRAO, resultado.getModalidade());
            Assertions.assertEquals(new BigDecimal("30.00"), resultado.getValorTotal());
            Assertions.assertEquals(3, resultado.getDias());
        }

        @Test
        @DisplayName("Deve lançar exceção quando quantidade de dias for zero")
        void deveLancarExcecaoQuandoDiasForZero() {
            Assertions.assertThrows(
                    JogoInvalidoException.class,
                    () -> jogoService.calcularOrcamento(ID_JOGO, 0, ModalidadeAluguel.PADRAO)
            );

            Mockito.verifyNoInteractions(jogoRepository, contextoCalculoAluguel);
        }
    }

    @Nested
    @DisplayName("Teste criar")
    class CriarTest {

        @Test
        @DisplayName("Deve criar jogo com quantidade de exemplares zerada")
        void deveCriarJogoComSucesso() {
            // Given
            Jogo jogo = jogoParaSalvar();

            Mockito.when(tipoJogoRepository.findById(1)).thenReturn(Optional.of(tipoJogo(1)));
            Mockito.when(jogoRepository.save(jogo)).thenAnswer(invocacao -> {
                Jogo salvo = invocacao.getArgument(0);
                salvo.setId(10);
                return salvo;
            });

            // When
            Jogo resultado = jogoService.criar(jogo);

            // Then
            Assertions.assertEquals(10, resultado.getId());
            Assertions.assertEquals(0, resultado.getQuantidade());
        }

        @Test
        @DisplayName("Deve lançar exceção quando mínimo de jogadores for maior que o máximo")
        void deveLancarExcecaoQuandoMinJogadoresMaiorQueMax() {
            // Given
            Jogo jogo = jogoParaSalvar();
            jogo.setMinJogadores(5);
            jogo.setMaxJogadores(2);

            // When / Then
            Assertions.assertThrows(JogoInvalidoException.class, () -> jogoService.criar(jogo));
            Mockito.verify(jogoRepository, Mockito.never()).save(Mockito.any(Jogo.class));
        }

        @Test
        @DisplayName("Deve lançar exceção quando tipo de jogo for nulo")
        void deveLancarExcecaoQuandoTipoJogoNulo() {
            // Given
            Jogo jogo = jogoParaSalvar();
            jogo.setTipoJogo(null);

            // When / Then
            Assertions.assertThrows(JogoInvalidoException.class, () -> jogoService.criar(jogo));
            Mockito.verify(jogoRepository, Mockito.never()).save(Mockito.any(Jogo.class));
        }

        @Test
        @DisplayName("Deve lançar exceção quando gênero informado não for encontrado")
        void deveLancarExcecaoQuandoGeneroNaoEncontrado() {
            // Given
            Genero genero = new Genero();
            genero.setId(99);

            Jogo jogo = jogoParaSalvar();
            jogo.setGeneros(List.of(genero));

            Mockito.when(tipoJogoRepository.findById(1)).thenReturn(Optional.of(tipoJogo(1)));
            Mockito.when(generoRepository.findById(99)).thenReturn(Optional.empty());

            // When / Then
            Assertions.assertThrows(JogoInvalidoException.class, () -> jogoService.criar(jogo));
            Mockito.verify(jogoRepository, Mockito.never()).save(Mockito.any(Jogo.class));
        }
    }

    @Nested
    @DisplayName("Teste atualizar")
    class AtualizarTest {

        @Test
        @DisplayName("Deve manter campos opcionais quando não forem enviados")
        void deveManterCamposOpcionaisQuandoNaoEnviados() {
            // Given
            Jogo existente = jogoParaSalvar();
            existente.setId(ID_JOGO);
            existente.setDescricao("Descrição antiga");
            existente.setEditora("Editora antiga");

            Jogo alteracao = jogoParaSalvar();
            alteracao.setNome("Catan Atualizado");
            alteracao.setValorAluguelDiaria(12.0);

            Mockito.when(jogoRepository.findById(ID_JOGO)).thenReturn(Optional.of(existente));
            Mockito.when(exemplarRepository.countByJogoId(ID_JOGO)).thenReturn(0L);
            Mockito.when(tipoJogoRepository.findById(1)).thenReturn(Optional.of(tipoJogo(1)));
            Mockito.when(jogoRepository.save(existente)).thenReturn(existente);

            // When
            Jogo resultado = jogoService.atualizar(ID_JOGO, alteracao);

            // Then
            Assertions.assertEquals("Catan Atualizado", resultado.getNome());
            Assertions.assertEquals(12.0, resultado.getValorAluguelDiaria());
            Assertions.assertEquals("Descrição antiga", resultado.getDescricao());
            Assertions.assertEquals("Editora antiga", resultado.getEditora());
        }
    }

    @Nested
    @DisplayName("Teste exemplares")
    class ExemplaresTest {

        @Test
        @DisplayName("Deve adicionar exemplar com status disponível por padrão")
        void deveAdicionarExemplarComStatusDisponivel() {
            // Given
            Jogo jogo = mockarJogoExistente();
            Exemplar request = new Exemplar();
            request.setCodigoJogo("CATAN-001");
            request.setEstadoConservacao("Novo");

            Mockito.when(exemplarRepository.save(request)).thenReturn(request);

            // When
            Exemplar resultado = jogoService.adicionarExemplar(ID_JOGO, request);

            // Then
            Assertions.assertEquals("CATAN-001", resultado.getCodigoJogo());
            Assertions.assertEquals("Disponível", resultado.getStatus());
            Assertions.assertSame(jogo, resultado.getJogo());
        }

        @Test
        @DisplayName("Deve lançar exceção quando código do exemplar estiver vazio")
        void deveLancarExcecaoQuandoCodigoVazio() {
            // Given
            mockarJogoExistente();
            Exemplar request = new Exemplar();
            request.setCodigoJogo("");
            request.setEstadoConservacao("Novo");

            // When / Then
            Assertions.assertThrows(
                    JogoInvalidoException.class,
                    () -> jogoService.adicionarExemplar(ID_JOGO, request)
            );

            Mockito.verify(exemplarRepository, Mockito.never()).save(Mockito.any(Exemplar.class));
        }

        @Test
        @DisplayName("Deve lançar exceção quando estado de conservação do exemplar for nulo")
        void deveLancarExcecaoQuandoEstadoConservacaoNulo() {
            // Given
            mockarJogoExistente();
            Exemplar request = new Exemplar();
            request.setCodigoJogo("CATAN-001");

            // When / Then
            Assertions.assertThrows(
                    JogoInvalidoException.class,
                    () -> jogoService.adicionarExemplar(ID_JOGO, request)
            );

            Mockito.verify(exemplarRepository, Mockito.never()).save(Mockito.any(Exemplar.class));
        }

        @Test
        @DisplayName("Deve remover exemplar disponível")
        void deveRemoverExemplarDisponivel() {
            // Given
            Jogo jogo = mockarJogoExistente();
            Exemplar exemplar = exemplar("Disponível", jogo);
            Mockito.when(exemplarRepository.findById(10)).thenReturn(Optional.of(exemplar));

            // When
            jogoService.removerExemplar(ID_JOGO, 10);

            // Then
            Mockito.verify(exemplarRepository, Mockito.times(1)).delete(exemplar);
        }

        @Test
        @DisplayName("Deve lançar exceção ao remover exemplar alugado")
        void deveLancarExcecaoAoRemoverExemplarAlugado() {
            // Given
            Jogo jogo = mockarJogoExistente();
            Exemplar exemplar = exemplar("Alugado", jogo);
            Mockito.when(exemplarRepository.findById(10)).thenReturn(Optional.of(exemplar));

            // When / Then
            Assertions.assertThrows(
                    ExemplarIndisponivelException.class,
                    () -> jogoService.removerExemplar(ID_JOGO, 10)
            );

            Mockito.verify(exemplarRepository, Mockito.never()).delete(Mockito.any(Exemplar.class));
        }
    
        @Test
        @DisplayName("Deve lançar exceção ao remover exemplar de outro jogo")
        void deveLancarExcecaoAoRemoverExemplarDeOutroJogo() {
            // Given
            mockarJogoExistente();
            Jogo outroJogo = new Jogo();
            outroJogo.setId(2);
            Exemplar exemplar = exemplar("Disponível", outroJogo);
            Mockito.when(exemplarRepository.findById(10)).thenReturn(Optional.of(exemplar));

            // When / Then
            Assertions.assertThrows(
                    ExemplarNaoEncontradoException.class,
                    () -> jogoService.removerExemplar(ID_JOGO, 10)
            );

            Mockito.verify(exemplarRepository, Mockito.never()).delete(Mockito.any(Exemplar.class));
        }
    }
}
