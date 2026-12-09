package com.logolling.logolling_api.entity;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "conversaciones", uniqueConstraints = @UniqueConstraint(name = "uq_conversacion", columnNames = {
        "id_publicacion", "id_interesado" }))
public class Conversaciones {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_conversacion")
    private Long idConversacion;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_publicacion", nullable = false, foreignKey = @ForeignKey(name = "fk_conversacion_publicacion"))
    private Publicaciones publicacion;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_interesado", nullable = false, foreignKey = @ForeignKey(name = "fk_conversacion_interesado"))
    private Usuarios interesado;

    @OneToMany(mappedBy = "conversacion")
    private List<Mensajes> mensajes = new ArrayList<>();

    public Conversaciones() {
    }

    public Long getIdConversacion() {
        return idConversacion;
    }

    public Publicaciones getPublicacion() {
        return publicacion;
    }

    public void setPublicacion(Publicaciones publicacion) {
        this.publicacion = publicacion;
    }

    public Usuarios getInteresado() {
        return interesado;
    }

    public void setInteresado(Usuarios interesado) {
        this.interesado = interesado;
    }

    public List<Mensajes> getMensajes() {
        return mensajes;
    }
}
