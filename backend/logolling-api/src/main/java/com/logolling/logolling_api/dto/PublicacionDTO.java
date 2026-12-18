package com.logolling.logolling_api.dto;

import com.logolling.logolling_api.entity.Publicaciones;

import java.util.List;

public record PublicacionDTO(Long idPublicacion, Long idUsuario, List<Integer> idsTipoServicio,
        String titulo, String descripcion, String imagen, Publicaciones.Modalidad modalidad,
        String ubicacion, Publicaciones.Estado estado) {
    public Integer getIdTipoServicio() {
        return idsTipoServicio.isEmpty() ? null : idsTipoServicio.getFirst();
    }
}
