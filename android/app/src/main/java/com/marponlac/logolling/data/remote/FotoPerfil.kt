package com.marponlac.logolling.data.remote

import com.marponlac.logolling.BuildConfig
import okhttp3.HttpUrl.Companion.toHttpUrl

/** Solo convertimos referencias relativas de la API. El JWT no sale de su origen. */
fun urlFotoPerfil(foto: String?): String? {
    val ruta = foto?.takeIf { it.startsWith("api/") } ?: return null
    val base = BuildConfig.API_URL.toHttpUrl()
    val url = base.resolve(ruta) ?: return null
    return url.takeIf {
        it.encodedPath.startsWith(base.encodedPath + "api/") && it.query == null && it.fragment == null
    }?.toString()
}
