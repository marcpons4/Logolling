package com.marponlac.logolling.data.remote

import com.google.gson.GsonBuilder
import com.google.gson.Strictness
import com.marponlac.logolling.BuildConfig
import com.marponlac.logolling.data.remote.api.CatalogoApi
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import kotlin.getValue
import kotlin.jvm.java
object RetrofitClient {
    val catalogo: CatalogoApi by lazy {
        crearCatalogo(BuildConfig.API_URL)
    }

    fun crearCatalogo(
        urlBase: String,
        cliente: OkHttpClient = OkHttpClient()
    ): CatalogoApi {
        val gson = GsonBuilder()
            .setStrictness(com.google.gson.Strictness.STRICT)
            .create()

        return Retrofit.Builder()
            .baseUrl(urlBase)
            .client(cliente)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
            .create(CatalogoApi::class.java)
    }
}