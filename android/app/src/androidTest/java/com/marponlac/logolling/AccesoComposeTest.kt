package com.marponlac.logolling

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.marponlac.logolling.ui.screens.auth.Acceso
import com.marponlac.logolling.ui.theme.LogollingTheme
import org.junit.Rule
import org.junit.Test

class AccesoComposeTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun validaElCorreoYCambiaEntreLosDosFormularios() {
        compose.setContent { LogollingTheme { Acceso() } }
        val campos = compose.onAllNodes(hasSetTextAction())
        campos.assertCountEquals(2)
        campos[0].performTextInput("incorrecto")
        campos[1].performTextInput("prueba-local")
        val entrar = compose.onNodeWithText("Iniciar sesión")
        entrar.assertIsNotEnabled()
        campos[0].performTextReplacement("persona@example.test")
        entrar.assertIsEnabled()
        compose.onNodeWithText("Registrarse").performScrollTo().performClick()
        compose.onAllNodes(hasSetTextAction()).assertCountEquals(5)
        compose.onNodeWithText("Nombre").assertExists()
        compose.onNodeWithText("Registrarse").assertIsNotEnabled()
        compose.onNodeWithText("Iniciar sesión").performScrollTo().performClick()
        compose.onAllNodes(hasSetTextAction()).assertCountEquals(2)
    }
}
