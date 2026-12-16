package com.logolling.logolling_api.dto;

import jakarta.validation.constraints.*;

public record CrearUsuarioDTO(
        @NotBlank @Size(max = 50) String nombre,
        @NotBlank @Size(max = 100) String apellidos,
        @NotBlank @Email @Size(max = 254) String email,
        @NotBlank @Size(min = 8, max = 100) String contrasena,
        @Size(max = 500) String fotoPerfil,
        @Size(max = 1000) String descripcion,
        @Size(max = 20) String telefono) {
}
