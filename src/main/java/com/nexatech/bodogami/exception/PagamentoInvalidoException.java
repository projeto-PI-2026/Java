package com.nexatech.bodogami.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(code = HttpStatus.CONFLICT, reason = "Pagamento inválido")
public class PagamentoInvalidoException extends RuntimeException {

    public PagamentoInvalidoException() {
    }

    public PagamentoInvalidoException(String message) {
        super(message);
    }
}
