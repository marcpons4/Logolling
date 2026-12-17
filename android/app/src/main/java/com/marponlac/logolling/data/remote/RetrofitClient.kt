package com.marponlac.logolling.data.remote

import com.google.gson.GsonBuilder
import com.google.gson.Strictness
import com.marponlac.logolling.BuildConfig
import com.marponlac.logolling.data.remote.api.CatalogoApi
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    internal val auth by lazy { crear(BuildConfig.API_URL, OkHttpClient()).create(com.marponlac.logolling.data.remote.api.AuthApi::class.java) }
    val catalogo: CatalogoApi by lazy { crearCatalogo(BuildConfig.API_URL) }

    fun crearCatalogo(urlBase: String, cliente: OkHttpClient = OkHttpClient()): CatalogoApi =
        crear(urlBase, cliente).create(CatalogoApi::class.java)

    internal fun crear(urlBase: String, cliente: OkHttpClient): Retrofit {
        val gson = GsonBuilder().setStrictness(Strictness.STRICT).create()
        return Retrofit.Builder()
            .baseUrl(urlBase)
            .client(cliente)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
    }

    /** Coil puede cargar avatares externos. El JWT solo viaja a la API de Logolling. */
    internal fun clienteSesion(urlBase: String, token: String, expirar: () -> Unit = {}): OkHttpClient {
        val base = urlBase.toHttpUrl()
        return OkHttpClient.Builder().addInterceptor { cadena ->
            val solicitud = cadena.request()
            val url = solicitud.url
            val propia = url.scheme == base.scheme && url.host == base.host && url.port == base.port &&
                url.encodedPath.startsWith(base.encodedPath + "api/")
            val peticion = if (propia) solicitud.newBuilder().header("Authorization", "Bearer $token").build()
                else solicitud
            cadena.proceed(peticion).also { if (propia && it.code == 401) expirar() }
        }.build()
    }
}
