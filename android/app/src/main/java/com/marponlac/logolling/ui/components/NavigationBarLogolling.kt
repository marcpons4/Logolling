package com.marponlac.logolling.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.marponlac.logolling.ui.navigation.Destino
import com.marponlac.logolling.ui.theme.Purple80

@Composable
fun NavigationBarLogolling(actual: Destino, navegar: (Destino) -> Unit, modifier: Modifier = Modifier) {
    val forma = RoundedCornerShape(50)
    Row(
        modifier.padding(horizontal = 16.dp, vertical = 12.dp)
            .fillMaxWidth().clip(forma).background(Color(0xFF14141C))
            .border(1.dp, Color.White, forma).selectableGroup().padding(horizontal = 8.dp)
    ) {
        Destino.entries.forEach { destino ->
            val seleccionado = actual == destino
            val color = if (seleccionado) Purple80 else Color.White
            Column(
                Modifier.weight(1f)
                    .selectable(seleccionado, role = Role.Tab, onClick = { navegar(destino) })
                    .padding(vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(painterResource(destino.icono), null, tint = color)
                Text(destino.nombre, color = color, style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}
