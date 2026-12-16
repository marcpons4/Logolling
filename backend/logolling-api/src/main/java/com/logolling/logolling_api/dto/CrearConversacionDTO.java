package com.logolling.logolling_api.dto;

import jakarta.validation.constraints.NotNull;

public record CrearConversacionDTO(@NotNull Long idPublicacion, @NotNull Long idInteresado) {
}
