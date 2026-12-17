package com.marponlac.logolling.data.repository

import com.marponlac.logolling.data.model.Conversacion
import com.marponlac.logolling.data.model.ImagenSeleccionada
import com.marponlac.logolling.data.model.Mensaje
import com.marponlac.logolling.data.remote.api.MensajesApi
import com.marponlac.logolling.data.remote.dto.CrearMensajeDto
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

/** Adapta los contratos de Spring a la bandeja y al chat de la sesión actual. */
class MensajesRepository(private val api: MensajesApi, private val idUsuario: Long) {
    suspend fun conversaciones(): List<Conversacion> = api.conversaciones()
        .map { it.aModelo() }
        .sortedByDescending { it.fecha }

    // Al abrir descargamos la última página. Después solo pedimos lo nuevo o la página anterior.
    suspend fun mensajes(chat: Long, antes: Long? = null, despues: Long? = null): List<Mensaje> =
        api.mensajes(chat, antes, despues, if (despues == null) TAMANO_PAGINA else null)
            .map { it.aModelo(chat, idUsuario) }

    suspend fun marcarLeidos(chat: Long, hasta: Long) = api.marcarLeidos(chat, hasta)

    suspend fun enviar(chat: Long, texto: String): Mensaje {
        require(texto.isNotBlank() && texto.length <= MAX_TEXTO)
        return api.enviar(CrearMensajeDto(chat, idUsuario, texto.trim())).aModelo(chat, idUsuario)
    }

    suspend fun enviarImagen(chat: Long, imagen: ImagenSeleccionada): Mensaje {
        require(imagen.bytes.size in 1..ImagenSeleccionada.MAX_BYTES)
        require(imagen.tipo == "image/jpeg" || imagen.tipo == "image/png")
        val nombre = if (imagen.tipo == "image/png") "imagen.png" else "imagen.jpg"
        // El servidor recibe los bytes, nunca la URI content:// del selector de Android.
        val cuerpo = imagen.bytes.toRequestBody(imagen.tipo.toMediaType())
        val parte = MultipartBody.Part.createFormData("imagen", nombre, cuerpo)
        return api.enviarImagen(chat, parte).aModelo(chat, idUsuario)
    }

    companion object {
        const val TAMANO_PAGINA = 50
        const val MAX_TEXTO = 4_000
    }
}
