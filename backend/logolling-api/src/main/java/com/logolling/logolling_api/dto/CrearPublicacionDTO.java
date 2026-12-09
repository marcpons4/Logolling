package com.logolling.logolling_api.dto;

import com.logolling.logolling_api.entity.Publicaciones;
import jakarta.validation.constraints.*;

public record CrearPublicacionDTO(@NotNull Long idUsuario, @NotNull Integer idTipoServicio,
        @NotBlank @Size(max = 100) String titulo, @NotBlank String descripcion,
        @Size(max = 500) String imagen, @NotNull Publicaciones.Modalidad modalidad,
        @Size(max = 150) String ubicacion) {
}
