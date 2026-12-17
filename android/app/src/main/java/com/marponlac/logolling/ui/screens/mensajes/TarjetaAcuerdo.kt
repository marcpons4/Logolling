package com.marponlac.logolling.ui.screens.mensajes

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.*
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.marponlac.logolling.data.model.Conversacion
import com.marponlac.logolling.data.remote.SesionApiLogolling
import com.marponlac.logolling.ui.components.*
import kotlinx.coroutines.*

@Composable
internal fun TarjetaAcuerdo(sesion: SesionApiLogolling, chat: Conversacion, historial: () -> Unit) {
    val vm =
        androidx.lifecycle.viewmodel.compose.viewModel(key = "acuerdo/${chat.id}") {
            com.marponlac.logolling.viewmodel.AcuerdoViewModel(sesion.intercambio, chat.id)
        }
    val estado by vm.estado.collectAsStateWithLifecycle()
    var intento by remember { mutableIntStateOf(0) }
    val ciclo = LocalLifecycleOwner.current.lifecycle
    LaunchedEffect(vm, ciclo, intento) {
        ciclo.repeatOnLifecycle(Lifecycle.State.STARTED) { vm.mientrasVisible() }
    }
    if (estado.cargando) LinearProgressIndicator()
    estado.error?.let { TextButton(onClick = { intento++ }) { Text("$it Reintentar") } }
    val ocupado = estado.guardando
    estado.acuerdo?.let { a ->
        val solicitante = sesion.idUsuario == a.idSolicitante
        val propio = if (solicitante) a.finSolicitante else a.finPrestador
        Card(Modifier.fillMaxWidth().padding(horizontal = 12.dp)) {
            Column(Modifier.padding(10.dp)) {
                Text(chat.titulo.orEmpty(), style = MaterialTheme.typography.titleMedium)
                when (a.estado) {
                    "PENDIENTE",
                    "ACEPTADO" -> {
                        Text(
                            if (a.estado == "PENDIENTE")
                                if (solicitante) "Solicitud enviada. Esperando respuesta."
                                else "${chat.nombreCompleto} solicita tu servicio."
                            else if (solicitante) "Solicitud aceptada. ¿Confirmas el acuerdo?"
                            else "Esperando confirmación del solicitante."
                        )
                        Row {
                            TextButton(
                                enabled = !ocupado,
                                onClick = {
                                    vm.cambiar(if (solicitante) "CANCELADO" else "RECHAZADO")
                                },
                            ) {
                                Text(if (solicitante) "Cancelar" else "Denegar")
                            }
                            if (!solicitante && a.estado == "PENDIENTE")
                                Button(enabled = !ocupado, onClick = { vm.cambiar("ACEPTADO") }) {
                                    Text("Aceptar")
                                }
                            if (solicitante && a.estado == "ACEPTADO")
                                Button(enabled = !ocupado, onClick = { vm.cambiar("EN_CURSO") }) {
                                    Text("Confirmar")
                                }
                        }
                    }
                    "EN_CURSO" -> {
                        Text("Servicio en curso")
                        Text("Tu confirmación " + if (propio) "✓" else "☐")
                        Text(
                            "Confirmación de ${chat.nombreCompleto} " +
                                if (if (solicitante) a.finPrestador else a.finSolicitante) "✓"
                                else "☐"
                        )
                        Button(
                            enabled = !ocupado && !propio,
                            onClick = { vm.cambiar("COMPLETADO") },
                        ) {
                            Text(
                                if (propio) "Esperando a la otra persona"
                                else "Confirmar finalización"
                            )
                        }
                    }
                    "COMPLETADO" -> {
                        Text("Servicio completado ✓")
                        TextButton(onClick = historial) { Text("Ver historial") }
                    }
                    else -> Text("Solicitud " + a.estado.lowercase())
                }
            }
        }
    }
}
