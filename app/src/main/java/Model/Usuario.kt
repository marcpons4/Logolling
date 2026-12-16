
package com.marponlac.logolling.Model

/**
 * Modelo que representa los datos de un usuario de Logolling.
 * Está basado en la tabla "usuarios" de MySQL.
 */
data class Usuario(

    // Identificador único del usuario.
    val idUsuario: Long,

    // Datos personales obligatorios.
    val nombre: String,
    val apellidos: String,
    val email: String,

    // Datos opcionales del perfil.
    val fotoPerfil: String? = null,
    val descripcion: String? = null,
    val telefono: String? = null,

    // Permisos y estado de la cuenta.
    val esAdmin: Boolean = false,
    val activo: Boolean = true

) {
    // Nombre completo para mostrar en la pantalla de perfil.
    val nombreCompleto: String
        get() = "$nombre $apellidos".trim()
}
