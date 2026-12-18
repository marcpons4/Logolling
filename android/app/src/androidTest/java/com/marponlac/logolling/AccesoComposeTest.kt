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
        compose.onNodeWithText("Al menos una mayúscula", substring = true).assertDoesNotExist()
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
        val registro = compose.onAllNodes(hasSetTextAction())
        registro[0].performTextInput("Mar")
        registro[1].performTextInput("Prueba")
        registro[2].performTextInput("mar@example.test")
        registro[3].performTextInput("Clave123")
        registro[4].performTextInput("Clave123")
        compose.onNodeWithText("✗ Al menos un carácter especial").assertExists()
        compose.onNodeWithText("Registrarse").assertIsNotEnabled()
        registro[3].performTextReplacement("Clave123!")
        registro[4].performTextReplacement("Clave123!")
        compose.onNodeWithText("✓ Al menos un carácter especial").assertExists()
        compose.onNodeWithText("Registrarse").assertIsEnabled()
        compose.onNodeWithText("Iniciar sesión").performScrollTo().performClick()
        compose.onAllNodes(hasSetTextAction()).assertCountEquals(2)
    }
}
