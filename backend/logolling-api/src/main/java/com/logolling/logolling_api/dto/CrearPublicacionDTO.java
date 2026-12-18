package com.logolling.logolling_api.dto;

import com.logolling.logolling_api.entity.Publicaciones;
import jakarta.validation.constraints.*;

import java.util.List;

public record CrearPublicacionDTO(
        @Positive Integer idTipoServicio,
        List<@NotNull @Positive Integer> idsTipoServicio,
        @NotBlank @Size(max = 100) String titulo,
        @NotBlank String descripcion,
        @Size(max = 500) String imagen,
        @NotNull Publicaciones.Modalidad modalidad,
        @Size(max = 150) String ubicacion
) {
    @AssertTrue(message = "Selecciona al menos una categoría")
    public boolean isCategoriasValidas() {
        return idsTipoServicio == null ? idTipoServicio != null : !idsTipoServicio.isEmpty();
    }

    public List<Integer> categorias() {
        return idsTipoServicio == null ? List.of(idTipoServicio) : idsTipoServicio;
    }
}