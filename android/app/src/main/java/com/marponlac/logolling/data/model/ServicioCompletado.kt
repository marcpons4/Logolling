package com.marponlac.logolling.data.model

/** El servidor identifica al otro participante según el papel de la sesión en cada servicio. */
data class ServicioCompletado(
    val idServicio: Long,
    val prestado: Boolean,
    val titulo: String,
    val descripcion: String,
    val categoria: String,
    val fechaServicio: String?,
    val nombreCompleto: String,
    val fotoPerfil: String?,
    val puntuacion: Int?
) {
    val puedeValorar: Boolean get() = !prestado && puntuacion == null
}
