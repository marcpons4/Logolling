package com.marponlac.logolling.data.remote.api

import com.marponlac.logolling.data.remote.dto.ConversacionDto
import com.marponlac.logolling.data.remote.dto.CrearMensajeDto
import com.marponlac.logolling.data.remote.dto.MensajeDto
import okhttp3.MultipartBody
import retrofit2.http.*

/** Retrofit añade el JWT de la sesión a estas peticiones a través de OkHttp. */
interface MensajesApi {
    @GET("api/conversaciones")
    suspend fun conversaciones(): List<ConversacionDto>

    @GET("api/mensajes/conversacion/{id}")
    suspend fun mensajes(
        @Path("id") id: Long,
        @Query("antesDe") antesDe: Long? = null,
        @Query("despuesDe") despuesDe: Long? = null,
        @Query("limite") limite: Int? = null
    ): List<MensajeDto>

    @PATCH("api/mensajes/conversacion/{id}/leidos")
    suspend fun marcarLeidos(@Path("id") id: Long, @Query("hasta") hasta: Long)

    @POST("api/mensajes")
    suspend fun enviar(@Body mensaje: CrearMensajeDto): MensajeDto

    @Multipart
    @POST("api/mensajes/conversacion/{id}/imagen")
    suspend fun enviarImagen(@Path("id") id: Long, @Part imagen: MultipartBody.Part): MensajeDto
}
