package com.marponlac.logolling.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.marponlac.logolling.R
import com.marponlac.logolling.data.model.TipoServicio
import com.marponlac.logolling.ui.theme.Iosevka
import com.marponlac.logolling.ui.theme.Primario
import com.marponlac.logolling.ui.theme.Texto

/** La API identifica el icono independientemente del nombre visible de la categoría. */
internal fun iconoCategoria(identificador: String): Int = when (identificador.trim().lowercase()) {
    "animales" -> R.drawable.ic_animales
    "cocina" -> R.drawable.ic_cocina
    "deporte" -> R.drawable.ic_deporte
    "educacion" -> R.drawable.ic_educacion
    "idiomas" -> R.drawable.ic_idiomas
    "jardineria" -> R.drawable.ic_jardineria
    "manual" -> R.drawable.ic_manual
    "musica" -> R.drawable.ic_musica
    "reparaciones" -> R.drawable.ic_reparaciones
    "tecnologia" -> R.drawable.ic_tecno
    else -> R.drawable.ic_categoria
}

private val fondoCategoria = Brush.verticalGradient(
    0f to Primario, 0.42308f to Color(0x918A3786), 0.82212f to Color(0x0050204E)
)

@Composable
fun TarjetaCategoria(categoria: TipoServicio, seleccionada: Boolean, alSeleccionar: () -> Unit) {
    val etiqueta = when (categoria.icono) {
        "tecnologia" -> "Tecno"
        "manual" -> "Manual"
        else -> categoria.nombre
    }
    val tinta = if (seleccionada) Primario else Texto
    Column(
        Modifier.widthIn(min = 47.dp, max = if (etiqueta.length > 7) 96.dp else 47.dp)
            .height(46.dp).clip(CircleShape).then(if (seleccionada) Modifier.background(Texto) else Modifier.background(fondoCategoria))
            .selectable(seleccionada, role = Role.Button, onClick = alSeleccionar)
            .semantics { contentDescription = categoria.nombre },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterVertically)
    ) {
        Icon(painterResource(iconoCategoria(categoria.icono)), null, tint = tinta)
        Text(etiqueta, fontFamily = Iosevka, color = tinta, maxLines = 1,
            overflow = TextOverflow.Ellipsis, lineHeight = 12.sp,
            fontSize = if (etiqueta.length < 7) 10.sp else 9.sp)
    }
}
