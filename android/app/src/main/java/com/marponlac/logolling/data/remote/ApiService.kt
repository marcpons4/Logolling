package com.marponlac.logolling.data.remote

import com.google.gson.JsonElement
import retrofit2.Response
import retrofit2.http.GET

interface ApiService {

    @GET("api/usuarios")
    suspend fun obtenerUsuarios(): Response<JsonElement>

}