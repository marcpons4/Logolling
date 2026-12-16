package com.marponlac.logolling.ui.components

import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import com.marponlac.logolling.R
import com.marponlac.logolling.data.model.EstadoDisponibilidad

@Composable
fun banderon(modifier: Modifier, estado: EstadoDisponibilidad) {
    val recurso = when (estado) {
        EstadoDisponibilidad.DISPONIBLE -> R.drawable.banderon_disponible
        EstadoDisponibilidad.PREGUNTAR -> R.drawable.banderon_preguntar
        EstadoDisponibilidad.NO_DISPONIBLE -> R.drawable.banderon_no_disponible
    }
    Image(painterResource(recurso), estado.etiqueta, modifier)
}
