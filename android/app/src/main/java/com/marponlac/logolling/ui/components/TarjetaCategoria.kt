package com.marponlac.logolling.ui.components

import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

@Composable
fun TarjetaCategoria(nombre: String, seleccionada: Boolean, alSeleccionar: () -> Unit) {
    FilterChip(selected = seleccionada, onClick = alSeleccionar, label = { Text(nombre) })
}
