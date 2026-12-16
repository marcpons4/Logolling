package com.marponlac.logolling.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil3.ImageLoader
import coil3.compose.AsyncImage
import com.marponlac.logolling.ui.theme.Fondo
import com.marponlac.logolling.ui.theme.Texto

/** Las dos vistas usan el mismo cliente autenticado para que la API compruebe quién abre la imagen. */
@Composable
internal fun ImagenMensaje(url: String, imageLoader: ImageLoader) {
    var ampliar by remember(url) { mutableStateOf(false) }
    FotoPrivada(url, imageLoader, Modifier.width(220.dp).height(164.dp).clickable { ampliar = true })
    if (ampliar) {
        Dialog(
            onDismissRequest = { ampliar = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(Modifier.fillMaxSize(.92f), color = Fondo, shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    // El botón conserva su espacio aunque el teléfono esté en horizontal.
                    FotoPrivada(url, imageLoader, Modifier.fillMaxWidth().weight(1f))
                    Button(onClick = { ampliar = false }) { Text("Cerrar", color = Texto) }
                }
            }
        }
    }
}

@Composable
private fun FotoPrivada(url: String, imageLoader: ImageLoader, modifier: Modifier) {
    var intento by remember(url) { mutableIntStateOf(0) }
    key(url, intento) {
        var cargando by remember { mutableStateOf(true) }
        var error by remember { mutableStateOf(false) }
        Box(modifier, contentAlignment = Alignment.Center) {
            AsyncImage(
                model = url, imageLoader = imageLoader, contentDescription = "Imagen del mensaje",
                modifier = Modifier.matchParentSize(),
                onSuccess = { cargando = false },
                onError = { cargando = false; error = true }
            )
            if (cargando) CircularProgressIndicator(color = Texto)
            if (error) TextButton(onClick = { intento++ }) { Text("Error de imagen · Reintentar", color = Texto) }
        }
    }
}
