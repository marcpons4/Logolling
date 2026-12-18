package com.marponlac.logolling.data.remote.api

import com.marponlac.logolling.data.remote.dto.*
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.Path
import retrofit2.http.Query

interface CatalogoApi {
    @GET("api/tipos-servicio")
    suspend fun obtenerCategorias(): Response<List<TipoServicioDto?>>

    @GET("api/publicaciones")
    suspend fun obtenerPublicaciones(
        @Query("texto") texto: String? = null,
        @Query("categoria") categorias: List<Int> = emptyList(),
        @Query("pagina") pagina: Int = 0,
        @Query("limite") limite: Int = 20,
        @Query("semilla") semilla: Long? = null
    ): Response<PaginaPublicacionesDto>

    @GET("api/publicaciones/{id}")
    suspend fun obtenerPublicacion(@Path("id") id: Long): Response<PublicacionDto>

    @Headers("Cache-Control: no-cache")
    @GET("api/publicaciones/{id}/disponibilidad")
    suspend fun obtenerDisponibilidad(@Path("id") id: Long): Response<DisponibilidadDto>
}
