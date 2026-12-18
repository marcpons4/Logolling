package com.marponlac.logolling.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import java.time.Duration
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.temporal.ChronoUnit
import kotlinx.coroutines.delay

@Composable
internal fun AlActualizarFranja(clave: Any, actualizar: () -> Unit) {
    val ciclo = LocalLifecycleOwner.current.lifecycle
    val consultar by rememberUpdatedState(actualizar)
    LaunchedEffect(ciclo, clave) {
        ciclo.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            val madrid = ZoneId.of("Europe/Madrid")
            while (true) {
                consultar()
                // La próxima consulta coincide con el inicio de la siguiente hora en Madrid.
                val ahora = ZonedDateTime.now(madrid)
                val siguiente = ahora.truncatedTo(ChronoUnit.HOURS).plusHours(1)
                delay(Duration.between(ahora, siguiente).toMillis().coerceAtLeast(1L))
            }
        }
    }
}
