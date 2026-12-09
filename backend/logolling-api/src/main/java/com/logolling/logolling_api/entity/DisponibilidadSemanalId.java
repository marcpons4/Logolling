package com.logolling.logolling_api.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serializable;
import java.time.LocalTime;
import java.util.Objects;

@Embeddable
public class DisponibilidadSemanalId implements Serializable {

    @Column(name = "id_usuario")
    private Long idUsuario;

    @Column(name = "dia_semana")
    private Byte diaSemana;

    @Column(name = "hora")
    private LocalTime hora;

    public DisponibilidadSemanalId() {
    }

    public DisponibilidadSemanalId(Long idUsuario, Byte diaSemana, LocalTime hora) {
        this.idUsuario = idUsuario;
        this.diaSemana = diaSemana;
        this.hora = hora;
    }

    public Long getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(Long idUsuario) {
        this.idUsuario = idUsuario;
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

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof DisponibilidadSemanalId))
            return false;
        DisponibilidadSemanalId that = (DisponibilidadSemanalId) o;
        return Objects.equals(idUsuario, that.idUsuario)
                && Objects.equals(diaSemana, that.diaSemana)
                && Objects.equals(hora, that.hora);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idUsuario, diaSemana, hora);
    }
}
