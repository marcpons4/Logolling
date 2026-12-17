package com.marponlac.logolling.ui.components

import com.marponlac.logolling.data.model.Modalidad

internal val Modalidad.etiqueta: String
    get() = when (this) {
        Modalidad.ONLINE -> "Online"
        Modalidad.PRESENCIAL -> "Presencial"
        Modalidad.AMBAS -> "Presencial y online"
    }
