package com.nexatech.bodogami.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(code = HttpStatus.CONFLICT, reason = "Exemplar indisponível para remoção")
public class ExemplarIndisponivelException extends RuntimeException {

    public ExemplarIndisponivelException() {
    }

    public ExemplarIndisponivelException(String message) {
        super(message);
    }
}
