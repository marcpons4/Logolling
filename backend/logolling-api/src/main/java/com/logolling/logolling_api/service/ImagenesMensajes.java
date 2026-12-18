package com.logolling.logolling_api.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/** Los nombres y el volumen de los adjuntos existentes se conservan. */
@Component
public class ImagenesMensajes extends AlmacenImagenes {
    public ImagenesMensajes(@Value("${logolling.imagenes.directorio}") String directorio) {
        super(directorio);
    }
}
