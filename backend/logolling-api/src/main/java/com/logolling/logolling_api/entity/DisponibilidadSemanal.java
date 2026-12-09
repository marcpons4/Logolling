package com.logolling.logolling_api.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "disponibilidad_semanal")
public class DisponibilidadSemanal {
    @EmbeddedId
    private DisponibilidadSemanalId id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoDisponibilidad estado = EstadoDisponibilidad.NO_DISPONIBLE;

    protected DisponibilidadSemanal() {}

    public EstadoDisponibilidad getEstado() { return estado; }
}
