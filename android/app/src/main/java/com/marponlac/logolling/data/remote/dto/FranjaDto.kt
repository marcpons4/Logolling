package com.marponlac.logolling.data.remote.dto

import com.marponlac.logolling.data.model.EstadoDisponibilidad

internal data class FranjaDto(val idUsuario: Long, val diaSemana: Int, val hora: String, val estado: EstadoDisponibilidad)
