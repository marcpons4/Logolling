
package com.marponlac.logolling.Pantallas

// ================= IMPORTACIONES =================

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// ================= CALENDARIO =================

/*
 * Estados de cada casilla:
 * 0 = Disponible (verde)
 * 1 = No disponible (amarillo)
 * 2 = Ocupado (rojo)
 *
 * En modo edición se puede cambiar el estado.
 * En modo lectura no se permiten modificaciones.
 */

@Composable
fun CalendarioDisponibilidad(
    modifier: Modifier = Modifier,

    // Permite activar o desactivar la edición.
    modoEdicion: Boolean = true,

    // Lista con los 15 estados del calendario.
    disponibilidadInicial: List<Int> = listOf(
        0, 0, 1, 0, 0,
        1, 1, 1, 1, 1,
        0, 0, 1, 1, 2
    ),

    // Horarios configurables.
    horarios: List<String> = listOf(
        "08:00 - 12:00",
        "15:00 - 19:00",
        "20:00 - 23:00"
    ),

    // Avisamos al componente que contiene el calendario
    // cuando cambia algún estado.
    onDisponibilidadCambiada: (List<Int>) -> Unit = {}
) {

    // Comprobamos que recibimos exactamente 15 estados.
    val valoresIniciales = if (disponibilidadInicial.size == 15) {
        disponibilidadInicial.map { it.coerceIn(0, 2) }
    } else {
        List(15) { 1 }
    }

    // Si llega una disponibilidad diferente desde fuera,
    // actualizamos el estado interno del calendario.
    var disponibilidad by rememberSaveable(valoresIniciales) {
        mutableStateOf(valoresIniciales)
    }

    // Días que aparecen en la parte superior.
    val dias = listOf("L", "M", "X", "J", "V")

    // Nombres de las franjas horarias.
    val nombresFranjas = listOf("Mañana", "Tarde", "Noche")

    // Si no se reciben tres horarios, usamos los predeterminados.
    val horariosMostrar = if (horarios.size == 3) {
        horarios
    } else {
        listOf(
            "08:00 - 12:00",
            "15:00 - 19:00",
            "20:00 - 23:00"
        )
    }

// Colores de los tres estados.
    val verde = Color(0xFF98CCA6)
    val amarillo = Color(0xFFC9C299)
    val rojo = Color(0xFFCB9998)

    // Color de las cabeceras.
    val colorCabecera = Color(0xFFE7E7E7)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {

        // ================= CUADRÍCULA =================

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            // Columna izquierda: días y casillas.
            Column(
                modifier = Modifier.weight(1.7f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {

                // Cabecera de los días.
                Row(
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    dias.forEach { dia ->

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(36.dp)
                                .background(
                                    color = colorCabecera,
                                    shape = RoundedCornerShape(5.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = dia,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.Black
                            )
                        }
                    }
                }

                // Tres filas de disponibilidad.
                nombresFranjas.indices.forEach { indiceFranja ->

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {

                        dias.indices.forEach { indiceDia ->

                            // Calculamos la posición de cada casilla.
                            val indiceCelda = indiceFranja * 5 + indiceDia

                            val estado = disponibilidad[indiceCelda]

                            // Asignamos un color según el estado.
                            val colorCelda = when (estado) {
                                0 -> verde
                                1 -> amarillo
                                2 -> rojo
                                else -> amarillo
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .background(
                                        color = colorCelda,
                                        shape = RoundedCornerShape(4.dp)
                                    )
                                    .clickable(enabled = modoEdicion) {

                                        // Secuencia:
                                        // Verde -> Amarillo -> Rojo -> Verde.
                                        val nuevoEstado = (estado + 1) % 3

                                        // Creamos una nueva lista con el cambio.
                                        val nuevaLista = disponibilidad.toMutableList()
                                        nuevaLista[indiceCelda] = nuevoEstado

                                        disponibilidad = nuevaLista

                                        // Comunicamos el cambio al componente padre.
                                        onDisponibilidadCambiada(nuevaLista)
                                    }
                            )
                        }
                    }
                }
            }

            // Columna derecha: franjas y horarios.
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {

                // Espacio para alinear los horarios con las cabeceras.
                Box(
                    modifier = Modifier.height(36.dp),
                    contentAlignment = Alignment.CenterStart
                ) {}

                nombresFranjas.indices.forEach { indice ->

                    Column(
                        modifier = Modifier.height(48.dp),
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = nombresFranjas[indice],
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )

                        Text(
                            text = horariosMostrar[indice],
                            fontSize = 11.sp,
                            color = Color.Gray
                        )
                    }
                }
            }
        }
    }
}

// ================= PREVIEW: EDICIÓN =================

@Preview(
    name = "Calendario editable",
    showBackground = true,
    widthDp = 360
)
@Composable
fun CalendarioDisponibilidadPreviewEdicion() {

    CalendarioDisponibilidad(
        modoEdicion = true
    )
}

// ================= PREVIEW: LECTURA =================

@Preview(
    name = "Calendario consulta",
    showBackground = true,
    widthDp = 360
)
@Composable
fun CalendarioDisponibilidadPreviewLectura() {

    CalendarioDisponibilidad(
        modoEdicion = false,
        disponibilidadInicial = listOf(
            0, 1, 2, 0, 1,
            1, 0, 2, 1, 0,
            2, 0, 1, 1, 0
        )
    )
}
