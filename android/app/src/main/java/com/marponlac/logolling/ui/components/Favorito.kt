package com.marponlac.logolling.ui.components

import androidx.compose.material3.Icon
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.painterResource
import com.marponlac.logolling.R

@Composable
fun Favorito(activo: Boolean, alCambiar: () -> Unit) {
    IconToggleButton(checked = activo, onCheckedChange = { alCambiar() }) {
        Icon(
            painterResource(if (activo) R.drawable.ic_favorito_activo else R.drawable.ic_favorito),
            if (activo) "Quitar de favoritos" else "Añadir a favoritos",
            tint = MaterialTheme.colorScheme.primary
        )
    }
}
