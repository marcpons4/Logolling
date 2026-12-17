package com.marponlac.logolling.data.remote.dto

// De UsuarioDTO solo necesitamos la identidad y la foto de la sesión.
internal data class IdentidadDto(
    val idUsuario: Long?,
    val fotoPerfil: String?,
    val nombre: String?,
    val apellidos: String?,
    val email: String?,
    val telefono: String? = null,
)
