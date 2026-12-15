package com.marponlac.logolling.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.marponlac.logolling.R
import com.marponlac.logolling.data.model.EstadoDisponibilidad
import com.marponlac.logolling.data.model.Publicacion
import com.marponlac.logolling.ui.theme.Primario
import com.marponlac.logolling.ui.theme.Texto

private val fondoFicha = Brush.verticalGradient(listOf(Primario, Color.Transparent))

@Composable
fun Mytarjetapubli(
    publicacion: Publicacion,
    favorito: Boolean,
    alCambiarFavorito: () -> Unit,
    modifier: Modifier = Modifier,
    disponibilidad: EstadoDisponibilidad? = null,
    mostrarImagenServicio: Boolean = false,
    alAbrir: (() -> Unit)? = null
) {
    Column(modifier) {
        TarjetaServicio(publicacion, disponibilidad, alAbrir) { Favorito(favorito, alCambiarFavorito) }
        if (mostrarImagenServicio && !publicacion.imagen.isNullOrBlank()) {
            AsyncImage(publicacion.imagen, publicacion.titulo,
                Modifier.fillMaxWidth().aspectRatio(405f / 190).clip(RoundedCornerShape(10.dp)),
                contentScale = ContentScale.Crop)
        }
    }
}

@Composable
internal fun TarjetaPropia(
    publicacion: Publicacion,
    alAbrir: () -> Unit,
    alEliminar: () -> Unit,
    permiteEliminar: Boolean
) {
    TarjetaServicio(publicacion, null, alAbrir) {
        IconButton(onClick = alEliminar, enabled = permiteEliminar) {
            Icon(painterResource(R.drawable.ic_papelera), "Eliminar publicación")
        }
    }
}

@Composable
private fun TarjetaServicio(
    publicacion: Publicacion,
    disponibilidad: EstadoDisponibilidad?,
    alAbrir: (() -> Unit)?,
    accion: @Composable () -> Unit
) {
    // La caja de 407 × 178 incluye el margen transparente del banderón original.
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val escala = maxWidth / 407.dp
        val alto = 178.dp * escala
        val margen = 5.dp * escala
        val secundario = Texto.copy(alpha = 0.49f)
        val pulsable = if (alAbrir == null) Modifier else Modifier.clickable(onClick = alAbrir)
        Box(Modifier.fillMaxWidth().heightIn(min = alto).then(pulsable)) {
            Box(Modifier.matchParentSize().padding(horizontal = margen)
                .padding(bottom = 10.dp * escala)
                .background(fondoFicha, RoundedCornerShape(22.dp)))
            Column(
                Modifier.fillMaxWidth().padding(start = 14.dp * escala, end = 28.dp * escala,
                    top = 6.dp * escala, bottom = 25.dp * escala)
            ) {
                val foto = publicacion.fotoAutor
                if (!foto.isNullOrBlank()) {
                    AsyncImage(foto, "Foto del autor",
                        Modifier.size(48.dp * escala, 46.dp * escala).clip(CircleShape),
                        contentScale = ContentScale.Crop)
                    Spacer(Modifier.height(7.dp * escala))
                }
                Box(
                    if (foto.isNullOrBlank()) Modifier.heightIn(min = 70.dp * escala).padding(end = 42.dp)
                    else Modifier,
                    contentAlignment = Alignment.CenterStart
                ) {
                    Text(publicacion.titulo, style = MaterialTheme.typography.titleSmall,
                        color = Texto, maxLines = if (foto.isNullOrBlank()) 2 else 1,
                        overflow = TextOverflow.Ellipsis)
                }
                Spacer(Modifier.height(5.dp * escala))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Dato(publicacion.descripcion, Texto, Modifier.weight(1f).padding(end = 8.dp))
                    publicacion.nombreAutor?.takeIf { it.isNotBlank() }?.let {
                        Dato(it, secundario, Modifier.widthIn(max = 130.dp * escala))
                    }
                }
                Dato("${publicacion.tipoServicio.nombre} · ${publicacion.modalidad.etiqueta}",
                    secundario, Modifier.fillMaxWidth(0.78f))
                publicacion.ubicacion?.takeIf { it.isNotBlank() }?.let {
                    Spacer(Modifier.height(16.dp * escala))
                    Dato("Ubicación", Texto)
                    Dato(it, secundario, Modifier.fillMaxWidth(0.68f))
                }
            }
            Box(Modifier.align(Alignment.TopEnd).padding(top = 5.dp * escala, end = 9.dp * escala)) {
                accion()
            }
            if (disponibilidad != null) {
                banderon(Modifier.align(Alignment.BottomEnd).padding(end = 10.dp * escala)
                    .size(127.dp * escala, 97.dp * escala), disponibilidad)
            }
        }
    }
}

@Composable
private fun Dato(texto: String, color: Color, modifier: Modifier = Modifier) {
    Text(texto, modifier, style = MaterialTheme.typography.bodySmall, color = color,
        maxLines = 1, overflow = TextOverflow.Ellipsis)
}
