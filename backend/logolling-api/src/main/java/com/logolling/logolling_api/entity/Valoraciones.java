package com.logolling.logolling_api.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "valoraciones")
public class Valoraciones {

    @Id
    @Column(name = "id_servicio")
    private Long idServicio;

    @MapsId
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_servicio", nullable = false, foreignKey = @ForeignKey(name = "fk_valoracion_servicio"))
    private Servicios servicio;

    @Column(name = "puntuacion", nullable = false)
    private Byte puntuacion;

    @Column(name = "comentario", length = 500)
    private String comentario;

    public Valoraciones() {
    }

    public Long getIdServicio() {
        return idServicio;
    }

    public Servicios getServicio() {
        return servicio;
    }

    public void setServicio(Servicios servicio) {
        this.servicio = servicio;
    }

    public Byte getPuntuacion() {
        return puntuacion;
    }

    public void setPuntuacion(Byte puntuacion) {
        this.puntuacion = puntuacion;
    }

    public String getComentario() {
        return comentario;
    }

    public void setComentario(String comentario) {
        this.comentario = comentario;
    }
}
