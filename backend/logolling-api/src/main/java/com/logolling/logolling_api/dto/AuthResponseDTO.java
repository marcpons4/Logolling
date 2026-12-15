package com.logolling.logolling_api.dto;

public record AuthResponseDTO(
    String token,
    String tipo,
    Long idUsuario,
    String nombre,
    String email,
    boolean esAdmin
) {}
