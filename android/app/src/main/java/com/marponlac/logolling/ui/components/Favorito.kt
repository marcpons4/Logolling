package com.marponlac.logolling.ui.components

import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconToggleButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.marponlac.logolling.R
import com.marponlac.logolling.ui.theme.Acento
import com.marponlac.logolling.ui.theme.Texto

@Composable
fun Favorito(activo: Boolean, alCambiar: () -> Unit) {
    IconToggleButton(checked = activo, onCheckedChange = { alCambiar() }) {
        Icon(
            painterResource(if (activo) R.drawable.ic_favorito_activo else R.drawable.ic_marcador),
            if (activo) "Quitar de favoritos" else "Añadir a favoritos",
            modifier = Modifier.size(24.dp),
            tint = if (activo) Acento else Texto
        )
    }
}
