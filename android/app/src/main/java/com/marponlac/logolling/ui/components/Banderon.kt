package com.marponlac.logolling.ui.components

import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import com.marponlac.logolling.R
import com.marponlac.logolling.data.model.EstadoDisponibilidad

@Composable
fun banderon(modifier: Modifier, estado: EstadoDisponibilidad) {
    val (recurso, descripcion) = when (estado) {
        EstadoDisponibilidad.DISPONIBLE -> R.drawable.banderon_disponible to "Disponible"
        EstadoDisponibilidad.PREGUNTAR -> R.drawable.banderon_preguntar to "Preguntar"
        EstadoDisponibilidad.NO_DISPONIBLE -> R.drawable.banderon_no_disponible to "No disponible"
    }
    Image(painterResource(recurso), descripcion, modifier)
}
