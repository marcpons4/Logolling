package com.marponlac.logolling.ui.screens.perfil

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
import com.marponlac.logolling.data.model.EstadoDisponibilidad
import com.marponlac.logolling.data.remote.dto.FranjaDto

@Composable
internal fun CalendarioDisponibilidad(
    franjas: List<FranjaDto>,
    usuario: Long,
    cambiar: ((FranjaDto) -> Unit)? = null,
) {
    val colores = listOf(Color(0xff70ba99), Color(0xffdec55d), Color(0xffc88088))
    val datos = franjas.associateBy { it.diaSemana to it.hora.take(5) }
    val dias = listOf("L", "M", "X", "J", "V", "S", "D")
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Row {
            Text("Hora", Modifier.width(56.dp))
            dias.forEach { Text(it, Modifier.weight(1f)) }
        }
        repeat(24) { h ->
            val hora = h.toString().padStart(2, '0') + ":00"
            Row(
                horizontalArrangement = Arrangement.spacedBy(3.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(hora, Modifier.width(56.dp))
                dias.forEachIndexed { indice, dia ->
                    val fila =
                        datos[indice + 1 to hora]
                            ?: FranjaDto(
                                usuario,
                                indice + 1,
                                hora,
                                EstadoDisponibilidad.NO_DISPONIBLE,
                            )
                    val estado = fila.estado
                    Box(
                        Modifier.weight(1f)
                            .height(32.dp)
                            .background(colores[estado.ordinal], RoundedCornerShape(4.dp))
                            .semantics { contentDescription = "$dia $hora ${estado.etiqueta}" }
                            .clickable(enabled = cambiar != null) {
                                cambiar?.invoke(
                                    fila.copy(
                                        estado =
                                            EstadoDisponibilidad.entries[(estado.ordinal + 1) % 3]
                                    )
                                )
                            }
                    )
                }
            }
        }
        EstadoDisponibilidad.entries.forEach {
            Text("● ${it.etiqueta}", color = colores[it.ordinal])
        }
    }
}
