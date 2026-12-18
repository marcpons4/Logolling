package com.marponlac.logolling.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import coil3.ImageLoader
import coil3.compose.AsyncImage
import com.marponlac.logolling.data.remote.urlFotoPerfil

internal val LocalImagenesSesion = staticCompositionLocalOf<ImageLoader?> { null }

@Composable
internal fun ImagenRemota(
    referencia: String,
    descripcion: String?,
    modifier: Modifier,
    imageLoader: ImageLoader? = LocalImagenesSesion.current,
) {
    val url = urlFotoPerfil(referencia)
    if (imageLoader == null) {
        AsyncImage(url, descripcion, modifier, contentScale = ContentScale.Crop)
    } else {
        AsyncImage(url, descripcion, imageLoader, modifier, contentScale = ContentScale.Crop)
    }
}
