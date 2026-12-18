package com.marponlac.logolling

import com.marponlac.logolling.ui.screens.historial.HistorialScreen

import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.marponlac.logolling.data.remote.api.HistorialApi
import com.marponlac.logolling.data.remote.dto.*
import com.marponlac.logolling.ui.theme.Acento
import com.marponlac.logolling.ui.theme.LogollingTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import java.io.IOException

class HistorialComposeTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun filtrosOjoYEstrellasRespetanElRolSinAccionesDeBorrado() {
        val api = ApiHistorial()
        compose.setContent { LogollingTheme { HistorialScreen(Modifier, api) {} } }
        esperar("Sara Ríos Costa")
        val primera = compose.onNodeWithContentDescription("Valoración de 4 sobre 5")
            .assertIsDisplayed().assertHasNoClickAction().captureToImage().toPixelMap()
        assertEquals(Acento, primera[primera.width / 2, primera.height / 2])
        compose.onAllNodesWithContentDescription("Valorar con", substring = true).assertCountEquals(0)
        compose.onNodeWithText("Seleccionar todos").assertDoesNotExist()
        compose.onAllNodes(isToggleable()).assertCountEquals(0)
        compose.onAllNodesWithContentDescription("Eliminar", substring = true).assertCountEquals(0)
        compose.onNodeWithContentDescription("Ver detalle de Inglés").performClick()
        compose.onNodeWithText("Conversación en inglés").assertIsDisplayed()
        compose.onNodeWithText("Cerrar").performClick()
        compose.onNodeWithText("Utilizados").performClick()
        compose.onNodeWithText("Iván Pérez").assertIsDisplayed()
        compose.onAllNodesWithContentDescription("Valorar con", substring = true).assertCountEquals(5)
        compose.onNodeWithContentDescription("Valorar con 4 de 5").performClick()
        compose.onNodeWithText("¿Confirmas tu valoración de 4 estrellas?").assertIsDisplayed()
        compose.onNodeWithText("Cancelar").performClick()
        compose.runOnIdle { assertEquals(0, api.intentos) }
        compose.onNodeWithContentDescription("Valorar con 5 de 5").performClick()
        compose.onNodeWithText("Confirmar").performClick()
        esperar("No se pudo guardar la valoración")
        compose.onNodeWithText("Reintentar").performScrollTo().performClick()
        compose.onNodeWithContentDescription("Valoración de 5 sobre 5").assertHasNoClickAction()
        compose.runOnIdle { assertEquals(CrearValoracionDto(8_000_000_002L, 5), api.guardada) }
    }

    private fun esperar(texto: String) {
        compose.waitUntil(5_000) { compose.onAllNodesWithText(texto).fetchSemanticsNodes().isNotEmpty() }
    }

    private class ApiHistorial : HistorialApi {
        private var falla = true
        var intentos = 0
        var guardada: CrearValoracionDto? = null
        override suspend fun historial() = listOf(
            HistorialDto(7L, true, "Inglés", "Conversación en inglés", "Idiomas", null,
                "Sara", "Ríos Costa", null, 4),
            HistorialDto(8_000_000_002L, false, "Jardín", "Plantas", "Jardinería", null,
                "Iván", "Pérez", null, null)
        )

        override suspend fun valorar(datos: CrearValoracionDto): ValoracionDto {
            intentos++
            if (falla) {
                falla = false
                throw IOException()
            }
            guardada = datos
            return ValoracionDto(datos.idServicio, datos.puntuacion)
        }

        override suspend fun valoracion(idServicio: Long) = ValoracionDto(idServicio, guardada?.puntuacion)
    }
}
