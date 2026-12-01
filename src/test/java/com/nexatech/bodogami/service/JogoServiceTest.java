package com.nexatech.bodogami.service;

import com.nexatech.bodogami.entity.Exemplar;
import com.nexatech.bodogami.entity.Jogo;
import com.nexatech.bodogami.entity.TipoJogo;
import com.nexatech.bodogami.exception.ExemplarIndisponivelException;
import com.nexatech.bodogami.repository.ExemplarRepository;
import com.nexatech.bodogami.repository.GeneroRepository;
import com.nexatech.bodogami.repository.JogoRepository;
import com.nexatech.bodogami.repository.TipoJogoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class JogoServiceTest {

    @Mock
    private JogoRepository jogoRepository;

    @Mock
    private TipoJogoRepository tipoJogoRepository;

    @Mock
    private GeneroRepository generoRepository;

    @Mock
    private ExemplarRepository exemplarRepository;

    @InjectMocks
    private JogoService jogoService;

    @Test
    void atualizarMantemCamposOpcionaisQuandoNaoEnviados() {
        TipoJogo tipo = new TipoJogo();
        tipo.setId(1);

        Jogo existente = new Jogo();
        existente.setId(1);
        existente.setNome("Catan");
        existente.setDescricao("Descrição antiga");
        existente.setEditora("Editora antiga");
        existente.setImagemUrl("imagem-antiga.jpg");
        existente.setValorAluguelDiaria(10.0);
        existente.setMinJogadores(3);
        existente.setMaxJogadores(4);
        existente.setIdadeMin(10);
        existente.setTipoJogo(tipo);

        Jogo alteracao = new Jogo();
        alteracao.setNome("Catan Atualizado");
        alteracao.setValorAluguelDiaria(12.0);
        alteracao.setMinJogadores(3);
        alteracao.setMaxJogadores(4);
        alteracao.setIdadeMin(10);
        alteracao.setTipoJogo(tipo);

        when(jogoRepository.findById(1)).thenReturn(Optional.of(existente));
        when(tipoJogoRepository.findById(1)).thenReturn(Optional.of(tipo));
        when(exemplarRepository.countByJogoId(1)).thenReturn(0L);
        when(jogoRepository.save(any(Jogo.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Jogo resultado = jogoService.atualizar(1, alteracao);

        assertEquals("Catan Atualizado", resultado.getNome());
        assertEquals(12.0, resultado.getValorAluguelDiaria());
        assertEquals("Descrição antiga", resultado.getDescricao());
        assertEquals("Editora antiga", resultado.getEditora());
        assertEquals("imagem-antiga.jpg", resultado.getImagemUrl());
    }

    @Test
    void removerExemplarBloqueiaStatusIndisponivel() {
        Jogo jogo = new Jogo();
        jogo.setId(1);

        Exemplar exemplar = new Exemplar();
        exemplar.setId(10);
        exemplar.setStatus("Alugado");
        exemplar.setJogo(jogo);

        when(jogoRepository.findById(1)).thenReturn(Optional.of(jogo));
        when(exemplarRepository.findById(10)).thenReturn(Optional.of(exemplar));

        assertThrows(ExemplarIndisponivelException.class, () -> jogoService.removerExemplar(1, 10));
        verify(exemplarRepository, never()).delete(any(Exemplar.class));
    }

    @Test
    void removerExemplarPermiteStatusDisponivel() {
        Jogo jogo = new Jogo();
        jogo.setId(1);

        Exemplar exemplar = new Exemplar();
        exemplar.setId(10);
        exemplar.setStatus("Disponível");
        exemplar.setJogo(jogo);

        when(jogoRepository.findById(1)).thenReturn(Optional.of(jogo));
        when(exemplarRepository.findById(10)).thenReturn(Optional.of(exemplar));

        jogoService.removerExemplar(1, 10);

        verify(exemplarRepository).delete(exemplar);
    }

    @Test
    void adicionarExemplarUsaDadosDoRequest() {
        Jogo jogo = new Jogo();
        jogo.setId(1);

        Exemplar request = new Exemplar();
        request.setCodigoJogo("CATAN-001");
        request.setEstadoConservacao("Novo");

        when(jogoRepository.findById(1)).thenReturn(Optional.of(jogo));
        when(exemplarRepository.save(any(Exemplar.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Exemplar resultado = jogoService.adicionarExemplar(1, request);

        assertEquals("CATAN-001", resultado.getCodigoJogo());
        assertEquals("Novo", resultado.getEstadoConservacao());
        assertEquals("Disponível", resultado.getStatus());
        assertEquals(jogo, resultado.getJogo());
        verify(exemplarRepository).save(request);
    }
}
