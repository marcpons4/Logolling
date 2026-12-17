package com.marponlac.logolling.ui.screens.perfil

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.marponlac.logolling.data.model.EstadoDisponibilidad
import com.marponlac.logolling.data.remote.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.marponlac.logolling.viewmodel.PerfilViewModel

@Composable
internal fun PantallaPerfil(sesion: SesionApiLogolling) {
    val vm = viewModel { PerfilViewModel(sesion) }
    val estado by vm.estado.collectAsStateWithLifecycle()
    var inicio by remember { mutableIntStateOf(6) }
    Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(16.dp)) {
        sesion.fotoPerfil?.let { AsyncImage(it, "Foto de perfil", Modifier.size(72.dp)) }
        Text(listOfNotNull(sesion.identidad.nombre, sesion.identidad.apellidos).joinToString(" "))
        Text(sesion.identidad.email.orEmpty())
        Button(onClick = SesionLogolling::cerrar) { Text("Cerrar sesión") }
        Text("Disponibilidad semanal")
        estado.error?.let { Text(it); TextButton(onClick = vm::cargar) { Text("Reintentar") } }
        val horas = (inicio..inicio + 2).map { it.toString().padStart(2, '0') + ":00" }
        Row {
            TextButton(enabled = inicio > 0 && !estado.ocupado, onClick = { inicio -= 3 }) { Text("Anterior") }
            TextButton(enabled = inicio < 21 && !estado.ocupado, onClick = { inicio += 3 }) { Text("Siguiente") }
        }
        estado.franjas.let { datos ->
            // Cada casilla representa la misma clave (día y hora) que la fila de MySQL.
            val valores = List(21) { i ->
                datos.find { it.diaSemana == i % 7 + 1 && it.hora.take(5) == horas[i / 7] }?.estado?.ordinal ?: 2
            }
            key(inicio, estado) {
                CalendarioDisponibilidad(modoEdicion = !estado.ocupado && estado.error == null, horarios = horas, disponibilidadInicial = valores) { nuevos ->
                    val i = nuevos.indices.firstOrNull { nuevos[it] != valores[it] } ?: return@CalendarioDisponibilidad
                    vm.guardar(i % 7 + 1, horas[i / 7], EstadoDisponibilidad.entries[nuevos[i]])
                }
            }
        }
    }
}
