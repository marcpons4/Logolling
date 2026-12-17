package com.marponlac.logolling.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import coil3.compose.AsyncImage
import com.marponlac.logolling.data.remote.urlFotoPerfil
import com.marponlac.logolling.ui.theme.Primario

@Composable
fun AvatarUsuario(nombre: String, foto: String?, modifier: Modifier) {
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
        urlFotoPerfil(foto)?.let {
            AsyncImage(
                it,
                "Foto de $nombre",
                Modifier.matchParentSize(),
                contentScale = ContentScale.Crop,
            )
        }
    }
}
