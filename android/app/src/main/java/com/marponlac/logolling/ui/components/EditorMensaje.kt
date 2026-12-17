package com.marponlac.logolling.ui.components

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import coil3.ImageLoader
import coil3.compose.AsyncImage
import com.marponlac.logolling.R
import com.marponlac.logolling.data.model.ImagenSeleccionada
import com.marponlac.logolling.data.repository.prepararImagen
import com.marponlac.logolling.ui.theme.*
import com.marponlac.logolling.viewmodel.EstadoChat

/** El selector del sistema da permiso de lectura solo sobre el archivo elegido. */
@Composable
internal fun EditorMensaje(
    estado: EstadoChat,
    escribir: (String) -> Unit,
    seleccionar: (suspend () -> ImagenSeleccionada) -> Unit,
    cancelar: () -> Unit,
    enviar: () -> Unit,
    imageLoader: ImageLoader
) {
    val resolver = LocalContext.current.applicationContext.contentResolver
    val selector = rememberLauncherForActivityResult(PickVisualMedia()) { uri ->
        if (uri != null) seleccionar { prepararImagen(resolver, uri) }
    }
    if (estado.ocupado) LinearProgressIndicator(Modifier.fillMaxWidth().semantics {
        contentDescription = if (estado.preparando) "Preparando imagen" else "Enviando mensaje"
    })
    estado.errorImagen?.let { Text(it, Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.error,
        style = MaterialTheme.typography.bodyMedium) }
    Row(
        Modifier.fillMaxWidth().padding(12.dp, 8.dp)
            .background(Primario, RoundedCornerShape(28.dp)).padding(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = { selector.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly)) },
            enabled = !estado.ocupado) {
            Icon(painterResource(R.drawable.ic_adjuntar_imagen), "Seleccionar imagen", tint = Texto)
        }
        if (estado.imagen != null) {
            // Si ya había texto escrito, sigue en el borrador después de enviar la foto.
            AsyncImage(model = estado.imagen.bytes, imageLoader = imageLoader, contentDescription = "Vista previa",
                modifier = Modifier.weight(1f).height(76.dp).clip(RoundedCornerShape(10.dp)))
            TextButton(onClick = cancelar, enabled = !estado.ocupado) { Text("Cancelar", color = Texto) }
        } else {
            BasicTextField(
                value = estado.texto, onValueChange = escribir, maxLines = 4,
                enabled = !estado.ocupado, textStyle = MaterialTheme.typography.bodyMedium.copy(color = Texto),
                cursorBrush = SolidColor(Texto),
                modifier = Modifier.weight(1f).padding(vertical = 8.dp).semantics { contentDescription = "Mensaje" }
            ) { campo ->
                Box {
                    if (estado.texto.isEmpty()) Text("Escribe un mensaje…", style = MaterialTheme.typography.bodyMedium)
                    campo()
                }
            }
        }
        IconButton(onClick = enviar, enabled = estado.puedeEnviar) {
            Icon(painterResource(R.drawable.ic_enviar_mensaje), "Enviar mensaje",
                tint = Texto.copy(alpha = if (estado.puedeEnviar) 1f else .68f))
        }
    }
}
