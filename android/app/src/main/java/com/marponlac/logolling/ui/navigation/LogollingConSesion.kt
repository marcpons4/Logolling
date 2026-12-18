package com.marponlac.logolling.ui.navigation

import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import com.marponlac.logolling.ui.components.LocalImagenesSesion
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.rememberViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.marponlac.logolling.data.repository.FavoritosRepository
import com.marponlac.logolling.ui.screens.auth.Acceso
import com.marponlac.logolling.data.remote.SesionLogolling
import com.marponlac.logolling.data.repository.CatalogoRepository
import com.marponlac.logolling.viewmodel.CatalogoViewModel

/** Al cambiar de cuenta se descartan mensajes, borradores y favoritos de la sesión anterior. */
@Composable
fun LogollingConSesion() {
    val sesion by SesionLogolling.sesion.collectAsStateWithLifecycle()
    val cuenta = sesion ?: run {
        Acceso()
        return
    }
    key(cuenta) {
        val propietario = rememberViewModelStoreOwner()
        val contexto = LocalContext.current
        val imagenes = remember(cuenta, contexto) { cuenta.imagenes(contexto) }
        DisposableEffect(imagenes) { onDispose { imagenes.shutdown() } }
        CompositionLocalProvider(
            LocalViewModelStoreOwner provides propietario,
            LocalImagenesSesion provides imagenes,
        ) {
            val catalogo = viewModel {
                val repositorio = CatalogoRepository(cuenta.catalogo)
                CatalogoViewModel(repositorio, FavoritosRepository(cuenta, repositorio))
            }
            val foto by cuenta.fotoPerfil.collectAsStateWithLifecycle()
            NavegacionLogolling(catalogo, fotoUsuario = foto, sesion = cuenta)
        }
    }
}
