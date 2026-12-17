package com.marponlac.logolling.ui.screens.historial

import com.marponlac.logolling.ui.screens.publicaciones.CabeceraCatalogo
import com.marponlac.logolling.ui.screens.publicaciones.ErrorConReintento

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.marponlac.logolling.data.model.ServicioCompletado
import com.marponlac.logolling.data.remote.api.HistorialApi
import com.marponlac.logolling.data.repository.HistorialRepository
import com.marponlac.logolling.ui.components.TarjetaHistorial
import com.marponlac.logolling.ui.components.fechaLocal
import com.marponlac.logolling.ui.theme.Fondo
import com.marponlac.logolling.ui.theme.Primario
import com.marponlac.logolling.ui.theme.Texto
import com.marponlac.logolling.viewmodel.FiltroHistorial
import com.marponlac.logolling.viewmodel.HistorialViewModel

/** Al entrar consultamos de nuevo las valoraciones que hayan llegado desde la última visita. */
@Composable
fun HistorialScreen(modifier: Modifier, api: HistorialApi, onVolver: () -> Unit) {
    val vm = viewModel { HistorialViewModel(HistorialRepository(api)) }
    val estado by vm.estado.collectAsStateWithLifecycle()
    LaunchedEffect(vm) { vm.cargar() }
    var idDetalle by rememberSaveable { mutableStateOf<Long?>(null) }

    Column(modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
        CabeceraCatalogo(onVolver, "Historial de servicios")
        Row(Modifier.padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            FiltroHistorial.entries.forEach { filtro ->
                FilterChip(
                    selected = filtro == estado.filtro,
                    onClick = { vm.seleccionar(filtro) },
                    label = { Text(filtro.titulo) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Primario, selectedLabelColor = Texto, labelColor = Texto
                    )
                )
            }
        }
        val visibles = estado.visibles
        when {
            estado.cargando -> CircularProgressIndicator(Modifier.padding(24.dp))
            estado.errorCarga -> ErrorConReintento("No se pudo cargar el historial", vm::cargar)
            visibles.isEmpty() -> Text("No hay servicios en ${estado.filtro.titulo}", Modifier.padding(16.dp))
            else -> key(estado.filtro) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(visibles, key = { it.idServicio }) { servicio ->
                        val id = servicio.idServicio
                        TarjetaHistorial(
                            servicio, id in estado.guardando, estado.pendientes[id],
                            verDetalle = { idDetalle = id },
                            valorar = { vm.valorar(id, it) }
                        )
                    }
                }
            }
        }
        visibles.find { it.idServicio == idDetalle }?.let {
            DetalleHistorial(it) { idDetalle = null }
        }
    }
}

/** El ojo abre la información del servicio completado en modo lectura. */
@Composable
private fun DetalleHistorial(servicio: ServicioCompletado, cerrar: () -> Unit) {
    AlertDialog(
        onDismissRequest = cerrar,
        containerColor = Fondo,
        title = { Text("Detalle del servicio") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(servicio.titulo, style = MaterialTheme.typography.titleLarge)
                Text(servicio.nombreCompleto)
                Text(servicio.categoria)
                Text(fechaLocal(servicio.fechaServicio))
                Text(servicio.descripcion)
                Text(servicio.puntuacion?.let { "Valoración de $it sobre 5" } ?: "Sin valoración")
            }
        },
        confirmButton = { TextButton(onClick = cerrar) { Text("Cerrar") } }
    )
}
