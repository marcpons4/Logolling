package com.marponlac.logolling.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.marponlac.logolling.data.model.EstadoDisponibilidad
import com.marponlac.logolling.data.model.Modalidad
import com.marponlac.logolling.data.model.Publicacion

@Composable
fun Mytarjetapubli(
    publicacion: Publicacion,
    favorito: Boolean,
    alCambiarFavorito: () -> Unit,
    modifier: Modifier = Modifier,
    disponibilidad: EstadoDisponibilidad? = null
) {
    val conImagen = !publicacion.imagen.isNullOrBlank()
    ElevatedCard(
        modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Box {
            Row(Modifier.fillMaxWidth()) {
                if (conImagen) {
                    AsyncImage(
                        publicacion.imagen, publicacion.titulo,
                        Modifier.weight(1f).height(150.dp),
                        contentScale = ContentScale.Crop
                    )
                }
                val inicio = if (!conImagen && disponibilidad != null) 32.dp else 12.dp
                Column(
                    Modifier.weight(2f).padding(start = inicio, top = 12.dp, bottom = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Autor(publicacion)
                    Text(publicacion.titulo, style = MaterialTheme.typography.titleMedium)
                    Text(publicacion.tipoServicio.nombre, color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.labelLarge)
                    Text(publicacion.descripcion, style = MaterialTheme.typography.bodyMedium)
                    val modalidad = when (publicacion.modalidad) {
                        Modalidad.PRESENCIAL -> "Presencial"
                        Modalidad.AMBAS -> "Presencial y online"
                        Modalidad.ONLINE -> "Online"
                    }
                    val ubicacion = publicacion.ubicacion?.takeIf { it.isNotBlank() }
                    Text(listOfNotNull(ubicacion, modalidad).joinToString(" · "),
                        style = MaterialTheme.typography.bodySmall)
                }
                Favorito(favorito, alCambiarFavorito)
            }
            if (disponibilidad != null) {
                val etiqueta = when (disponibilidad) {
                    EstadoDisponibilidad.DISPONIBLE -> "Disponible"
                    EstadoDisponibilidad.PREGUNTAR -> "Preguntar"
                    EstadoDisponibilidad.NO_DISPONIBLE -> "No disponible"
                }
                banderon(Modifier.align(Alignment.TopStart).semantics {
                    contentDescription = etiqueta
                }, disponibilidad)
            }
        }
    }
}

@Composable
private fun Autor(publicacion: Publicacion) {
    val foto = publicacion.fotoAutor?.takeIf { it.isNotBlank() }
    val nombre = publicacion.nombreAutor?.takeIf { it.isNotBlank() }
    if (foto == null && nombre == null) return
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        if (foto != null) {
            AsyncImage(foto, "Foto del autor", Modifier.size(28.dp).clip(CircleShape),
                contentScale = ContentScale.Crop)
        }
        if (nombre != null) Text(nombre, style = MaterialTheme.typography.labelMedium)
    }
}
