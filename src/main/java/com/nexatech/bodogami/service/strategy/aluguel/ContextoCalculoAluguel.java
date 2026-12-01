package com.nexatech.bodogami.service.strategy.aluguel;

import com.nexatech.bodogami.entity.Jogo;
import com.nexatech.bodogami.entity.enums.ModalidadeAluguel;
import com.nexatech.bodogami.exception.EstrategiaNaoEncontradaException;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class ContextoCalculoAluguel {

    private final Map<ModalidadeAluguel, CalculoAluguelStrategy> estrategias;

    public ContextoCalculoAluguel(List<CalculoAluguelStrategy> estrategias) {
        this.estrategias = estrategias.stream().collect(Collectors.toUnmodifiableMap(
                CalculoAluguelStrategy::modalidade,
                Function.identity()
        ));
    }

    public BigDecimal calcular(Jogo jogo, int dias, ModalidadeAluguel modalidade) {
        ModalidadeAluguel modalidadeEfetiva = modalidade == null
                ? ModalidadeAluguel.PADRAO
                : modalidade;

        CalculoAluguelStrategy estrategia = estrategias.get(modalidadeEfetiva);
        if (estrategia == null) {
            throw new EstrategiaNaoEncontradaException(
                    "Nenhuma estratégia de cálculo cadastrada para " + modalidadeEfetiva
            );
        }

        return estrategia.calcular(jogo, dias);
    }
}
