package com.nexatech.bodogami.service.strategy.aluguel;

import com.nexatech.bodogami.entity.Jogo;
import com.nexatech.bodogami.entity.enums.ModalidadeAluguel;

import java.math.BigDecimal;

public interface CalculoAluguelStrategy {

    ModalidadeAluguel modalidade();

    BigDecimal calcular(Jogo jogo, int dias);
}
