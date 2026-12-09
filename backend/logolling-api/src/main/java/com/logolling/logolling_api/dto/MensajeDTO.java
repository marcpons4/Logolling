package com.logolling.logolling_api.dto;

import java.time.LocalDateTime;

public record MensajeDTO(Long idMensaje, Long idConversacion, Long idEmisor,
        String contenido, LocalDateTime fechaEnvio, boolean leido) {
}
