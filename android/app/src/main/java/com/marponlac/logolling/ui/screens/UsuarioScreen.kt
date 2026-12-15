package com.marponlac.logolling.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.activity.compose.BackHandler
import com.marponlac.logolling.ui.theme.screens.Registro

@Composable
fun UsuarioScreen(modifier: Modifier) {
    var registro by rememberSaveable { mutableStateOf(false) }
    BackHandler(registro) { registro = false }
    if (registro) {
        Registro(modifier)
    } else {
        Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Button(onClick = { registro = true }) { Text("Registrarse") }
        }
    }
}
