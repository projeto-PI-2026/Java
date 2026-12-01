package com.nexatech.bodogami.service.strategy.aluguel;

import com.nexatech.bodogami.entity.Jogo;
import com.nexatech.bodogami.entity.enums.ModalidadeAluguel;
import com.nexatech.bodogami.exception.JogoInvalidoException;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
public class CalculoAluguelProgressivoStrategy implements CalculoAluguelStrategy {

    private static final BigDecimal DESCONTO_TRES_DIAS = new BigDecimal("0.10");
    private static final BigDecimal DESCONTO_SETE_DIAS = new BigDecimal("0.20");
    private static final BigDecimal UM = BigDecimal.ONE;

    @Override
    public ModalidadeAluguel modalidade() {
        return ModalidadeAluguel.PROGRESSIVO;
    }

    @Override
    public BigDecimal calcular(Jogo jogo, int dias) {
        if (dias <= 0) {
            throw new JogoInvalidoException("A quantidade de dias deve ser maior que zero");
        }
        if (jogo == null || jogo.getValorAluguelDiaria() == null) {
            throw new JogoInvalidoException("O jogo não possui valor de diária");
        }

        BigDecimal desconto = BigDecimal.ZERO;
        if (dias >= 7) {
            desconto = DESCONTO_SETE_DIAS;
        } else if (dias >= 3) {
            desconto = DESCONTO_TRES_DIAS;
        }

        BigDecimal fator = UM.subtract(desconto);

        return BigDecimal.valueOf(jogo.getValorAluguelDiaria())
                .multiply(BigDecimal.valueOf(dias))
                .multiply(fator)
                .setScale(2, RoundingMode.HALF_UP);
    }
}
