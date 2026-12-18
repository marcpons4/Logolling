package com.marponlac.logolling.ui.components

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.marponlac.logolling.data.repository.prepararImagen
import com.marponlac.logolling.ui.theme.Fondo
import com.marponlac.logolling.viewmodel.EditorImagenViewModel
import com.marponlac.logolling.viewmodel.EstadoEditorImagen

@Composable
internal fun CampoImagen(
    editor: EditorImagenViewModel,
    estado: EstadoEditorImagen,
    fotoActual: String?,
    nombrePerfil: String? = null,
) {
    val resolver = LocalContext.current.applicationContext.contentResolver
    val selector = rememberLauncherForActivityResult(PickVisualMedia()) { uri ->
        if (uri != null) editor.seleccionar { prepararImagen(resolver, uri) }
    }
    var confirmar by remember { mutableStateOf(false) }
    val imagen = estado.imagen
    val etiqueta = if (nombrePerfil != null) "Foto de perfil" else "Imagen de la publicación"
    val miniatura = if (nombrePerfil == null) Modifier.fillMaxWidth().height(135.dp).clip(RoundedCornerShape(12.dp))
        else Modifier.size(72.dp).clip(CircleShape)

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        if (imagen != null) {
            AsyncImage(
                imagen.bytes, "Vista previa de la imagen",
                modifier = miniatura, contentScale = ContentScale.Crop,
            )
        } else if (nombrePerfil != null) {
            AvatarUsuario(nombrePerfil, fotoActual.takeUnless { estado.quitar }, miniatura)
        } else if (fotoActual != null && !estado.quitar) {
            ImagenRemota(fotoActual, etiqueta, miniatura)
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            TextButton(
                enabled = !estado.ocupado,
                onClick = { selector.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly)) },
            ) {
                Text(
                    when {
                        nombrePerfil != null -> "Cambiar foto"
                        fotoActual != null || imagen != null -> "Cambiar imagen"
                        else -> "Añadir imagen"
                    }
                )
            }
            if (fotoActual != null && !estado.quitar) {
                TextButton(enabled = !estado.ocupado, onClick = { confirmar = true }) {
                    Text("Eliminar imagen")
                }
            }
            if (imagen != null || estado.quitar) {
                TextButton(enabled = !estado.ocupado, onClick = { editor.cambiarQuitar(false) }) {
                    Text(if (fotoActual == null) "Quitar selección" else "Conservar imagen actual")
                }
            }
        }
        if (estado.preparando || estado.guardando) {
            LinearProgressIndicator(Modifier.fillMaxWidth())
            Text(if (estado.preparando) "Preparando imagen…" else "Guardando…")
        }
        estado.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
    }
    if (confirmar) {
        AlertDialog(
            onDismissRequest = { confirmar = false },
            containerColor = Fondo,
            text = { Text("¿Quieres eliminar la imagen actual al guardar?") },
            dismissButton = { TextButton(onClick = { confirmar = false }) { Text("Cancelar") } },
            confirmButton = {
                TextButton(onClick = {
                    confirmar = false
                    editor.cambiarQuitar(true)
                }) { Text("Eliminar") }
            },
        )
    }
}
