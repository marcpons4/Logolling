package com.logolling.logolling_api.dto;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public record CrearServicioDTO(@NotNull Long idPublicacion, @NotNull Long idSolicitante,
        LocalDateTime fechaServicio) {
}
