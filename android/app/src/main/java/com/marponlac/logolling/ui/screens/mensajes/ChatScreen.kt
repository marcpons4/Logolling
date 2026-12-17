package com.marponlac.logolling.ui.screens.mensajes

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.ImageLoader
import com.marponlac.logolling.BuildConfig
import com.marponlac.logolling.R
import com.marponlac.logolling.data.model.Conversacion
import com.marponlac.logolling.data.model.Mensaje
import com.marponlac.logolling.ui.components.EditorMensaje
import com.marponlac.logolling.ui.components.ImagenMensaje
import com.marponlac.logolling.ui.components.fechaLocal
import com.marponlac.logolling.ui.screens.publicaciones.ErrorConReintento
import com.marponlac.logolling.ui.theme.*
import com.marponlac.logolling.viewmodel.EstadoChat
import com.marponlac.logolling.viewmodel.MensajesViewModel
import kotlinx.coroutines.launch

/** La barra de navegación pertenece al Scaffold común y se mantiene también en el chat. */
@Composable
internal fun ChatScreen(
    modifier: Modifier,
    conversacion: Conversacion,
    estado: EstadoChat,
    vm: MensajesViewModel,
    imageLoader: ImageLoader,
    volver: () -> Unit,
    reintentar: () -> Unit,
    perfil: (() -> Unit)? = null,
    acuerdo: @Composable () -> Unit = {},
) {
    Column(modifier.fillMaxSize().imePadding()) {
        Row(
            Modifier.fillMaxWidth().padding(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            IconButton(onClick = volver) {
                Icon(painterResource(R.drawable.ic_volver), "Volver a mensajes")
            }
            AvatarChat(
                conversacion,
                imageLoader,
                Modifier.size(44.dp)
                    .then(if (perfil != null) Modifier.clickable(onClick = perfil) else Modifier),
            )
            Text(
                conversacion.nombreCompleto,
                style = MaterialTheme.typography.titleLarge,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        // Reservamos espacio al editor aunque el teclado reduzca la altura del chat.
        BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
            Column {
                Column(
                    Modifier.heightIn(max = this@BoxWithConstraints.maxHeight * .52f)
                        .verticalScroll(rememberScrollState())
                ) {
                    acuerdo()
                }
                if (estado.cargando) LinearProgressIndicator(Modifier.fillMaxWidth())
                estado.error?.let { ErrorConReintento(it, reintentar) }

                val lista = rememberLazyListState()
                val scope = rememberCoroutineScope()
                val ultimo = estado.mensajes.firstOrNull()
                // Guardamos la posición antes de que LazyColumn recoloque las filas por su ID.
                // Si el usuario está leyendo el historial, un mensaje entrante no le mueve la
                // lista.
                val estabaAlFinal = remember(ultimo?.id) { !lista.canScrollBackward }
                LaunchedEffect(ultimo?.id) {
                    if (ultimo != null && (ultimo.propio || estabaAlFinal)) lista.scrollToItem(0)
                }
                Box(Modifier.weight(1f).fillMaxWidth()) {
                    if (ultimo == null && !estado.cargando && estado.error == null) {
                        Text(
                            "Escribe el primer mensaje",
                            Modifier.align(Alignment.Center),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                    LazyColumn(
                        Modifier.fillMaxSize(),
                        state = lista,
                        reverseLayout = true,
                        contentPadding = PaddingValues(14.dp, 8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.Bottom),
                    ) {
                        items(estado.mensajes, key = { it.id }) { mensaje ->
                            Burbuja(mensaje, imageLoader)
                        }
                        if (estado.hayAnteriores)
                            item {
                                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                                    when {
                                        estado.cargandoAnteriores -> CircularProgressIndicator()
                                        estado.errorAnteriores != null ->
                                            ErrorConReintento(
                                                estado.errorAnteriores,
                                                vm::anteriores,
                                            )
                                        else ->
                                            TextButton(onClick = vm::anteriores) {
                                                Text("Mensajes anteriores", color = Texto)
                                            }
                                    }
                                }
                            }
                    }
                    if (lista.canScrollBackward) {
                        IconButton(
                            onClick = { scope.launch { lista.animateScrollToItem(0) } },
                            modifier =
                                Modifier.align(Alignment.BottomEnd)
                                    .padding(10.dp)
                                    .background(Primario, CircleShape),
                        ) {
                            Icon(
                                painterResource(R.drawable.ic_volver),
                                "Ir al último mensaje",
                                Modifier.rotate(-90f),
                            )
                        }
                    }
                }
            }
        }
        estado.errorEnvio?.let { ErrorConReintento(it, vm::enviar) }
        EditorMensaje(
            estado,
            vm::escribir,
            vm::seleccionarImagen,
            vm::cancelarImagen,
            vm::enviar,
            imageLoader,
        )
    }
}

@Composable
private fun Burbuja(mensaje: Mensaje, imageLoader: ImageLoader) {
    val lado = if (mensaje.propio) Alignment.CenterEnd else Alignment.CenterStart
    val forma =
        if (mensaje.propio) RoundedCornerShape(18.dp, 18.dp, 4.dp, 18.dp)
        else RoundedCornerShape(18.dp, 18.dp, 18.dp, 4.dp)
    BoxWithConstraints(Modifier.fillMaxWidth(), contentAlignment = lado) {
        val autor = if (mensaje.propio) "Mensaje enviado" else "Mensaje recibido"
        Column(
            Modifier.widthIn(max = maxWidth * .82f)
                .background(Secundario, forma)
                .semantics { contentDescription = autor }
                .padding(horizontal = 13.dp, vertical = 8.dp)
        ) {
            mensaje.imagen?.let { ImagenMensaje(BuildConfig.API_URL + it, imageLoader) }
            if (mensaje.contenido.isNotBlank())
                Text(mensaje.contenido, style = MaterialTheme.typography.bodyMedium)
            Text(
                fechaLocal(mensaje.fecha),
                Modifier.align(Alignment.End).padding(top = 3.dp),
                style = MaterialTheme.typography.bodySmall,
                color = Texto.copy(alpha = .85f),
            )
        }
    }
}
