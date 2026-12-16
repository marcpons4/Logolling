package com.marponlac.logolling.data.repository

import com.marponlac.logolling.data.remote.api.HistorialApi
import com.marponlac.logolling.data.remote.dto.CrearValoracionDto
import com.marponlac.logolling.data.remote.dto.requerido
import retrofit2.HttpException

/** Conserva el orden por fecha que devuelve la consulta de servicios completados. */
class HistorialRepository(private val api: HistorialApi) {
    suspend fun cargar() = api.historial().map { it.aModelo() }

    suspend fun valorar(idServicio: Long, puntos: Int): Int {
        require(puntos in 1..5)
        val guardada = try {
            api.valorar(CrearValoracionDto(idServicio, puntos))
        } catch (error: HttpException) {
            // Si se perdió la respuesta del primer envío, el reintento puede encontrarla ya guardada.
            if (error.code() != 409) throw error
            api.valoracion(idServicio)
        }
        check(guardada.idServicio == idServicio)
        return requerido(guardada.puntuacion).also { check(it in 1..5) }
    }
}
