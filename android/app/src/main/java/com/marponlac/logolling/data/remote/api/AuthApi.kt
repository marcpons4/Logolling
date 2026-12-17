package com.marponlac.logolling.data.remote.api

import com.marponlac.logolling.data.remote.dto.*
import retrofit2.http.*

internal interface AuthApi {
    @POST("api/auth/login")
    suspend fun login(@Body datos: LoginDto): TokenDto

    @POST("api/auth/register")
    suspend fun registro(@Body datos: RegistroDto): TokenDto
}
