package com.marponlac.logolling.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.marponlac.logolling.R
import com.marponlac.logolling.data.model.ServicioCompletado
import com.marponlac.logolling.data.remote.urlFotoPerfil
import com.marponlac.logolling.ui.theme.Acento
import com.marponlac.logolling.ui.theme.Texto

@Composable
internal fun TarjetaHistorial(
    servicio: ServicioCompletado,
    guardando: Boolean,
    pendiente: Int?,
    verDetalle: () -> Unit,
    valorar: (Int) -> Unit,
) {
    TarjetaServicio(
        nombre = servicio.nombreCompleto,
        titulo = servicio.titulo,
        foto = urlFotoPerfil(servicio.fotoPerfil),
        accion = {
            IconButton(onClick = verDetalle) {
                Icon(
                    painterResource(R.drawable.ic_ojo_historial),
                    "Ver detalle de ${servicio.titulo}",
                    tint = Texto,
                )
            }
        },
    ) {
        Text(servicio.nombreCompleto, style = MaterialTheme.typography.titleMedium)
        Text(servicio.categoria, style = MaterialTheme.typography.bodyMedium)
        Text(fechaLocal(servicio.fechaServicio), style = MaterialTheme.typography.labelMedium)
        Estrellas(servicio.puntuacion, if (servicio.puedeValorar && !guardando) valorar else null)
        if (guardando) LinearProgressIndicator(Modifier.fillMaxWidth())
        if (pendiente != null) {
            Text("No se pudo guardar la valoración", color = MaterialTheme.colorScheme.error)
            TextButton(onClick = { valorar(pendiente) }) { Text("Reintentar", color = Texto) }
        }
    }
}

/** En Prestados o tras guardar se dibujan las mismas cinco estrellas sin acciones de pulsación. */
@Composable
private fun Estrellas(puntuacion: Int?, valorar: ((Int) -> Unit)?) {
    Row(Modifier.widthIn(max = 240.dp).fillMaxWidth()) {
        for (puntos in 1..5) {
            val color = if (puntos <= (puntuacion ?: 0)) Acento else Texto.copy(alpha = 0.55f)
            if (valorar != null) {
                IconButton(onClick = { valorar(puntos) }, modifier = Modifier.weight(1f)) {
                    Icon(
                        painterResource(R.drawable.ic_estrella_historial),
                        "Valorar con $puntos de 5",
                        tint = color,
                    )
                }
            } else {
                val etiqueta =
                    if (puntos == 1) {
                        puntuacion?.let { "Valoración de $it sobre 5" } ?: "Sin valoración"
                    } else null
                Box(Modifier.weight(1f).height(48.dp), contentAlignment = Alignment.Center) {
                    Icon(painterResource(R.drawable.ic_estrella_historial), etiqueta, tint = color)
                }
            }
        }
    }
}
