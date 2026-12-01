package com.nexatech.bodogami.service.strategy.aluguel;

import com.nexatech.bodogami.entity.Jogo;
import com.nexatech.bodogami.entity.enums.ModalidadeAluguel;
import com.nexatech.bodogami.exception.JogoInvalidoException;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
public class CalculoAluguelDiariaStrategy implements CalculoAluguelStrategy {

    @Override
    public ModalidadeAluguel modalidade() {
        return ModalidadeAluguel.PADRAO;
    }

    @Override
    public BigDecimal calcular(Jogo jogo, int dias) {
        if (dias <= 0) {
            throw new JogoInvalidoException("A quantidade de dias deve ser maior que zero");
        }
        if (jogo == null || jogo.getValorAluguelDiaria() == null) {
            throw new JogoInvalidoException("O jogo não possui valor de diária");
        }

        return BigDecimal.valueOf(jogo.getValorAluguelDiaria())
                .multiply(BigDecimal.valueOf(dias))
                .setScale(2, RoundingMode.HALF_UP);
    }
}
