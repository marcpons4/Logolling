package com.marponlac.logolling.data.remote

import com.marponlac.logolling.data.model.ImagenSeleccionada
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

// Retrofit envía los bytes seleccionados. La URI de la galería se queda en el teléfono.
internal fun ImagenSeleccionada.parteMultipart(): MultipartBody.Part {
    require(bytes.size in 1..ImagenSeleccionada.MAX_BYTES)
    require(tipo == "image/jpeg" || tipo == "image/png")
    val nombre = if (tipo == "image/png") "imagen.png" else "imagen.jpg"
    return MultipartBody.Part.createFormData("imagen", nombre, bytes.toRequestBody(tipo.toMediaType()))
}
