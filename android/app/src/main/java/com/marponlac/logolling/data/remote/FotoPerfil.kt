package com.marponlac.logolling.data.remote

import com.marponlac.logolling.BuildConfig
import okhttp3.HttpUrl.Companion.toHttpUrl

/** Admite fotos web o rutas del servidor. Una URI local de otro teléfono no es una foto remota. */
fun urlFotoPerfil(foto: String?): String? {
    val ruta = foto?.trim()?.takeIf { it.isNotEmpty() } ?: return null
    return BuildConfig.API_URL.toHttpUrl().resolve(ruta)?.toString()
}
