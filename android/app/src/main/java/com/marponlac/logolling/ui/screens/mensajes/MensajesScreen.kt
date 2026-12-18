package com.marponlac.logolling.ui.screens.mensajes

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import coil3.ImageLoader
import com.marponlac.logolling.data.model.Conversacion
import com.marponlac.logolling.data.remote.api.MensajesApi
import com.marponlac.logolling.data.repository.MensajesRepository
import com.marponlac.logolling.ui.components.fechaLocal
import com.marponlac.logolling.ui.screens.publicaciones.ErrorConReintento
import com.marponlac.logolling.ui.theme.*
import com.marponlac.logolling.viewmodel.MensajesViewModel

/** La pestaña siempre abre la bandeja. Solo una pulsación selecciona un ID de conversación. */
@Composable
fun MensajesScreen(
    modifier: Modifier,
    idUsuario: Long,
    api: MensajesApi,
    imageLoader: ImageLoader,
    inicial: Long? = null,
    abrir: ((String) -> Unit)? = null,
    sesion: com.marponlac.logolling.data.remote.SesionApiLogolling? = null,
) {
    val vm: MensajesViewModel =
        viewModel(
            factory =
                viewModelFactory {
                    initializer { MensajesViewModel(MensajesRepository(api, idUsuario)) }
                }
        )
    val bandeja by vm.bandeja.collectAsStateWithLifecycle()
    val chat by vm.chat.collectAsStateWithLifecycle()
    var mostrarChat by rememberSaveable { mutableStateOf(false) }
    var pendiente by rememberSaveable(inicial) { mutableStateOf(inicial) }
    LaunchedEffect(pendiente, bandeja.conversaciones) {
        bandeja.conversaciones
            .firstOrNull { it.id == pendiente }
            ?.let {
                vm.abrir(it)
                mostrarChat = true
                pendiente = null
            }
    }
    val seleccion = chat.conversacion?.takeIf { mostrarChat }
    val lista = rememberLazyListState()
    var intento by remember { mutableIntStateOf(0) }
    val ciclo = LocalLifecycleOwner.current.lifecycle

    // Solo hay una consulta periódica, para la pantalla que se está viendo.
    LaunchedEffect(ciclo, vm, seleccion?.id, intento) {
        ciclo.repeatOnLifecycle(Lifecycle.State.STARTED) {
            vm.actualizarMientrasVisible(seleccion?.id)
        }
    }

    if (seleccion != null) {
        BackHandler { mostrarChat = false }
        ChatScreen(
            modifier,
            seleccion,
            chat,
            vm,
            imageLoader,
            volver = { mostrarChat = false },
            reintentar = { intento++ },
            perfil = { seleccion.idInterlocutor?.let { abrir?.invoke("perfil/$it") } },
            acuerdo = {
                if (sesion != null) TarjetaAcuerdo(sesion, seleccion) { abrir?.invoke("historial") }
            },
        )
    } else {
        Column(modifier.fillMaxSize()) {
            Text(
                "Mensajes",
                Modifier.padding(20.dp, 16.dp),
                style = MaterialTheme.typography.headlineMedium,
            )
            bandeja.error?.let { ErrorConReintento(it) { intento++ } }
            when {
                bandeja.cargando -> LinearProgressIndicator(Modifier.fillMaxWidth())
                bandeja.conversaciones.isEmpty() && bandeja.error == null ->
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            "Todavía no tienes conversaciones",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                else ->
                    LazyColumn(Modifier.fillMaxSize(), state = lista) {
                        items(bandeja.conversaciones, key = { it.id }) { conversacion ->
                            FilaConversacion(conversacion, imageLoader) {
                                vm.abrir(conversacion)
                                mostrarChat = true
                            }
                        }
                    }
            }
        }
    }
}

@Composable
private fun FilaConversacion(c: Conversacion, imageLoader: ImageLoader, abrir: () -> Unit) {
    Row(
        Modifier.fillMaxWidth()
            .clickable(onClick = abrir)
            .padding(horizontal = 16.dp, vertical = 13.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AvatarChat(c, imageLoader, Modifier.size(56.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                c.nombreCompleto,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            c.titulo?.let {
                Text(
                    listOfNotNull(it, c.estadoAcuerdo?.lowercase()?.replace('_', ' '))
                        .joinToString(" · ")
                )
            }
            Text(
                c.ultimoMensaje ?: "Sin mensajes",
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                color = if (c.sinLeer > 0) Texto else Texto.copy(alpha = .7f),
                style =
                    if (c.sinLeer > 0) MaterialTheme.typography.titleMedium
                    else MaterialTheme.typography.bodyMedium,
            )
        }
        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            c.fecha?.let {
                Text(
                    fechaLocal(it),
                    style = MaterialTheme.typography.bodySmall,
                    color = Texto.copy(alpha = .8f),
                )
            }
            if (c.sinLeer > 0) {
                val aviso =
                    if (c.sinLeer == 1L) "1 mensaje sin leer" else "${c.sinLeer} mensajes sin leer"
                Box(
                    Modifier.background(Acento, CircleShape)
                        .sizeIn(minWidth = 22.dp, minHeight = 22.dp)
                        .semantics { contentDescription = aviso },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        c.sinLeer.toString(),
                        Modifier.padding(horizontal = 5.dp),
                        color = Fondo,
                        style = MaterialTheme.typography.labelMedium,
                    )
                }
            }
        }
    }
}

@Composable
internal fun AvatarChat(c: Conversacion, imageLoader: ImageLoader, modifier: Modifier) {
    com.marponlac.logolling.ui.components.AvatarUsuario(c.nombreCompleto, c.fotoPerfil, modifier, imageLoader)
}
