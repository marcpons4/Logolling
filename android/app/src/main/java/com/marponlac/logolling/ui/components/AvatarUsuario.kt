package com.marponlac.logolling.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import coil3.ImageLoader
import com.marponlac.logolling.ui.theme.Primario

@Composable
fun AvatarUsuario(
    nombre: String, foto: String?, modifier: Modifier,
    imageLoader: ImageLoader? = LocalImagenesSesion.current,
) {
    val iniciales =
        nombre
            .trim()
            .split(Regex("\\s+"))
            .take(2)
            .mapNotNull { it.firstOrNull() }
            .joinToString("")
            .uppercase()
    Box(modifier.clip(CircleShape).background(Primario), contentAlignment = Alignment.Center) {
        Text(iniciales)
        foto?.let { ImagenRemota(it, "Foto de $nombre", Modifier.matchParentSize(), imageLoader) }
    }
}
