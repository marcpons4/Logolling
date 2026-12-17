package com.marponlac.logolling.data.remote.api

import com.marponlac.logolling.data.remote.dto.*
import retrofit2.http.*

internal interface CuentaApi {
    @GET("api/favoritos/usuario/{id}")
    suspend fun favoritos(@Path("id") id: Long): List<FavoritoDto>

    @POST("api/favoritos")
    suspend fun marcar(@Query("idUsuario") usuario: Long, @Query("idPublicacion") publicacion: Long): FavoritoDto

    @DELETE("api/favoritos")
    suspend fun desmarcar(@Query("idUsuario") usuario: Long, @Query("idPublicacion") publicacion: Long)

    @GET("api/disponibilidad/usuario/{id}")
    suspend fun calendario(@Path("id") id: Long): List<FranjaDto>

    @PUT("api/disponibilidad")
    suspend fun guardar(@Body datos: FranjaDto): FranjaDto
}
