package com.nexatech.bodogami.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(code = HttpStatus.NOT_FOUND, reason = "Checklist não encontrado")
public class ChecklistNaoEncontradoException extends RuntimeException {

    public ChecklistNaoEncontradoException() {
    }

    public ChecklistNaoEncontradoException(String message) {
        super(message);
    }
}
