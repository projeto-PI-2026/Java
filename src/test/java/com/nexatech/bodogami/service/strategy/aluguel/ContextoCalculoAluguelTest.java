package com.nexatech.bodogami.service.strategy.aluguel;

import com.nexatech.bodogami.entity.Jogo;
import com.nexatech.bodogami.entity.enums.ModalidadeAluguel;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

class ContextoCalculoAluguelTest {

    private final ContextoCalculoAluguel contexto = new ContextoCalculoAluguel(List.of(
            new CalculoAluguelDiariaStrategy(),
            new CalculoAluguelProgressivoStrategy()
    ));

    private Jogo jogoComDiaria(Double valor) {
        Jogo jogo = new Jogo();
        jogo.setValorAluguelDiaria(valor);
        return jogo;
    }

    @Nested
    @DisplayName("Teste calcular")
    class CalcularTest {

        @Test
        @DisplayName("Deve utilizar a estratégia da modalidade informada")
        void deveUtilizarEstrategiaDaModalidadeInformada() {
            BigDecimal resultado = contexto.calcular(jogoComDiaria(10.0), 7, ModalidadeAluguel.PROGRESSIVO);

            Assertions.assertEquals(new BigDecimal("56.00"), resultado);
        }

        @Test
        @DisplayName("Deve utilizar a estratégia padrão quando modalidade for nula")
        void deveUtilizarEstrategiaPadraoQuandoModalidadeNula() {
            BigDecimal resultado = contexto.calcular(jogoComDiaria(10.0), 7, null);

            Assertions.assertEquals(new BigDecimal("70.00"), resultado);
        }
    }
}
