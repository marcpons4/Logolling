package com.marponlac.logolling.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.marponlac.logolling.data.model.Publicacion

@Composable
fun Mytarjetapubli(
    publicacion: Publicacion,
    modifier: Modifier
){
    Column(modifier = Modifier) {
        Text(text = publicacion.titulo)
        Text(text = publicacion.descripcion)
        Text(text = publicacion.tipoServicio.nombre)
        Text(text = publicacion.ubicacion ?: "Sin ubicacion")

    }
}