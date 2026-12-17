package com.marponlac.logolling.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.marponlac.logolling.ui.navigation.Destino
import com.marponlac.logolling.ui.theme.*

@Composable
fun NavigationBarLogolling(actual: Destino, navegar: (Destino) -> Unit, modifier: Modifier = Modifier) {
    BoxWithConstraints(modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        val escala = (maxWidth / 440.dp).coerceAtMost(1.15f)
        Row(
            Modifier.width(421.dp * escala).heightIn(min = 64.dp)
                .clip(CircleShape).background(Fondo)
                .border(1.dp, Texto, CircleShape).selectableGroup()
                .padding(horizontal = 31.dp * escala),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Destino.entries.forEach { destino ->
                val seleccionado = actual == destino
                val color = if (seleccionado) Primario else Texto
                val ancho = when (destino) {
                    Destino.INICIO -> 40
                    Destino.USUARIO -> 50
                    else -> 54
                }
                Column(
                    Modifier.width(ancho.dp * escala)
                        .selectable(seleccionado, role = Role.Tab, onClick = { navegar(destino) })
                        .heightIn(min = 56.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    val buscar = destino == Destino.BUSCAR
                    Icon(painterResource(destino.icono), null,
                        Modifier.size(if (buscar) 26.dp else 27.dp), tint = color)
                    Text(
                        destino.nombre, color = color, fontFamily = Iosevka, fontWeight = FontWeight.Bold,
                        fontSize = (if (buscar) 14 else 13).sp * escala.coerceAtMost(1f),
                        lineHeight = 16.sp, maxLines = 1
                    )
                }
            }
        }
    }
}
