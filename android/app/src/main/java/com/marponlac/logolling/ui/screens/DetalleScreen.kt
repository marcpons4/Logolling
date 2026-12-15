package com.marponlac.logolling.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.marponlac.logolling.R
import com.marponlac.logolling.data.model.Disponibilidad
import com.marponlac.logolling.data.model.EstadoDisponibilidad
import com.marponlac.logolling.ui.components.etiqueta
import com.marponlac.logolling.data.model.Publicacion
import com.marponlac.logolling.ui.theme.*

internal val tituloServicio = TextStyle(
    fontFamily = Inter, fontSize = 32.sp, textAlign = TextAlign.Center, color = Texto
)

internal val fotoServicio = Modifier.fillMaxWidth().aspectRatio(405f / 190).clip(RoundedCornerShape(10.dp))

@Composable
fun DetalleScreen(
    publicacion: Publicacion,
    margen: PaddingValues,
    disponibilidad: Disponibilidad? = null,
    volver: () -> Unit
) {
    FichaServicio(margen, volver, publicacion.nombreAutor, publicacion.fotoAutor) {
        Text(publicacion.titulo, Modifier.fillMaxWidth(), style = tituloServicio)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(8.dp)) {
            EtiquetaServicio(publicacion.tipoServicio.nombre)
            EtiquetaServicio(publicacion.modalidad.etiqueta)
            publicacion.ubicacion?.takeIf { it.isNotBlank() }?.let { EtiquetaServicio(it) }
        }
        if (!publicacion.imagen.isNullOrBlank()) {
            AsyncImage(publicacion.imagen, "Imagen del servicio", fotoServicio, contentScale = ContentScale.Crop)
        }
        Text(publicacion.descripcion, Modifier.fillMaxWidth())
        // El endpoint actual solo proporciona la franja en curso. El resto queda sin datos.
        val horaActual = disponibilidad?.hora?.substringBefore(':')?.toIntOrNull()
        CalendarioSemanal(horaActual, estado = { dia, hora ->
            disponibilidad?.takeIf { it.diaSemana == dia && hora == horaActual }?.estado
        })
        AvisoFicha(
            if (disponibilidad == null) "Horario semanal sin datos"
            else "Solo se conoce la franja actual · ${disponibilidad.zonaHoraria}"
        )
        AccionPendiente("Contactar")
        AvisoFicha("Contacto pendiente de la integración con Mensajes")
    }
}

@Composable
internal fun FichaServicio(
    margen: PaddingValues,
    volver: () -> Unit,
    autor: String? = null,
    foto: String? = null,
    contenido: @Composable ColumnScope.() -> Unit
) {
    ProvideTextStyle(TextStyle(fontFamily = Inter, fontSize = 16.sp, color = Texto)) {
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState())
                .padding(start = 17.dp, end = 17.dp, top = 8.dp, bottom = margen.calculateBottomPadding() + 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IconButton(onClick = volver) { Icon(painterResource(R.drawable.ic_volver), "Volver", tint = Texto) }
                if (!foto.isNullOrBlank()) {
                    AsyncImage(foto, "Foto del autor", Modifier.size(46.dp).clip(CircleShape),
                        contentScale = ContentScale.Crop)
                }
                if (!autor.isNullOrBlank()) Text(autor)
            }
            contenido()
        }
    }
}

@Composable
internal fun EtiquetaServicio(texto: String, modifier: Modifier = Modifier, desplegable: Boolean = false) {
    Row(
        modifier.background(MoradoEtiqueta, RoundedCornerShape(10.dp))
            .padding(horizontal = 12.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(texto, fontSize = 16.sp)
        if (desplegable) Icon(painterResource(R.drawable.ic_desplegar), null, tint = Texto)
    }
}

@Composable
internal fun AvisoFicha(texto: String) {
    Text(texto, textAlign = TextAlign.Center, color = Texto.copy(alpha = 0.75f), fontSize = 13.sp)
}

@Composable
internal fun AccionPendiente(texto: String, modifier: Modifier = Modifier) {
    Text(texto, modifier.semantics { role = Role.Button; disabled() }
        .background(Primario.copy(alpha = 0.55f), CircleShape)
        .padding(horizontal = 30.dp, vertical = 13.dp), textAlign = TextAlign.Center)
}

private val dias = listOf("L", "M", "X", "J", "V", "S", "D")

@Composable
internal fun CalendarioSemanal(
    horaActual: Int? = null,
    estado: (dia: Int, hora: Int) -> EstadoDisponibilidad?,
    alPulsar: ((dia: Int, hora: Int) -> Unit)? = null
) {
    val lista = rememberLazyListState(firstVisibleItemIndex = horaActual ?: 8)
    LaunchedEffect(horaActual) { horaActual?.let { lista.scrollToItem(it) } }
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp))) {
        Row(Modifier.background(MoradoEtiqueta).padding(vertical = 7.dp)) {
            Spacer(Modifier.width(54.dp))
            dias.forEach { Text(it, Modifier.weight(1f), textAlign = TextAlign.Center) }
        }
        LazyColumn(Modifier.height(160.dp), state = lista) {
            items(24) { hora ->
                val inicio = hora.toString().padStart(2, '0') + ":00"
                Row(Modifier.height(40.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(inicio, Modifier.width(54.dp), fontSize = 13.sp, textAlign = TextAlign.Center)
                    for (dia in 1..7) {
                        val valor = estado(dia, hora)
                        val (simbolo, color) = when (valor) {
                            EstadoDisponibilidad.DISPONIBLE -> "✓" to Secundario
                            EstadoDisponibilidad.PREGUNTAR -> "?" to Acento
                            EstadoDisponibilidad.NO_DISPONIBLE -> "×" to Color(0xFFB5201D)
                            null -> "" to Texto.copy(alpha = 0.08f)
                        }
                        val pulsar = if (alPulsar == null) Modifier else Modifier.clickable { alPulsar(dia, hora) }
                        Box(Modifier.weight(1f).fillMaxHeight().padding(1.dp).background(color)
                            .semantics {
                                contentDescription = "${dias[dia - 1]} $inicio"
                                stateDescription = when (valor) {
                                    EstadoDisponibilidad.DISPONIBLE -> "Disponible"
                                    EstadoDisponibilidad.PREGUNTAR -> "Preguntar"
                                    EstadoDisponibilidad.NO_DISPONIBLE -> "No disponible"
                                    null -> "Sin datos"
                                }
                            }.then(pulsar), contentAlignment = Alignment.Center) {
                            Text(simbolo, color = if (color == Acento) Fondo else Texto)
                        }
                    }
                }
            }
        }
    }
}
