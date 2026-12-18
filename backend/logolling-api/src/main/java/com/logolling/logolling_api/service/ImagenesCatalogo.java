package com.logolling.logolling_api.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
class ImagenesCatalogo {
    final AlmacenImagenes perfiles;
    final AlmacenImagenes publicaciones;

    ImagenesCatalogo(@Value("${logolling.imagenes.perfiles}") String perfiles,
                     @Value("${logolling.imagenes.publicaciones}") String publicaciones) {
        this.perfiles = new AlmacenImagenes(perfiles);
        this.publicaciones = new AlmacenImagenes(publicaciones);
    }
}
