package com.nexatech.bodogami.service.strategy.aluguel;

import com.nexatech.bodogami.entity.Jogo;
import com.nexatech.bodogami.exception.JogoInvalidoException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

class CalculoAluguelStrategyTest {

    private Jogo jogoComDiaria(Double valor) {
        Jogo jogo = new Jogo();
        jogo.setValorAluguelDiaria(valor);
        return jogo;
    }

    @Nested
    @DisplayName("Teste cálculo por diária")
    class CalculoDiariaTest {

        private final CalculoAluguelDiariaStrategy estrategia = new CalculoAluguelDiariaStrategy();

        @Test
        @DisplayName("Deve multiplicar o valor da diária pela quantidade de dias")
        void deveMultiplicarDiariaPelosDias() {
            BigDecimal resultado = estrategia.calcular(jogoComDiaria(10.0), 3);

            Assertions.assertEquals(new BigDecimal("30.00"), resultado);
        }

        @Test
        @DisplayName("Deve lançar exceção quando quantidade de dias for zero")
        void deveLancarExcecaoQuandoDiasForZero() {
            Assertions.assertThrows(
                    JogoInvalidoException.class,
                    () -> estrategia.calcular(jogoComDiaria(10.0), 0)
            );
        }

        @Test
        @DisplayName("Deve lançar exceção quando jogo não possuir valor de diária")
        void deveLancarExcecaoQuandoDiariaNula() {
            Assertions.assertThrows(
                    JogoInvalidoException.class,
                    () -> estrategia.calcular(jogoComDiaria(null), 3)
            );
        }
    }

    @Nested
    @DisplayName("Teste cálculo progressivo")
    class CalculoProgressivoTest {

        private final CalculoAluguelProgressivoStrategy estrategia = new CalculoAluguelProgressivoStrategy();

        @Test
        @DisplayName("Deve aplicar 10% de desconto a partir de 3 dias")
        void deveAplicarDezPorCentoAPartirDeTresDias() {
            BigDecimal resultado = estrategia.calcular(jogoComDiaria(10.0), 3);

            Assertions.assertEquals(new BigDecimal("27.00"), resultado);
        }

        @Test
        @DisplayName("Deve aplicar 20% de desconto a partir de 7 dias")
        void deveAplicarVintePorCentoAPartirDeSeteDias() {
            BigDecimal resultado = estrategia.calcular(jogoComDiaria(10.0), 7);

            Assertions.assertEquals(new BigDecimal("56.00"), resultado);
        }
    }
}
