package com.nexatech.bodogami.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(code = HttpStatus.CONFLICT, reason = "Aluguel inválido")
public class AluguelInvalidoException extends RuntimeException {

    public AluguelInvalidoException() {
    }

    public AluguelInvalidoException(String message) {
        super(message);
    }
}
