package com.logolling.logolling_api.dto;

import com.logolling.logolling_api.entity.TipoServicio;

public record TipoServicioDto(Integer id, String nombre, String icono) {
    public static TipoServicioDto desde(TipoServicio tipo) {
        return new TipoServicioDto(tipo.getId(), tipo.getNombre(), tipo.getIcono());
    }
}
