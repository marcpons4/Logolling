package com.marponlac.logolling.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.marponlac.logolling.R
import com.marponlac.logolling.ui.components.Buscador
import com.marponlac.logolling.viewmodel.CatalogoViewModel
import com.marponlac.logolling.viewmodel.EstadoCatalogo

@Composable
fun BuscarScreen(
    estado: EstadoCatalogo,
    vm: CatalogoViewModel,
    lista: LazyListState,
    margen: PaddingValues,
    volver: () -> Unit,
    abrirPublicacion: (Long) -> Unit
) {
    var menuAbierto by remember { mutableStateOf(false) }
    val categoria = estado.categorias.firstOrNull { it.id == estado.categoriaSeleccionada }
    Column(Modifier.fillMaxSize()) {
        CabeceraCatalogo(volver)
        Buscador(estado.textoBusqueda, vm::buscarPublicaciones, Modifier.padding(16.dp, 8.dp))
        FlowRow(
            Modifier.padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box {
                FilterChip(
                    selected = categoria != null,
                    onClick = { menuAbierto = true },
                    label = { Text(categoria?.nombre ?: "Categoría") },
                    trailingIcon = { Icon(painterResource(R.drawable.ic_desplegar), null) }
                )
                DropdownMenu(expanded = menuAbierto, onDismissRequest = { menuAbierto = false }) {
                    DropdownMenuItem(text = { Text("Todas") }, onClick = {
                        vm.seleccionarCategoria(null)
                        menuAbierto = false
                    })
                    estado.categorias.forEach { opcion ->
                        DropdownMenuItem(text = { Text(opcion.nombre) }, onClick = {
                            vm.seleccionarCategoria(opcion.id)
                            menuAbierto = false
                        })
                    }
                }
            }
            FilterChip(
                selected = false,
                onClick = {},
                enabled = false,
                label = { Text("Ubicación no disponible") }
            )
        }
        if (estado.cargandoCategorias) LinearProgressIndicator(Modifier.fillMaxWidth())
        if (!estado.errorInicialCompartido) {
            estado.errorCategorias?.let { ErrorConReintento(it, vm::cargarCategorias) }
        }
        ListaCatalogo(estado, vm, lista, margen, abrirPublicacion)
    }
}
