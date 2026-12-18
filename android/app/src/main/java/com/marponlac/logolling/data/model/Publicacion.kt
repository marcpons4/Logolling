package com.marponlac.logolling.data.model

data class Publicacion(
    val id: Long,
    val idUsuario: Long,
    val tiposServicio: List<TipoServicio>,
    val titulo: String,
    val descripcion: String,
    val imagen: String?,
    val modalidad: Modalidad,
    val ubicacion: String?,
    val estado: EstadoPublicacion,
    val nombreAutor: String? = null,
    val fotoAutor: String? = null
)
