package com.logolling.logolling_api.dto;

import com.logolling.logolling_api.entity.Servicios;
import java.time.LocalDateTime;

public record ServicioDTO(Long idServicio, Long idPublicacion, Long idSolicitante,
        Servicios.Estado estado, LocalDateTime fechaServicio, boolean finSolicitante, boolean finPrestador,
        LocalDateTime fechaSolicitud, LocalDateTime fechaInicio) {
}
