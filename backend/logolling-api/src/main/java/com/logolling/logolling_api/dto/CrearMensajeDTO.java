package com.logolling.logolling_api.dto;

import jakarta.validation.constraints.*;

public record CrearMensajeDTO(@NotNull Long idConversacion, @NotNull Long idEmisor,
        @NotBlank String contenido) {
}
