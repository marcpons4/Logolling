package com.marponlac.logolling.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import kotlin.getValue
import kotlin.jvm.java

object ApiClient {


    //IP en el servi
    //private const val BASE_URL = "http://10.0.2.2:8001/"

    //por ahora, ponemos la IP por la que nos conectamos
    //por Tailscale
    //private const val BASE_URL = "http://100.114.119.37:8001/"

    //local
    private const val BASE_URL = "http://192.168.3.173:8001/"

    val api: ApiService by lazy {

        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}