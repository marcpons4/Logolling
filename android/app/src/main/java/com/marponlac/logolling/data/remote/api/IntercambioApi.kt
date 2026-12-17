package com.marponlac.logolling.data.remote.api

import com.marponlac.logolling.data.remote.dto.*
import retrofit2.Response
import retrofit2.http.*

internal interface IntercambioApi {
    @GET("api/usuarios/me") suspend fun identidad(): IdentidadDto

    @GET("api/usuarios/{id}/perfil") suspend fun perfil(@Path("id") id: Long): PerfilDto

    @PATCH("api/usuarios/me") suspend fun editarPerfil(@Body datos: Map<String, String>)

    @PUT("api/usuarios/me/clave") suspend fun clave(@Body datos: Map<String, String>)

    @PUT("api/disponibilidad/semana") suspend fun semana(@Body semana: Semana): List<FranjaDto>

    @POST("api/publicaciones") suspend fun crear(@Body oferta: Oferta)

    @PUT("api/publicaciones/{id}") suspend fun editar(@Path("id") id: Long, @Body oferta: Oferta)

    @DELETE("api/publicaciones/{id}") suspend fun eliminar(@Path("id") id: Long)

    @GET("api/conversaciones") suspend fun bandeja(): List<ConversacionDto>

    @POST("api/servicios/solicitar/{id}") suspend fun solicitar(@Path("id") id: Long): Solicitud

    @GET("api/servicios/conversacion/{id}")
    suspend fun acuerdo(@Path("id") id: Long): Response<Acuerdo>

    @GET("api/servicios/publicacion/{id}/ultimo")
    suspend fun ultimo(@Path("id") id: Long): Response<Acuerdo>

    @PATCH("api/servicios/{id}/estado")
    suspend fun cambiar(@Path("id") id: Long, @Query("estado") estado: String): Acuerdo
}
