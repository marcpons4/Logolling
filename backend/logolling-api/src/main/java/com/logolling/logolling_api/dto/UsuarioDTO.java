package com.logolling.logolling_api.dto;

public record UsuarioDTO(Long idUsuario, String nombre, String apellidos, String email,
        String fotoPerfil, String descripcion, String telefono,
        boolean esAdmin, boolean activo) {
}
