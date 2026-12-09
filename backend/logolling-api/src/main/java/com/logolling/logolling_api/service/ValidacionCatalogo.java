package com.logolling.logolling_api.service;

import com.logolling.logolling_api.exception.ErrorApi;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;

final class ValidacionCatalogo {
    private ValidacionCatalogo() {}

    static void id(long valor, String nombre) {
        if (valor <= 0) {
            throw new ErrorApi(HttpStatus.BAD_REQUEST, nombre + " debe ser positivo");
        }
    }

    static PageRequest pagina(int pagina, int limite) {
        if (pagina < 0 || limite < 1 || limite > 100 || (long) pagina * limite > Integer.MAX_VALUE) {
            throw new ErrorApi(HttpStatus.BAD_REQUEST, "Página o límite incorrectos (límite entre 1 y 100)");
        }
        return PageRequest.of(pagina, limite);
    }
}
