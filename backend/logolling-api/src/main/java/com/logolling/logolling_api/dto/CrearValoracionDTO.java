package com.logolling.logolling_api.dto;

import jakarta.validation.constraints.*;

public record CrearValoracionDTO(@NotNull Long idServicio, @NotNull @Min(1) @Max(5) Byte puntuacion,
        @Size(max = 500) String comentario) {
}
