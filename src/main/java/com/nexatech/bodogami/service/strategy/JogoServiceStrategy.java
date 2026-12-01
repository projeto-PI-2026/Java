package com.nexatech.bodogami.service.strategy;

import com.nexatech.bodogami.entity.Exemplar;
import com.nexatech.bodogami.entity.Genero;
import com.nexatech.bodogami.entity.Jogo;
import com.nexatech.bodogami.entity.TipoJogo;

import java.util.List;

/**
 * Contrato das operações de acervo de jogos.
 */
public interface JogoServiceStrategy {

    List<Jogo> listar();

    List<Jogo> buscarPorNome(String nome);

    Jogo buscarPorId(Integer id);

    List<TipoJogo> listarTipos();

    List<Genero> listarGeneros();

    Jogo criar(Jogo jogo);

    Jogo atualizar(Integer id, Jogo jogo);

    void deletar(Integer id);

    List<Exemplar> listarExemplares(Integer idJogo);

    Exemplar adicionarExemplar(Integer idJogo, Exemplar exemplar);

    void removerExemplar(Integer idJogo, Integer idExemplar);
}
