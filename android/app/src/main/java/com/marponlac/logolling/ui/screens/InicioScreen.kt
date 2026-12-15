package com.marponlac.logolling.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.marponlac.logolling.R
import com.marponlac.logolling.data.model.Publicacion
import com.marponlac.logolling.ui.components.Mytarjetapubli
import com.marponlac.logolling.ui.components.TarjetaCategoria
import com.marponlac.logolling.viewmodel.CatalogoViewModel
import com.marponlac.logolling.viewmodel.EstadoCatalogo

@Composable
fun InicioScreen(
    estado: EstadoCatalogo, vm: CatalogoViewModel, lista: LazyListState,
    categorias: LazyListState, margen: PaddingValues, fotoUsuario: String? = null,
    abrirPerfil: () -> Unit
) {
    Catalogo(estado, vm, lista, categorias, margen) {
        IconButton(onClick = abrirPerfil) {
            if (fotoUsuario.isNullOrBlank()) {
                Icon(painterResource(R.drawable.ic_usuario), "Abrir perfil")
            } else {
                AsyncImage(fotoUsuario, "Abrir perfil", Modifier.size(40.dp).clip(CircleShape),
                    contentScale = ContentScale.Crop)
            }
        }
    }
}

@Composable
fun BuscarScreen(
    estado: EstadoCatalogo, vm: CatalogoViewModel, lista: LazyListState,
    categorias: LazyListState, margen: PaddingValues
) {
    Catalogo(estado, vm, lista, categorias, margen)
}

@Composable
private fun Catalogo(
    estado: EstadoCatalogo, vm: CatalogoViewModel, lista: LazyListState,
    categorias: LazyListState, margen: PaddingValues, perfil: (@Composable () -> Unit)? = null
) {
    val foco = remember { FocusRequester() }
    if (perfil == null) LaunchedEffect(Unit) { foco.requestFocus() }
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.padding(16.dp, 8.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            perfil?.invoke()
            OutlinedTextField(
                value = estado.textoBusqueda,
                onValueChange = { if (it.length <= 200) vm.buscarPublicaciones(it) },
                modifier = Modifier.weight(1f).focusRequester(foco),
                singleLine = true,
                shape = CircleShape,
                placeholder = { Text("Buscar publicaciones") },
                leadingIcon = { Icon(painterResource(R.drawable.ic_buscar), null) }
            )
        }
        LazyRow(state = categorias, contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                TarjetaCategoria("Todas", estado.categoriaSeleccionada == null) {
                    vm.seleccionarCategoria(null)
                }
            }
            items(estado.categorias, key = { it.id }) { categoria ->
                TarjetaCategoria(categoria.nombre, categoria.id == estado.categoriaSeleccionada) {
                    vm.seleccionarCategoria(categoria.id)
                }
            }
        }
        if (estado.cargandoCategorias) LinearProgressIndicator(Modifier.fillMaxWidth())
        estado.errorCategorias?.let { ErrorConReintento(it, vm::cargarCategorias) }
        ListaPublicaciones(estado, estado.publicaciones, vm::alternarFavorito, lista, margen) {
            when {
                estado.cargando -> item { CircularProgressIndicator() }
                estado.error != null -> item {
                    ErrorConReintento(estado.error) {
                        if (estado.haySiguiente) vm.cargarSiguientePagina() else vm.cargarPublicaciones()
                    }
                }
                estado.sinResultados -> item { Text("Sin resultados") }
                estado.haySiguiente -> item {
                    LaunchedEffect(estado.pagina) { vm.cargarSiguientePagina() }
                    CircularProgressIndicator()
                }
            }
        }
    }
}

@Composable
private fun ErrorConReintento(mensaje: String, reintentar: () -> Unit) {
    Column(Modifier.padding(horizontal = 16.dp)) {
        Text(mensaje, color = MaterialTheme.colorScheme.error)
        TextButton(onClick = reintentar) { Text("Reintentar") }
    }
}

@Composable
fun FavoritosScreen(
    estado: EstadoCatalogo, alternar: (Publicacion) -> Unit,
    lista: LazyListState, margen: PaddingValues
) {
    Column {
        Text("Favoritos", Modifier.padding(16.dp), style = MaterialTheme.typography.headlineSmall)
        ListaPublicaciones(estado, estado.favoritos.values.toList(), alternar, lista, margen) {
            if (estado.favoritos.isEmpty()) item { Text("Todavía no tienes favoritos") }
        }
    }
}

@Composable
private fun ListaPublicaciones(
    estado: EstadoCatalogo, publicaciones: List<Publicacion>, alternar: (Publicacion) -> Unit,
    lista: LazyListState, margen: PaddingValues, pie: LazyListScope.() -> Unit
) {
    LazyColumn(
        state = lista,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp,
            bottom = margen.calculateBottomPadding() + 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        items(publicaciones, key = { it.id }) { publicacion ->
            Mytarjetapubli(
                publicacion = publicacion,
                favorito = publicacion.id in estado.favoritos,
                alCambiarFavorito = { alternar(publicacion) },
                disponibilidad = estado.disponibilidades[publicacion.id]?.estado
            )
        }
        pie()
    }
}
