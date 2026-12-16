package com.logolling.logolling_api.dto;

import com.logolling.logolling_api.entity.DisponibilidadSemanal;
import jakarta.validation.constraints.*;
import java.time.LocalTime;

public record CrearDisponibilidadDTO(@NotNull Long idUsuario, @NotNull @Min(1) @Max(7) Byte diaSemana,
        @NotNull LocalTime hora, @NotNull DisponibilidadSemanal.Estado estado) {
}
