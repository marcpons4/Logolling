package com.logolling.logolling_api.dto;

import jakarta.validation.constraints.*;

public record EditarPerfilDTO(@NotBlank @Size(max=50) String nombre, @NotBlank @Size(max=100) String apellidos,
        @Size(max=1000) String descripcion, @Size(max=20) String telefono) {}
