package com.logolling.logolling_api.dto;

import jakarta.validation.constraints.*;

public record CrearMensajeDTO(@NotNull Long idConversacion, @NotNull Long idEmisor,
        @NotBlank @Size(max = 4000) String contenido) {
}
