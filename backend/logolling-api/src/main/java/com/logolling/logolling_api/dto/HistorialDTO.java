package com.logolling.logolling_api.dto;

import java.time.LocalDateTime;

/** Datos para la tarjeta y su detalle. El nombre y la foto siempre son de la otra persona. */
public record HistorialDTO(Long idServicio, Long idPublicacion, Long idSolicitante, Long idPropietario,
        boolean prestado, String titulo, String descripcion, String categoria, LocalDateTime fechaServicio,
        String nombre, String apellidos, String fotoPerfil, Byte puntuacion) {
}
