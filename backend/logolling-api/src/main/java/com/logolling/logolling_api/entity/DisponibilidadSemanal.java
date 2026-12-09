package com.logolling.logolling_api.entity;

import jakarta.persistence.*;
import java.time.LocalTime;

@Entity
@Table(name = "disponibilidad_semanal")
public class DisponibilidadSemanal {

    public enum Estado {
        DISPONIBLE, PREGUNTAR, NO_DISPONIBLE
    }

    @EmbeddedId
    private DisponibilidadSemanalId id;

    @MapsId("idUsuario")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_usuario", nullable = false, foreignKey = @ForeignKey(name = "fk_disponibilidad_usuario"))
    private Usuarios usuario;

    @Column(name = "dia_semana", insertable = false, updatable = false, nullable = false)
    private Byte diaSemana;

    @Column(name = "hora", insertable = false, updatable = false, nullable = false)
    private LocalTime hora;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false, columnDefinition = "ENUM('DISPONIBLE','PREGUNTAR','NO_DISPONIBLE')")
    private Estado estado = Estado.NO_DISPONIBLE;

    public DisponibilidadSemanal() {
    }

    public DisponibilidadSemanal(Usuarios usuario, Byte diaSemana, LocalTime hora, Estado estado) {
        this.usuario = usuario;
        this.diaSemana = diaSemana;
        this.hora = hora;
        this.estado = estado;
        this.id = new DisponibilidadSemanalId(
                usuario != null ? usuario.getIdUsuario() : null, diaSemana, hora);
    }

    public DisponibilidadSemanalId getId() {
        return id;
    }

    public void setId(DisponibilidadSemanalId id) {
        this.id = id;
    }

    public Usuarios getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuarios usuario) {
        this.usuario = usuario;
    }

    public Byte getDiaSemana() {
        return diaSemana;
    }

    public void setDiaSemana(Byte diaSemana) {
        this.diaSemana = diaSemana;
    }

    public LocalTime getHora() {
        return hora;
    }

    public void setHora(LocalTime hora) {
        this.hora = hora;
    }

    public Estado getEstado() {
        return estado;
    }

    public void setEstado(Estado estado) {
        this.estado = estado;
    }
}
