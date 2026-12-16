package com.logolling.logolling_api.dto;

import com.logolling.logolling_api.entity.TiposServicio;

public record TipoServicioDTO(Integer idTipoServicio, String nombre, String icono) {
    // Conservamos el campo corto que ya consume el catálogo de Android.
    public Integer getId() { return idTipoServicio; }

    public static TipoServicioDTO desde(TiposServicio tipo) {
        return new TipoServicioDTO(tipo.getIdTipoServicio(), tipo.getNombre(), tipo.getIcono());
    }
}
