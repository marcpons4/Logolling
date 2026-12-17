package com.logolling.logolling_api.dto;

import com.logolling.logolling_api.entity.Publicaciones;

/** Incluye la categoría de la tarjeta y conserva los identificadores del detalle de main. */
public record FichaCatalogo(Long id, Long idUsuario, TipoServicioDTO tipoServicio,
                            String titulo, String descripcion, String imagen, Publicaciones.Modalidad modalidad,
                            String ubicacion, Publicaciones.Estado estado, String nombreAutor, String fotoAutor) {
    public Long getIdPublicacion() { return id; }
    public Integer getIdTipoServicio() { return tipoServicio.idTipoServicio(); }

    public static FichaCatalogo desde(Publicaciones p) {
        return new FichaCatalogo(p.getIdPublicacion(), p.getUsuario().getIdUsuario(),
                TipoServicioDTO.desde(p.getTipoServicio()), p.getTitulo(), p.getDescripcion(),
                p.getImagen(), p.getModalidad(), p.getUbicacion(), p.getEstado(),
                p.getUsuario().getNombre() + " " + p.getUsuario().getApellidos(), p.getUsuario().getFotoPerfil());
    }
}
