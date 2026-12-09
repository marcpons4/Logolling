package com.logolling.logolling_api.dto;

import com.logolling.logolling_api.entity.EstadoPublicacion;
import com.logolling.logolling_api.entity.Modalidad;
import com.logolling.logolling_api.entity.Publicacion;

public record PublicacionDto(Long id, Long idUsuario, TipoServicioDto tipoServicio,
                             String titulo, String descripcion, String imagen, Modalidad modalidad,
                             String ubicacion, EstadoPublicacion estado) {
    public static PublicacionDto desde(Publicacion p) {
        return new PublicacionDto(p.getId(), p.getIdUsuario(), TipoServicioDto.desde(p.getTipoServicio()),
                p.getTitulo(), p.getDescripcion(), p.getImagen(), p.getModalidad(), p.getUbicacion(), p.getEstado());
    }
}
