package com.marponlac.logolling.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.marponlac.logolling.data.model.EstadoDisponibilidad
import com.marponlac.logolling.data.model.EstadoPublicacion
import com.marponlac.logolling.data.model.Modalidad
import com.marponlac.logolling.data.model.Publicacion
import com.marponlac.logolling.data.model.TipoServicio

@Composable
fun Mytarjetapubli(
    publicacion: Publicacion,
    modifier: Modifier,
    disponibilidad: EstadoDisponibilidad
) {
    if (!publicacion.imagen.isNullOrBlank()) {
        Tarjetaima(
            publicacion,
            modifier,
            disponibilidad
            )
    } else {
        TarjetaSinima(publicacion, modifier)
    }
}

@Composable
fun Tarjetaima(
    publicacion: Publicacion,
    modifier: Modifier,
    disponibilidad: EstadoDisponibilidad
) {
    ElevatedCard(
        elevation = CardDefaults.cardElevation(
            defaultElevation = 6.dp

        ),
        modifier = Modifier
            .fillMaxWidth()
            .padding(20.dp)
    ) {
        Row(
            modifier = modifier
                .fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(150.dp)
            ) {
                AsyncImage(
                    model = publicacion.imagen,
                    contentDescription = publicacion.titulo,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                if (disponibilidad != null) {
                    banderon(
                        modifier = Modifier.align(Alignment.TopStart),
                        estado = EstadoDisponibilidad.DISPONIBLE
                    )
                }

            }

            Column(modifier = modifier.weight(2F)) {
                Text(text = publicacion.titulo)
                Text(text = publicacion.tipoServicio.nombre)
                Text(text = publicacion.descripcion)
                Row() {
                    Text(text = publicacion.ubicacion ?: "Sin ubicacion")
                    Text(" · ")
                    Text(
                        text = when (publicacion.modalidad) {
                            Modalidad.PRESENCIAL -> "Presencial"
                            Modalidad.AMBAS -> "Ambas"
                            Modalidad.ONLINE -> "Online"
                        }
                    )
                }

            }
            Column(modifier = modifier.weight(0.5F), verticalArrangement = Arrangement.Top) {
                //Aqui va el banderin de favorito
            }
        }
    }
}

@Composable
fun TarjetaSinima(
    publicacion: Publicacion,
    modifier: Modifier
) {
    ElevatedCard(
        elevation = CardDefaults.cardElevation(
            defaultElevation = 6.dp
        ),
        modifier = modifier
            .fillMaxWidth()
            .padding(20.dp)
    ) {
        Row(
            modifier = modifier
                .fillMaxWidth()
        ) {
            Column(modifier = modifier.weight(35F)) {
                Text(text = publicacion.titulo)
                Text(text = publicacion.tipoServicio.nombre)
                Text(text = publicacion.descripcion)
                Row() {
                    Text(text = publicacion.ubicacion ?: "Sin ubicacion")
                    Text(" · ")
                    Text(
                        text = when (publicacion.modalidad) {
                            Modalidad.PRESENCIAL -> "Presencial"
                            Modalidad.AMBAS -> "Ambas"
                            Modalidad.ONLINE -> "Online"
                        }
                    )
                }

            }
            Column(
                modifier = modifier
                    .fillMaxHeight()
                    .weight(1F),
                verticalArrangement = Arrangement.Top
            ) {
                //Aqui va el banderin de favorito
            }
        }
    }
}