package com.marponlac.logolling.ui.screens.buscar

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.marponlac.logolling.R
import com.marponlac.logolling.data.model.EstadoDisponibilidad
import com.marponlac.logolling.ui.components.Buscador
import com.marponlac.logolling.ui.components.banderon
import com.marponlac.logolling.ui.screens.publicaciones.CabeceraCatalogo
import com.marponlac.logolling.ui.screens.publicaciones.ErrorConReintento
import com.marponlac.logolling.ui.screens.publicaciones.ListaCatalogo
import com.marponlac.logolling.viewmodel.CatalogoViewModel
import com.marponlac.logolling.viewmodel.EstadoCatalogo

@Composable
fun BuscarScreen(
    estado: EstadoCatalogo,
    vm: CatalogoViewModel,
    lista: LazyListState,
    margen: PaddingValues,
    abrirDetalle: ((Long) -> Unit)? = null,
    volver: () -> Unit,
) {
    var menuAbierto by remember { mutableStateOf(false) }
    val seleccionadas = estado.categorias.filter { it.id in estado.categoriasBuscar }
    val etiqueta = when (seleccionadas.size) {
        0 -> "Categoría"
        1 -> seleccionadas.single().nombre
        else -> "${seleccionadas.size} categorías"
    }
    Column(Modifier.fillMaxSize()) {
        CabeceraCatalogo(volver) { TextButton(onClick = vm::recargar) { Text("Actualizar") } }
        Buscador(estado.textoBusqueda, vm::buscarPublicaciones, Modifier.padding(16.dp, 8.dp))
        FlowRow(
            Modifier.padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box {
                FilterChip(
                    selected = seleccionadas.isNotEmpty(),
                    onClick = { menuAbierto = true },
                    label = { Text(etiqueta) },
                    trailingIcon = { Icon(painterResource(R.drawable.ic_desplegar), null) },
                )
                DropdownMenu(expanded = menuAbierto, onDismissRequest = { menuAbierto = false }) {
                    DropdownMenuItem(
                        text = { Text("Todas") },
                        onClick = {
                            vm.limpiarCategoriasBuscar()
                            menuAbierto = false
                        },
                    )
                    estado.categorias.forEach { opcion ->
                        DropdownMenuItem(
                            text = { Text(opcion.nombre) },
                            leadingIcon = {
                                Checkbox(opcion.id in estado.categoriasBuscar, onCheckedChange = null)
                            },
                            onClick = { vm.alternarCategoriaBuscar(opcion.id) },
                        )
                    }
                    DropdownMenuItem(
                        text = { Text("Listo") },
                        onClick = { menuAbierto = false },
                    )
                }
            }
            var horariosAbiertos by remember { mutableStateOf(false) }
            Box {
                FilterChip(
                    selected = estado.disponibilidad != null,
                    onClick = { horariosAbiertos = true },
                    label = {
                        Text(estado.disponibilidad?.etiqueta ?: "Todas las disponibilidades")
                    },
                )
                DropdownMenu(horariosAbiertos, { horariosAbiertos = false }) {
                    (listOf(null) + EstadoDisponibilidad.entries).forEach { opcion ->
                        DropdownMenuItem(
                            text = { Text(opcion?.etiqueta ?: "Todas las disponibilidades") },
                            leadingIcon = { opcion?.let { banderon(Modifier.size(20.dp), it) } },
                            onClick = {
                                vm.cambiarDisponibilidad(opcion)
                                horariosAbiertos = false
                            },
                        )
                    }
                }
            }
            TextButton(onClick = vm::restablecerFiltros) { Text("Restablecer") }
        }
        OutlinedTextField(
            estado.ubicacion,
            vm::cambiarUbicacion,
            Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            label = { Text("Ubicación") },
            singleLine = true,
        )
        if (estado.cargandoCategorias) LinearProgressIndicator(Modifier.fillMaxWidth())
        if (!estado.errorInicialCompartido) {
            estado.errorCategorias?.let { ErrorConReintento(it, vm::cargarCategorias) }
        }
        ListaCatalogo(estado, vm, lista, margen, abrirDetalle)
    }
}
