package com.logolling.logolling_api.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "favoritos")
public class Favoritos {

    @EmbeddedId
    private FavoritoId id;

    @MapsId("idUsuario")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_usuario", nullable = false, foreignKey = @ForeignKey(name = "fk_favorito_usuario"))
    private Usuarios usuario;

    @MapsId("idPublicacion")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_publicacion", nullable = false, foreignKey = @ForeignKey(name = "fk_favorito_publicacion"))
    private Publicaciones publicacion;

    public Favoritos() {
    }

    public Favoritos(Usuarios usuario, Publicaciones publicacion) {
        this.usuario = usuario;
        this.publicacion = publicacion;
        this.id = new FavoritoId(usuario.getIdUsuario(), publicacion.getIdPublicacion());
    }

    public FavoritoId getId() {
        return id;
    }

    public void setId(FavoritoId id) {
        this.id = id;
    }

    public Usuarios getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuarios usuario) {
        this.usuario = usuario;
    }

    public Publicaciones getPublicacion() {
        return publicacion;
    }

    public void setPublicacion(Publicaciones publicacion) {
        this.publicacion = publicacion;
    }
}
