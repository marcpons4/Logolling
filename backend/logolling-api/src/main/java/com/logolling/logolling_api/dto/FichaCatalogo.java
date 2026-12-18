package com.logolling.logolling_api.dto;

import com.logolling.logolling_api.entity.Publicaciones;

import java.util.Comparator;
import java.util.List;
public record FichaCatalogo(Long id, Long idUsuario, List<TipoServicioDTO> tiposServicio,
                            String titulo, String descripcion, String imagen, Publicaciones.Modalidad modalidad,
                            String ubicacion, Publicaciones.Estado estado, String nombreAutor, String fotoAutor) {
    public Long getIdPublicacion() { return id; }
    // Los clientes anteriores pueden seguir leyendo la primera categoría.
    public TipoServicioDTO getTipoServicio() { return tiposServicio.isEmpty() ? null : tiposServicio.getFirst(); }
    public Integer getIdTipoServicio() { return tiposServicio.isEmpty() ? null : tiposServicio.getFirst().idTipoServicio(); }

    public static FichaCatalogo desde(Publicaciones p) {
        return new FichaCatalogo(p.getIdPublicacion(), p.getUsuario().getIdUsuario(),
                p.getTiposServicio().stream().map(TipoServicioDTO::desde)
                        .sorted(Comparator.comparing(TipoServicioDTO::idTipoServicio)).toList(),
                p.getTitulo(), p.getDescripcion(),
                ReferenciaImagen.publicacion(p.getIdPublicacion(), p.getImagen()), p.getModalidad(), p.getUbicacion(), p.getEstado(),
                p.getUsuario().getNombre() + " " + p.getUsuario().getApellidos(), ReferenciaImagen.perfil(p.getUsuario().getIdUsuario(), p.getUsuario().getFotoPerfil()));
    }
}
