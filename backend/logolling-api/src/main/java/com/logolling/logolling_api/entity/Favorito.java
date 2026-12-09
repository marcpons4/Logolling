package com.logolling.logolling_api.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "favoritos")
public class Favorito {
    @EmbeddedId
    private FavoritoId id;

    @MapsId("idPublicacion")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_publicacion", nullable = false)
    private Publicacion publicacion;

    protected Favorito() {}
}
