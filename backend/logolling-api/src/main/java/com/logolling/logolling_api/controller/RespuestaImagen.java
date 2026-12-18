package com.logolling.logolling_api.controller;

import org.springframework.core.io.Resource;
import org.springframework.http.*;

final class RespuestaImagen {
    private RespuestaImagen() {}

    static ResponseEntity<Resource> descargar(Resource fichero) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .header("X-Content-Type-Options", "nosniff")
                .contentType(MediaTypeFactory.getMediaType(fichero).orElseThrow()).body(fichero);
    }
}
