package com.marponlac.logolling.data.remote.dto

import com.marponlac.logolling.data.model.Conversacion
import com.marponlac.logolling.data.model.Mensaje

/** Resumen de la bandeja. Una conversación recién creada puede no tener mensajes. */
data class ConversacionDto(
    val idConversacion: Long?,
    val nombre: String?,
    val apellidos: String?,
    val fotoPerfil: String?,
    val ultimoMensaje: String?,
    val fechaUltimoMensaje: String?,
    val sinLeer: Long?,
    val titulo: String? = null,
    val estadoAcuerdo: String? = null,
    val idInterlocutor: Long? = null,
    val idPublicacion: Long? = null,
    val idInteresado: Long? = null,
) {
    fun aModelo() =
        Conversacion(
            requerido(idConversacion),
            "${requerido(nombre)} ${requerido(apellidos)}".trim(),
            fotoPerfil,
            ultimoMensaje,
            fechaUltimoMensaje,
            requerido(sinLeer),
            titulo,
            estadoAcuerdo,
            idInterlocutor,
        )
}

data class MensajeDto(
    val idMensaje: Long?,
    val idConversacion: Long?,
    val idEmisor: Long?,
    val contenido: String?,
    val fechaEnvio: String?,
    val leido: Boolean?,
    val imagen: String?,
) {
    fun aModelo(chat: Long, idUsuario: Long): Mensaje {
        require(idConversacion == chat)
        // Solo aceptamos la ruta privada de la API para este mensaje.
        require(imagen == null || imagen == "api/mensajes/$idMensaje/imagen")
        // Comparamos IDs reales. La posición de la burbuja no depende del nombre ni del orden.
        return Mensaje(
            requerido(idMensaje),
            requerido(idEmisor) == idUsuario,
            requerido(contenido),
            requerido(fechaEnvio),
            imagen,
            requerido(leido),
        )
    }
}

data class CrearMensajeDto(val idConversacion: Long, val idEmisor: Long, val contenido: String)
