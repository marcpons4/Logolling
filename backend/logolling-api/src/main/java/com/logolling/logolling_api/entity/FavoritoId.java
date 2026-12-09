package com.logolling.logolling_api.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serializable;

@Embeddable
public record FavoritoId(
        @Column(name = "id_usuario") Long idUsuario,
        @Column(name = "id_publicacion") Long idPublicacion
) implements Serializable {}
