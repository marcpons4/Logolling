package com.logolling.logolling_api.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serializable;
import java.time.LocalTime;

@Embeddable
public record DisponibilidadSemanalId(
        @Column(name = "id_usuario") Long idUsuario,
        @Column(name = "dia_semana") Byte diaSemana,
        @Column(name = "hora") LocalTime hora
) implements Serializable {}
