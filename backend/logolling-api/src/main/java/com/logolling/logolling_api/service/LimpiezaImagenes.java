package com.logolling.logolling_api.service;

import com.logolling.logolling_api.repository.*;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.HashSet;

@Component
@EnableScheduling
class LimpiezaImagenes {
    private final ImagenesCatalogo catalogo;
    private final ImagenesMensajes chat;
    private final UsuariosRepository usuarios;
    private final PublicacionesRepository publicaciones;
    private final MensajesRepository mensajes;

    LimpiezaImagenes(ImagenesCatalogo catalogo, ImagenesMensajes chat, UsuariosRepository usuarios,
                     PublicacionesRepository publicaciones, MensajesRepository mensajes) {
        this.catalogo = catalogo;
        this.chat = chat;
        this.usuarios = usuarios;
        this.publicaciones = publicaciones;
        this.mensajes = mensajes;
    }

    @Scheduled(initialDelayString = "PT10M", fixedDelayString = "P1D")
    void limpiar() {
        // El margen deja fuera las subidas en curso y permite recuperar restos de un apagado.
        var limite = Instant.now().minus(1, ChronoUnit.DAYS);
        catalogo.perfiles.limpiar(new HashSet<>(usuarios.fotosGuardadas()), limite);
        catalogo.publicaciones.limpiar(new HashSet<>(publicaciones.imagenesGuardadas()), limite);
        chat.limpiar(new HashSet<>(mensajes.imagenesGuardadas()), limite);
    }
}
