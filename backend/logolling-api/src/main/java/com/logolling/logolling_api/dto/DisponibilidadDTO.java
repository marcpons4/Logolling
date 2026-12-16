package com.logolling.logolling_api.dto;

import com.logolling.logolling_api.entity.DisponibilidadSemanal;
import java.time.LocalTime;

public record DisponibilidadDTO(Long idUsuario, Byte diaSemana, LocalTime hora,
        DisponibilidadSemanal.Estado estado) {
}
