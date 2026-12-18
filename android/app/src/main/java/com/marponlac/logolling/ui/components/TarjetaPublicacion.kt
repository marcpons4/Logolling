package com.marponlac.logolling.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.marponlac.logolling.data.model.EstadoDisponibilidad
import com.marponlac.logolling.data.model.Publicacion
import com.marponlac.logolling.ui.theme.Primario
import com.marponlac.logolling.ui.theme.Texto

private val fondoFicha = Brush.verticalGradient(listOf(Primario, Color.Transparent))

/** La lista controla el favorito y la tarjeta muestra el banderón del horario recibido. */
@Composable
fun Mytarjetapubli(
    publicacion: Publicacion,
    favorito: Boolean,
    alCambiarFavorito: () -> Unit,
    modifier: Modifier = Modifier,
    disponibilidad: EstadoDisponibilidad? = null,
    mostrarImagenServicio: Boolean = false,
) {
    Column(modifier) {
        TarjetaServicio(
            publicacion.titulo,
            publicacion.fotoAutor,
            disponibilidad,
            nombre = publicacion.nombreAutor.orEmpty(),
            accion = { Favorito(favorito, alCambiarFavorito) },
        ) { escala ->
            val secundario = Texto.copy(alpha = 0.49f)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Dato(publicacion.descripcion, Texto, Modifier.weight(1f).padding(end = 8.dp))
                publicacion.nombreAutor
                    ?.takeIf { it.isNotBlank() }
                    ?.let { Dato(it, secundario, Modifier.widthIn(max = 130.dp * escala)) }
            }
            CategoriasPublicacion(publicacion, secundario)
            Dato(publicacion.modalidad.etiqueta, secundario, Modifier.fillMaxWidth(0.68f))
            publicacion.ubicacion
                ?.takeIf { it.isNotBlank() }
                ?.let {
                    Spacer(Modifier.height(16.dp * escala))
                    Dato("Ubicación", Texto)
                    Dato(it, secundario, Modifier.fillMaxWidth(0.68f))
                }
        }
        if (mostrarImagenServicio && !publicacion.imagen.isNullOrBlank()) {
            ImagenRemota(
                publicacion.imagen,
                publicacion.titulo,
                Modifier.fillMaxWidth().aspectRatio(405f / 190).clip(RoundedCornerShape(10.dp)),
            )
        }
    }
}

/** Catálogo e historial comparten fondo y cabecera, pero eligen su acción y sus datos. */
@Composable
internal fun TarjetaServicio(
    titulo: String,
    foto: String?,
    disponibilidad: EstadoDisponibilidad? = null,
    nombre: String,
    accion: @Composable () -> Unit,
    contenido: @Composable ColumnScope.(Float) -> Unit,
) {
    // La caja de 407 × 178 incluye el margen transparente del banderón original.
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val escala = maxWidth / 407.dp
        val alto = 178.dp * escala
        val margen = 5.dp * escala
        Box(Modifier.fillMaxWidth().heightIn(min = alto)) {
            Box(
                Modifier.matchParentSize()
                    .padding(horizontal = margen)
                    .padding(bottom = 10.dp * escala)
                    .background(fondoFicha, RoundedCornerShape(22.dp))
            )
            Column(
                Modifier.fillMaxWidth()
                    .padding(
                        start = 14.dp * escala,
                        end = 28.dp * escala,
                        top = 6.dp * escala,
                        bottom = 25.dp * escala,
                    )
            ) {
                AvatarUsuario(nombre, foto, Modifier.size(48.dp * escala))
                Spacer(Modifier.height(7.dp * escala))
                Box(Modifier.padding(end = 42.dp), contentAlignment = Alignment.CenterStart) {
                    Text(
                        titulo,
                        style = MaterialTheme.typography.titleSmall,
                        color = Texto,
                        maxLines = if (foto.isNullOrBlank()) 2 else 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(Modifier.height(5.dp * escala))
                contenido(escala)
            }
            Box(
                Modifier.align(Alignment.TopEnd).padding(top = 5.dp * escala, end = 9.dp * escala)
            ) {
                accion()
            }
            if (disponibilidad != null) {
                // El banderín termina en el mismo borde que el fondo de la tarjeta.
                banderon(
                    Modifier.align(Alignment.BottomEnd)
                        .padding(end = margen)
                        .size(127.dp * escala, 97.dp * escala),
                    disponibilidad,
                )
            }
        }
    }
}

@Composable
internal fun CategoriasPublicacion(publicacion: Publicacion, color: Color = Texto) {
    // Limitamos el ancho para que los nombres puedan saltar de línea a la izquierda del banderín.
    Text(
        publicacion.tiposServicio.joinToString(" · ") { it.nombre },
        Modifier.fillMaxWidth(0.68f),
        style = MaterialTheme.typography.bodySmall,
        color = color,
    )
}

@Composable
private fun Dato(texto: String, color: Color, modifier: Modifier = Modifier) {
    Text(
        texto,
        modifier,
        style = MaterialTheme.typography.bodySmall,
        color = color,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}
