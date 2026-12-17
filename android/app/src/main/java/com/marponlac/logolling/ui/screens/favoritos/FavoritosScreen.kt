package com.marponlac.logolling.ui.screens.favoritos

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.marponlac.logolling.data.model.Publicacion
import com.marponlac.logolling.ui.components.Buscador
import com.marponlac.logolling.ui.screens.publicaciones.CabeceraCatalogo
import com.marponlac.logolling.ui.screens.publicaciones.ListaPublicaciones
import com.marponlac.logolling.viewmodel.EstadoCatalogo

@Composable
fun FavoritosScreen(
    estado: EstadoCatalogo,
    alternar: (Publicacion) -> Unit,
    lista: LazyListState,
    margen: PaddingValues,
    abrirDetalle: ((Long) -> Unit)? = null,
    volver: () -> Unit,
) {
    var texto by rememberSaveable { mutableStateOf("") }
    val consulta = texto.trim()
    val publicaciones =
        estado.favoritos.values.filter {
            it.titulo.contains(consulta, ignoreCase = true) ||
                it.descripcion.contains(consulta, ignoreCase = true)
        }
    Column(Modifier.fillMaxSize()) {
        CabeceraCatalogo(volver, "Favoritos")
        Buscador(texto, { texto = it }, Modifier.padding(16.dp, 8.dp))
        ListaPublicaciones(estado, publicaciones, alternar, lista, margen, abrirDetalle) {
            when {
                estado.favoritos.isEmpty() -> item { Text("Todavía no tienes favoritos") }
                publicaciones.isEmpty() -> item { Text("Sin resultados") }
            }
        }
    }
}
