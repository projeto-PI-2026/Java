package com.nexatech.bodogami.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(code = HttpStatus.BAD_REQUEST, reason = "Pedido inválido")
public class PedidoInvalidoException extends RuntimeException {

    public PedidoInvalidoException() {
    }

    public PedidoInvalidoException(String message) {
        super(message);
    }
}
