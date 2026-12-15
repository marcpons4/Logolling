package com.marponlac.logolling.data.model

import android.net.Uri

data class BorradorPublicacion(
    val titulo: String,
    val descripcion: String,
    val idTipoServicio: Int?,
    val modalidad: Modalidad?,
    val ubicacion: String?,
    val imagenLocal: Uri?,
    val disponibilidad: List<FranjaSemanal>
) {
    fun validar(): String? = when {
        titulo.isBlank() -> "Introduce un título."
        titulo.length > 100 -> "El título admite hasta 100 caracteres."
        descripcion.isBlank() -> "Introduce una descripción."
        idTipoServicio == null || idTipoServicio <= 0 -> "Selecciona una categoría."
        modalidad == null -> "Selecciona una modalidad."
        (ubicacion?.length ?: 0) > 150 -> "La ubicación admite hasta 150 caracteres."
        else -> null
    }
}

data class FranjaSemanal(val diaSemana: Int, val hora: Int, val estado: EstadoDisponibilidad)
