package com.logolling.logolling_api.exception;

import org.springframework.http.HttpStatus;

public class ErrorApi extends RuntimeException {
    private final HttpStatus estado;

    public ErrorApi(HttpStatus estado, String mensaje) {
        super(mensaje);
        this.estado = estado;
    }

    public HttpStatus getEstado() {
        return estado;
    }
}
