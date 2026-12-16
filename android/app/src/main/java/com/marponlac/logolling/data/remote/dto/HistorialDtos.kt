package com.marponlac.logolling.data.remote.dto

import com.marponlac.logolling.data.model.ServicioCompletado

/** El historial ya incluye la puntuación guardada, sin hacer una llamada extra por tarjeta. */
data class HistorialDto(
    val idServicio: Long?,
    val prestado: Boolean?,
    val titulo: String?,
    val descripcion: String?,
    val categoria: String?,
    val fechaServicio: String?,
    val nombre: String?,
    val apellidos: String?,
    val fotoPerfil: String?,
    val puntuacion: Int?
) {
    fun aModelo(): ServicioCompletado {
        require(puntuacion == null || puntuacion in 1..5)
        return ServicioCompletado(
            requerido(idServicio), requerido(prestado), requerido(titulo), requerido(descripcion),
            requerido(categoria), fechaServicio, "${requerido(nombre).trim()} ${requerido(apellidos).trim()}",
            fotoPerfil, puntuacion
        )
    }
}

data class CrearValoracionDto(val idServicio: Long, val puntuacion: Int)
data class ValoracionDto(val idServicio: Long?, val puntuacion: Int?)
