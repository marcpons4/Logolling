package com.marponlac.logolling.ui.navigation

import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.rememberViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.marponlac.logolling.data.remote.RetrofitClient
import com.marponlac.logolling.data.remote.SesionLogolling
import com.marponlac.logolling.data.repository.CatalogoRepository
import com.marponlac.logolling.viewmodel.CatalogoViewModel

/** Al cambiar de cuenta se descartan mensajes, borradores y favoritos de la sesión anterior. */
@Composable
fun LogollingConSesion() {
    val sesion by SesionLogolling.sesion.collectAsStateWithLifecycle()
    key(sesion) {
        val propietario = rememberViewModelStoreOwner()
        CompositionLocalProvider(LocalViewModelStoreOwner provides propietario) {
            val catalogo = viewModel {
                CatalogoViewModel(CatalogoRepository(sesion?.catalogo ?: RetrofitClient.catalogo))
            }
            NavegacionLogolling(catalogo, fotoUsuario = sesion?.fotoPerfil, sesion = sesion)
        }
    }
}
