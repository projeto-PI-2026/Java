package com.nexatech.bodogami.service.strategy.aluguel;

import com.nexatech.bodogami.entity.Jogo;
import com.nexatech.bodogami.exception.JogoInvalidoException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CalculoAluguelStrategyTest {

    private Jogo jogoComDiaria(double valor) {
        Jogo jogo = new Jogo();
        jogo.setValorAluguelDiaria(valor);
        return jogo;
    }

    @Test
    void calculaPadraoPelaDiaria() {
        CalculoAluguelDiariaStrategy estrategia = new CalculoAluguelDiariaStrategy();

        BigDecimal resultado = estrategia.calcular(jogoComDiaria(10.0), 3);

        assertEquals(new BigDecimal("30.00"), resultado);
    }

    @Test
    void aplicaDescontoProgressivoDeTresDias() {
        CalculoAluguelProgressivoStrategy estrategia = new CalculoAluguelProgressivoStrategy();

        BigDecimal resultado = estrategia.calcular(jogoComDiaria(10.0), 3);

        assertEquals(new BigDecimal("27.00"), resultado);
    }

    @Test
    void aplicaDescontoProgressivoDeSeteDias() {
        CalculoAluguelProgressivoStrategy estrategia = new CalculoAluguelProgressivoStrategy();

        BigDecimal resultado = estrategia.calcular(jogoComDiaria(10.0), 7);

        assertEquals(new BigDecimal("56.00"), resultado);
    }

    @Test
    void rejeitaDiasInvalidos() {
        CalculoAluguelDiariaStrategy estrategia = new CalculoAluguelDiariaStrategy();

        assertThrows(JogoInvalidoException.class, () -> estrategia.calcular(jogoComDiaria(10.0), 0));
    }
}
