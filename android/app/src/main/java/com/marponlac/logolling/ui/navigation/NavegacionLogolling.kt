package com.marponlac.logolling.ui.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.marponlac.logolling.R
import com.marponlac.logolling.ui.components.NavigationBarLogolling
import com.marponlac.logolling.ui.screens.*
import com.marponlac.logolling.viewmodel.CatalogoViewModel

enum class Destino(val nombre: String, val icono: Int) {
    INICIO("Inicio", R.drawable.ic_inicio),
    BUSCAR("Buscar", R.drawable.ic_buscar),
    MENSAJES("Mensajes", R.drawable.ic_mensajes),
    FAVORITO("Favorito", R.drawable.ic_favorito),
    USUARIO("Usuario", R.drawable.ic_usuario)
}

@Composable
fun NavegacionLogolling(vm: CatalogoViewModel = viewModel(factory = CatalogoViewModel.Factory)) {
    val estado by vm.estado.collectAsStateWithLifecycle()
    var actual by rememberSaveable { mutableStateOf(Destino.INICIO) }
    val foco = LocalFocusManager.current
    val lista = rememberLazyListState()
    val categorias = rememberLazyListState()
    val favoritos = rememberLazyListState()

    fun navegar(destino: Destino) {
        foco.clearFocus()
        actual = destino
    }

    BackHandler(actual != Destino.INICIO) { navegar(Destino.INICIO) }
    Scaffold(
        modifier = Modifier.safeDrawingPadding(),
        contentWindowInsets = WindowInsets(0),
        bottomBar = { NavigationBarLogolling(actual, ::navegar) }
    ) { margen ->
        when (actual) {
            Destino.INICIO -> InicioScreen(estado, vm, lista, categorias, margen) {
                navegar(Destino.USUARIO)
            }
            Destino.BUSCAR -> BuscarScreen(estado, vm, lista, categorias, margen)
            Destino.MENSAJES -> MensajesScreen(Modifier.padding(margen))
            Destino.FAVORITO -> FavoritosScreen(estado, vm::alternarFavorito, favoritos, margen)
            Destino.USUARIO -> UsuarioScreen(Modifier.padding(margen))
        }
    }
}
