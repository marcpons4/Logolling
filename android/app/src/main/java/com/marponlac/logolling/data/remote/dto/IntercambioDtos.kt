package com.marponlac.logolling.data.remote.dto

import com.marponlac.logolling.data.model.Modalidad

internal data class PerfilDto(
    val idUsuario: Long,
    val nombre: String,
    val apellidos: String,
    val descripcion: String?,
    val fotoPerfil: String?,
    val media: Double?,
    val valoraciones: Long,
    val calendario: List<FranjaDto>,
    val publicaciones: List<PublicacionDto>,
)

internal data class Semana(val cambios: List<FranjaDto>)

internal data class Oferta(
    val titulo: String,
    val descripcion: String,
    val idTipoServicio: Int,
    val modalidad: Modalidad,
    val ubicacion: String?,
    val imagen: String?,
)

internal data class Acuerdo(
    val idServicio: Long,
    val idSolicitante: Long,
    val estado: String,
    val finSolicitante: Boolean,
    val finPrestador: Boolean,
)

internal data class Solicitud(val idConversacion: Long)
