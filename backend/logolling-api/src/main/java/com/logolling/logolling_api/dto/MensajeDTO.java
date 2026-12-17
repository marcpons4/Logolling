package com.logolling.logolling_api.dto;

import java.time.LocalDateTime;

/** La imagen apunta a la ruta privada de la API. El nombre del fichero se queda en el servidor. */
public record MensajeDTO(Long idMensaje, Long idConversacion, Long idEmisor,
        String contenido, LocalDateTime fechaEnvio, boolean leido, String imagen) {
}
