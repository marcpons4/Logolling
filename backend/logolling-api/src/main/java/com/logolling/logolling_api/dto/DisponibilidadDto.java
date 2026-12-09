package com.logolling.logolling_api.dto;

import com.logolling.logolling_api.entity.EstadoDisponibilidad;

public record DisponibilidadDto(int diaSemana, String hora, String zonaHoraria, EstadoDisponibilidad estado) {}
