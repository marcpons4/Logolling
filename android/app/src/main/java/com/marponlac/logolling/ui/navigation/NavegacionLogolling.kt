package com.marponlac.logolling.ui.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.unit.dp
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

/** Mensajes y perfil reciben las pantallas del equipo al integrar la navegación. */
@Composable
fun NavegacionLogolling(
    vm: CatalogoViewModel = viewModel(factory = CatalogoViewModel.Factory),
    fotoUsuario: String? = null,
    mensajes: @Composable (Modifier) -> Unit = {},
    perfil: @Composable (Modifier) -> Unit = {}
) {
    val estado by vm.estado.collectAsStateWithLifecycle()
    var actual by rememberSaveable { mutableStateOf(Destino.INICIO) }
    val foco = LocalFocusManager.current
    val listaInicio = rememberLazyListState()
    val categorias = rememberLazyListState()
    val listaBuscar = rememberLazyListState()
    val favoritos = rememberLazyListState()
    val estadosPantalla = rememberSaveableStateHolder()

    fun navegar(destino: Destino) {
        foco.clearFocus()
        actual = destino
    }

    fun volver() {
        navegar(Destino.INICIO)
    }

    // El ViewModel comparte los favoritos, pero aplica los filtros de la pestaña visible.
    LaunchedEffect(actual) {
        if (actual == Destino.INICIO || actual == Destino.BUSCAR) vm.mostrarBuscar(actual == Destino.BUSCAR)
    }
    BackHandler(actual != Destino.INICIO, onBack = ::volver)

    Scaffold(
        modifier = Modifier.safeDrawingPadding(),
        contentWindowInsets = WindowInsets(0),
        bottomBar = {
            NavigationBarLogolling(actual, ::navegar, Modifier.padding(bottom = 8.dp))
        }
    ) { margen ->
        when (actual) {
            Destino.INICIO -> InicioScreen(
                estado, vm, listaInicio, categorias, margen, fotoUsuario,
                abrirPerfil = { navegar(Destino.USUARIO) },
            )
            Destino.BUSCAR -> BuscarScreen(estado, vm, listaBuscar, margen, ::volver)
            Destino.MENSAJES -> mensajes(Modifier.padding(margen))
            Destino.FAVORITO -> estadosPantalla.SaveableStateProvider(Destino.FAVORITO.name) {
                FavoritosScreen(estado, vm::alternarFavorito, favoritos, margen, ::volver)
            }
            Destino.USUARIO -> perfil(Modifier.padding(margen))
        }
    }
}
