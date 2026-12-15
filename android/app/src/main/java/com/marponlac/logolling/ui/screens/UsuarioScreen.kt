package com.marponlac.logolling.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.TextButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

@Composable
fun UsuarioScreen(modifier: Modifier, abrirMisPublicaciones: () -> Unit) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        TextButton(onClick = abrirMisPublicaciones) { Text("Mis publicaciones") }
    }
}
