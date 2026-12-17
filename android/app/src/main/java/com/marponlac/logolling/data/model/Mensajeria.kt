package com.marponlac.logolling.data.model

/** Los datos del interlocutor ya vienen resueltos para cualquiera de los dos participantes. */
data class Conversacion(
    val id: Long,
    val nombreCompleto: String,
    val fotoPerfil: String?,
    val ultimoMensaje: String?,
    val fecha: String?,
    val sinLeer: Long,
    val titulo: String? = null,
    val estadoAcuerdo: String? = null,
    val idInterlocutor: Long? = null,
)

data class Mensaje(
    val id: Long,
    val propio: Boolean,
    val contenido: String,
    val fecha: String,
    val imagen: String?,
    val leido: Boolean,
)

/** Solo vive en el borrador local hasta enviar o cancelar. */
class ImagenSeleccionada(val bytes: ByteArray, val tipo: String) {
    companion object {
        const val MAX_BYTES = 5 * 1024 * 1024
    }
}
