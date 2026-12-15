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

// El servidor decide qué categorías existen y sus IDs. El diseño solo define su presentación.
internal enum class CategoriaVisual(val etiqueta: String, val recurso: Int, val claves: List<String>) {
    DEPORTE("Deporte", R.drawable.ic_deporte, listOf("deport", "sport", "fitness")),
    COCINA("Cocina", R.drawable.ic_cocina, listOf("cocin", "chef", "gastronom")),
    IDIOMAS("Idiomas", R.drawable.ic_idiomas, listOf("idioma", "language", "book-a")),
    ANIMALES("Animales", R.drawable.ic_animales, listOf("animal", "mascota", "bird", "pets")),
    TECNO("Tecno", R.drawable.ic_tecno, listOf("tecno", "gpu", "informática", "informatica")),
    MANUAL("Manual", R.drawable.ic_manual, listOf("manual", "biceps", "bricolaje"))
}

internal fun TipoServicio.visual(): CategoriaVisual? =
    CategoriaVisual.entries.firstOrNull { categoria ->
        categoria.claves.any { nombre.contains(it, true) || icono.contains(it, true) }
    }

private val fondoCategoria = Brush.verticalGradient(
    0f to Primario, 0.42308f to Color(0x918A3786), 0.82212f to Color(0x0050204E)
)

@Composable
fun TarjetaCategoria(categoria: TipoServicio, seleccionada: Boolean, alSeleccionar: () -> Unit) {
    val visual = categoria.visual()
    val etiqueta = visual?.etiqueta ?: categoria.nombre
    Column(
        Modifier.widthIn(min = 47.dp, max = if (visual == null) 96.dp else 47.dp)
            .height(46.dp).clip(CircleShape).background(fondoCategoria)
            .selectable(seleccionada, role = Role.Button, onClick = alSeleccionar)
            .semantics { contentDescription = categoria.nombre },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterVertically)
    ) {
        if (visual != null) {
            Icon(painterResource(visual.recurso), null, tint = Texto)
        } else {
            Text(categoria.nombre.take(1).uppercase(), fontFamily = Iosevka, fontSize = 17.sp)
        }
        Text(etiqueta, fontFamily = Iosevka, color = Texto, maxLines = 1,
            overflow = TextOverflow.Ellipsis, lineHeight = 12.sp,
            fontSize = if (etiqueta.length < 7) 10.sp else 9.sp)
    }
}
