package com.logolling.logolling_api.dto;

import com.logolling.logolling_api.entity.DisponibilidadSemanal;

public record FranjaActual(int diaSemana, String hora, String zonaHoraria, DisponibilidadSemanal.Estado estado) {}
