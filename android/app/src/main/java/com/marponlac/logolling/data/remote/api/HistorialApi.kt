package com.marponlac.logolling.data.remote.api

import com.marponlac.logolling.data.remote.dto.CrearValoracionDto
import com.marponlac.logolling.data.remote.dto.HistorialDto
import com.marponlac.logolling.data.remote.dto.ValoracionDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

/** Retrofit envía el JWT de la sesión. La app nunca elige de quién es el historial. */
interface HistorialApi {
    @GET("api/servicios/historial")
    suspend fun historial(): List<HistorialDto>

    @POST("api/valoraciones")
    suspend fun valorar(@Body datos: CrearValoracionDto): ValoracionDto

    @GET("api/valoraciones/{idServicio}")
    suspend fun valoracion(@Path("idServicio") idServicio: Long): ValoracionDto
}
