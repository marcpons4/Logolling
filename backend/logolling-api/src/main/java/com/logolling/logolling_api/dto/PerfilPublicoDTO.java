package com.logolling.logolling_api.dto;

import java.util.List;

public record PerfilPublicoDTO(Long idUsuario, String nombre, String apellidos, String descripcion,
        String fotoPerfil, Double media, long valoraciones, List<DisponibilidadDTO> calendario,
        List<FichaCatalogo> publicaciones, FranjaActual disponibilidadActual) {}
