package com.marponlac.logolling.data.model

data class Disponibilidad(
    val diaSemana: Int,
    val hora: String,
    val zonaHoraria: String,
    val estado: com.marponlac.logolling.data.model.EstadoDisponibilidad
)
