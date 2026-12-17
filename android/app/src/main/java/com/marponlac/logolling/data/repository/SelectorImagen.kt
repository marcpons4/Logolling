package com.marponlac.logolling.data.repository

import android.content.ContentResolver
import android.graphics.BitmapFactory
import android.net.Uri
import com.marponlac.logolling.data.model.ImagenSeleccionada
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream

/** Leemos fuera del hilo de la interfaz y cortamos aunque el proveedor no indique el tamaño. */
suspend fun prepararImagen(resolver: ContentResolver, uri: Uri): ImagenSeleccionada = withContext(Dispatchers.IO) {
    val salida = ByteArrayOutputStream()
    requireNotNull(resolver.openInputStream(uri)).use { entrada ->
        val bloque = ByteArray(DEFAULT_BUFFER_SIZE)
        while (true) {
            ensureActive()
            val leidos = entrada.read(bloque)
            if (leidos == -1) break
            require(salida.size() + leidos <= ImagenSeleccionada.MAX_BYTES)
            salida.write(bloque, 0, leidos)
        }
    }

    // Leemos la cabecera sin descomprimir la foto completa. Spring vuelve a comprobar el archivo.
    val bytes = salida.toByteArray()
    val info = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeByteArray(bytes, 0, bytes.size, info)
    require(info.outMimeType == "image/jpeg" || info.outMimeType == "image/png")
    require(info.outWidth in 1..8192 && info.outHeight in 1..8192)
    require(info.outWidth.toLong() * info.outHeight <= 20_000_000L)
    ImagenSeleccionada(bytes, info.outMimeType)
}
