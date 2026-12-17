package com.marponlac.logolling.ui.screens.inicio

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.marponlac.logolling.R
import com.marponlac.logolling.ui.components.Buscador
import com.marponlac.logolling.ui.components.TarjetaCategoria
import com.marponlac.logolling.ui.screens.publicaciones.ErrorConReintento
import com.marponlac.logolling.ui.screens.publicaciones.ListaCatalogo
import com.marponlac.logolling.viewmodel.CatalogoViewModel
import com.marponlac.logolling.viewmodel.EstadoCatalogo

@Composable
fun InicioScreen(
    estado: EstadoCatalogo,
    vm: CatalogoViewModel,
    lista: LazyListState,
    categorias: LazyListState,
    margen: PaddingValues,
    fotoUsuario: String?,
    nombreUsuario: String? = null,
    abrirDetalle: ((Long) -> Unit)? = null,
    abrirPerfil: () -> Unit,
) {
    Column(Modifier.fillMaxSize()) {
        IconButton(
            onClick = abrirPerfil,
            modifier = Modifier.align(Alignment.End).padding(end = 16.dp, top = 8.dp),
        ) {
            val icono = painterResource(R.drawable.ic_usuario)
            if (!nombreUsuario.isNullOrBlank())
                com.marponlac.logolling.ui.components.AvatarUsuario(
                    nombreUsuario,
                    fotoUsuario,
                    Modifier.size(42.dp).semantics { contentDescription = "Abrir perfil" },
                )
            else if (fotoUsuario.isNullOrBlank()) {
                Icon(icono, "Abrir perfil")
            } else {
                AsyncImage(
                    fotoUsuario,
                    "Abrir perfil",
                    Modifier.size(42.dp).clip(CircleShape),
                    error = icono,
                    placeholder = icono,
                    contentScale = ContentScale.Crop,
                )
            }
        }
        Buscador(estado.textoBusqueda, vm::buscarPublicaciones, Modifier.padding(16.dp, 8.dp))
        LazyRow(
            state = categorias,
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(estado.categorias, key = { it.id }) { categoria ->
                TarjetaCategoria(categoria, categoria.id in estado.categoriasInicio) {
                    vm.alternarCategoria(categoria.id)
                }
            }
        }
        if (estado.cargandoCategorias) LinearProgressIndicator(Modifier.fillMaxWidth())
        if (!estado.errorInicialCompartido) {
            estado.errorCategorias?.let { ErrorConReintento(it, vm::cargarCategorias) }
        }
        ListaCatalogo(estado, vm, lista, margen, abrirDetalle)
    }
}
