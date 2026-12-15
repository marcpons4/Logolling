package com.marponlac.logolling.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.unit.dp
import com.marponlac.logolling.data.model.EstadoDisponibilidad
import com.marponlac.logolling.data.model.EstadoPublicacion
import com.marponlac.logolling.data.model.Publicacion

@Composable
fun banderon(
    modifier: Modifier,
    estado: EstadoDisponibilidad){
    val color = when (estado){
        EstadoDisponibilidad.DISPONIBLE -> Color(0xFF11FF00)
        EstadoDisponibilidad.PREGUNTAR -> Color(0xFFFFF300)
        EstadoDisponibilidad.NO_DISPONIBLE -> Color(0xFFFF0000)
    }
    Canvas(modifier = Modifier.size(40.dp)){
        val triangulo = Path().apply {
            moveTo(0f , 0f)
            lineTo(size.width, 0f )
            lineTo(0f, size.height)
            close()
        }
        drawPath(
            path = triangulo,
            color = color
        )
    }

    }