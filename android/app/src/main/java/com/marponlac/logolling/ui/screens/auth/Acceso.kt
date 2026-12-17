package com.marponlac.logolling.ui.screens.auth

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.marponlac.logolling.ui.theme.*
import com.marponlac.logolling.viewmodel.AccesoViewModel

@Composable
internal fun Acceso() {
    val vm: AccesoViewModel = viewModel()
    val estado by vm.estado.collectAsStateWithLifecycle()
    var registro by rememberSaveable { mutableStateOf(false) }
    fun cambiarFormulario() {
        if (estado.cargando) return
        vm.limpiarError()
        registro = !registro
    }
    BackHandler(registro && !estado.cargando, onBack = ::cambiarFormulario)
    Column(Modifier.fillMaxSize().background(Fondo).safeDrawingPadding().imePadding()) {
        if (estado.cargando) LinearProgressIndicator(Modifier.fillMaxWidth())
        estado.error?.let { Text(it, color = Texto) }
        if (registro) Registro(Modifier, estado.cargando, ::cambiarFormulario, vm::registrar)
        else Login(cargando = estado.cargando, onLogin = vm::entrar, onRegistro = ::cambiarFormulario)
    }
}
