package com.marponlac.logolling.ui.screens.publicaciones

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.marponlac.logolling.R
import com.marponlac.logolling.data.model.Publicacion
import com.marponlac.logolling.ui.components.AlActualizarFranja
import com.marponlac.logolling.ui.components.Mytarjetapubli
import com.marponlac.logolling.viewmodel.CatalogoViewModel
import com.marponlac.logolling.viewmodel.EstadoCatalogo

@Composable
internal fun CabeceraCatalogo(
    volver: () -> Unit,
    titulo: String? = null,
    accion: (@Composable () -> Unit)? = null,
) {
    Box(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
        if (titulo != null) {
            Text(
                titulo,
                Modifier.align(Alignment.Center).padding(horizontal = 48.dp),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.headlineSmall,
            )
        }
        IconButton(onClick = volver, modifier = Modifier.align(Alignment.CenterStart)) {
            Icon(painterResource(R.drawable.ic_volver), "Volver")
        }
        if (accion != null) Box(Modifier.align(Alignment.CenterEnd)) { accion() }
    }
}

@Composable
internal fun ErrorConReintento(mensaje: String, reintentar: () -> Unit) {
    Column(Modifier.padding(horizontal = 16.dp)) {
        Text(mensaje, color = MaterialTheme.colorScheme.error)
        TextButton(onClick = reintentar) { Text("Reintentar") }
    }
}

/** Al aparecer el pie de la lista, se solicita la siguiente página del catálogo. */
@Composable
internal fun ListaCatalogo(
    estado: EstadoCatalogo,
    vm: CatalogoViewModel,
    lista: LazyListState,
    margen: PaddingValues,
    abrirDetalle: ((Long) -> Unit)? = null,
) {
    AlActualizarFranja(vm, vm::actualizarDisponibilidad)
    ListaPublicaciones(
        estado,
        estado.publicaciones,
        vm::alternarFavorito,
        lista,
        margen,
        abrirDetalle,
    ) {
        when {
            estado.cargando -> item { CircularProgressIndicator() }
            estado.error != null ->
                item {
                    ErrorConReintento(estado.error) {
                        when {
                            estado.errorInicialCompartido -> vm.recargar()
                            estado.haySiguiente -> vm.cargarSiguientePagina()
                            else -> vm.cargarPublicaciones()
                        }
                    }
                }
            estado.sinResultados -> item { Text("Sin resultados") }
            estado.haySiguiente ->
                item {
                    LaunchedEffect(estado.pagina) { vm.cargarSiguientePagina() }
                    CircularProgressIndicator()
                }
        }
    }
}

internal fun margenPublicaciones(margen: PaddingValues) =
    PaddingValues(
        start = 16.dp,
        end = 16.dp,
        top = 12.dp,
        bottom = margen.calculateBottomPadding() + 12.dp,
    )

@Composable
internal fun ListaPublicaciones(
    estado: EstadoCatalogo,
    publicaciones: List<Publicacion>,
    alternar: (Publicacion) -> Unit,
    lista: LazyListState,
    margen: PaddingValues,
    abrirDetalle: ((Long) -> Unit)? = null,
    pie: LazyListScope.() -> Unit,
) {
    LazyColumn(
        state = lista,
        modifier = Modifier.fillMaxSize(),
        contentPadding = margenPublicaciones(margen),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        items(publicaciones, key = { it.id }) { publicacion ->
            Mytarjetapubli(
                modifier =
                    if (abrirDetalle != null) Modifier.clickable { abrirDetalle(publicacion.id) }
                    else Modifier,
                mostrarImagenServicio = true,
                publicacion = publicacion,
                favorito = publicacion.id in estado.favoritos,
                alCambiarFavorito = { alternar(publicacion) },
                disponibilidad = estado.disponibilidades[publicacion.id]?.estado,
            )
        }
        pie()
    }
}
