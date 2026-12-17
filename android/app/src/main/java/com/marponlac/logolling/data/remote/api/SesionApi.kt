package com.marponlac.logolling.data.remote.api

import com.marponlac.logolling.data.remote.dto.IdentidadDto
import retrofit2.http.GET

internal interface SesionApi {
    @GET("api/usuarios/me")
    suspend fun identidad(): IdentidadDto
}
