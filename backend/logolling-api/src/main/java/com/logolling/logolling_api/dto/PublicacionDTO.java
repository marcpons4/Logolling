package com.logolling.logolling_api.dto;

import com.logolling.logolling_api.entity.Publicaciones;

public record PublicacionDTO(Long idPublicacion, Long idUsuario, Integer idTipoServicio,
        String titulo, String descripcion, String imagen, Publicaciones.Modalidad modalidad,
        String ubicacion, Publicaciones.Estado estado) {
}
