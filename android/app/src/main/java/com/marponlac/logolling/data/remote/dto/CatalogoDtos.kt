package com.marponlac.logolling.data.remote.dto

import com.google.gson.JsonParseException
import com.marponlac.logolling.data.model.TipoServicio
import com.marponlac.logolling.data.model.Publicacion
import com.marponlac.logolling.data.model.PaginaPublicaciones
import com.marponlac.logolling.data.model.Disponibilidad
import com.marponlac.logolling.data.model.EstadoDisponibilidad
import com.marponlac.logolling.data.model.EstadoPublicacion
import com.marponlac.logolling.data.model.Modalidad
/*
 * Gson puede leer un campo ausente como null. Los DTO admiten ese caso y la
 * conversión comprueba el contrato antes de entregar modelos a la interfaz.
 */
data class TipoServicioDto(val id: Int?, val nombre: String?, val icono: String?) {
    fun aModelo() = TipoServicio(requerido(id), requerido(nombre), requerido(icono))
}

data class PublicacionDto(
    val id: Long?,
    val idUsuario: Long?,
    val tipoServicio: TipoServicioDto?,
    val titulo: String?,
    val descripcion: String?,
    val imagen: String?,
    val modalidad: Modalidad?,
    val ubicacion: String?,
    val estado: EstadoPublicacion?,
    val nombreAutor: String? = null,
    val fotoAutor: String? = null,
    val tiposServicio: List<TipoServicioDto?>? = null
) {
    fun aModelo() = Publicacion(
        requerido(id), requerido(idUsuario),
        (tiposServicio ?: listOf(requerido(tipoServicio))).map { requerido(it).aModelo() },
        requerido(titulo), requerido(descripcion), imagen, requerido(modalidad), ubicacion, requerido(estado),
        nombreAutor, fotoAutor
    )
}

data class PaginaPublicacionesDto(
    val elementos: List<PublicacionDto?>?,
    val pagina: Int?,
    val haySiguiente: Boolean?
) {
    fun aModelo() = PaginaPublicaciones(
        requerido(elementos).map { requerido(it).aModelo() }, requerido(pagina), requerido(haySiguiente)
    )
}

data class DisponibilidadDto(
    val diaSemana: Int?,
    val hora: String?,
    val zonaHoraria: String?,
    val estado: EstadoDisponibilidad?
) {
    fun aModelo() = Disponibilidad(requerido(diaSemana), requerido(hora), requerido(zonaHoraria), requerido(estado))
}

internal fun <T : Any> requerido(valor: T?): T =
    valor ?: throw JsonParseException("Falta un valor requerido en la respuesta")
