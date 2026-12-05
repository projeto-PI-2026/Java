package com.nexatech.bodogami.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(code = HttpStatus.NOT_FOUND, reason = "Pedido não encontrado")
public class PedidoNaoEncontradoException extends RuntimeException {

    public PedidoNaoEncontradoException() {
    }

    public PedidoNaoEncontradoException(String message) {
        super(message);
    }
}
