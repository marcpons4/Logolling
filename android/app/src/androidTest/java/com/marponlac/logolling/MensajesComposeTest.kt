package com.marponlac.logolling

import com.marponlac.logolling.ui.screens.mensajes.ChatScreen
import com.marponlac.logolling.ui.screens.mensajes.MensajesScreen

import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import coil3.ImageLoader
import com.marponlac.logolling.data.model.Conversacion
import com.marponlac.logolling.data.model.ImagenSeleccionada
import com.marponlac.logolling.data.model.Mensaje
import com.marponlac.logolling.data.remote.api.MensajesApi
import com.marponlac.logolling.data.remote.dto.*
import com.marponlac.logolling.data.repository.MensajesRepository
import com.marponlac.logolling.data.repository.prepararImagen
import com.marponlac.logolling.ui.components.EditorMensaje
import com.marponlac.logolling.ui.theme.LogollingTheme
import com.marponlac.logolling.viewmodel.EstadoChat
import com.marponlac.logolling.viewmodel.MensajesViewModel
import kotlinx.coroutines.runBlocking
import okhttp3.MultipartBody
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import java.io.File
import java.io.IOException

class MensajesComposeTest {
    @get:Rule val compose = createComposeRule()
    private val api = Api()

    private fun abrir() {
        compose.setContent {
            val contexto = LocalContext.current
            val loader = remember { ImageLoader.Builder(contexto).build() }
            DisposableEffect(loader) { onDispose { loader.shutdown() } }
            LogollingTheme { MensajesScreen(Modifier, 31, api, loader) }
        }
    }

    @Test
    fun muestraLaBandejaYAbreSoloElChatPulsado() {
        abrir()
        compose.onNodeWithText("Ana López Díaz").assertIsDisplayed()
        compose.onNodeWithText("Luis Ríos").assertIsDisplayed()
        compose.onNodeWithContentDescription("2 mensajes sin leer").assertIsDisplayed()
        compose.onNodeWithContentDescription("Enviar mensaje").assertDoesNotExist()
        assertNull(api.abierto)
        compose.onNodeWithText("Luis Ríos").performClick()
        compose.onNodeWithText("Recibido").assertIsDisplayed()
        assertEquals(7_000_000_003L, api.abierto)
        val recibido = compose.onNodeWithContentDescription("Mensaje recibido").fetchSemanticsNode().boundsInRoot
        val propio = compose.onNodeWithContentDescription("Mensaje enviado").fetchSemanticsNode().boundsInRoot
        assertTrue(recibido.left < propio.left)
        compose.onNodeWithContentDescription("Seleccionar imagen").assertIsDisplayed()
        compose.onNodeWithContentDescription("Mensaje").performTextInput("Nos vemos")
        compose.onNodeWithContentDescription("Enviar mensaje").performClick()
        compose.onNodeWithText("Nos vemos").assertIsDisplayed()
        assertEquals(7_000_000_003L, api.envio?.idConversacion)
        assertEquals(31L, api.envio?.idEmisor)
        compose.onNodeWithContentDescription("Volver a mensajes").performClick()
        compose.onNodeWithText("Ana López Díaz").assertIsDisplayed()
    }

    @Test
    fun sigueMensajesEntrantesSoloCuandoSeEstaAlFinal() {
        val chat = Conversacion(45, "Eva Costa", null, null, null, 0)
        fun mensaje(id: Long) = Mensaje(id, false, "Mensaje $id", "2026-12-01T10:00:00", null, true)
        var mensajes by mutableStateOf((50L downTo 1L).map(::mensaje))
        compose.setContent {
            val contexto = LocalContext.current
            val loader = remember { ImageLoader.Builder(contexto).build() }
            DisposableEffect(loader) { onDispose { loader.shutdown() } }
            val vm = remember { MensajesViewModel(MensajesRepository(api, 31)) }
            LogollingTheme {
                ChatScreen(Modifier, chat, EstadoChat(chat, mensajes, cargando = false), vm, loader, {}, {})
            }
        }
        compose.onNodeWithText("Mensaje 50").assertIsDisplayed()
        compose.runOnIdle { mensajes = listOf(mensaje(51)) + mensajes }
        compose.onNodeWithText("Mensaje 51").assertIsDisplayed()
        compose.onNode(hasScrollToIndexAction()).performScrollToIndex(25)
        compose.onNodeWithText("Mensaje 26").assertIsDisplayed()
        compose.runOnIdle { mensajes = listOf(mensaje(52)) + mensajes }
        compose.onNodeWithText("Mensaje 26").assertIsDisplayed()
        compose.onNodeWithContentDescription("Ir al último mensaje").performClick()
        compose.onNodeWithText("Mensaje 52").assertIsDisplayed()
    }

    @Test
    fun reintentaLaBandejaYMuestraEstadoVacio() {
        api.falla = true
        abrir()
        compose.onNodeWithText("No se pudieron cargar las conversaciones").assertIsDisplayed()
        compose.runOnIdle { api.falla = false; api.vacia = true }
        compose.onNodeWithText("Reintentar").performClick()
        compose.onNodeWithText("Todavía no tienes conversaciones").assertIsDisplayed()
    }

    @Test
    fun cargaUnaFotoLocalYPuedeCancelarLaVistaPrevia() {
        val contexto = InstrumentationRegistry.getInstrumentation().targetContext
        val fichero = File.createTempFile("prueba-chat", ".png", contexto.cacheDir)
        val imagen: ImagenSeleccionada
        try {
            fichero.outputStream().use {
                Bitmap.createBitmap(8, 8, Bitmap.Config.ARGB_8888).compress(Bitmap.CompressFormat.PNG, 100, it)
            }
            imagen = runBlocking { prepararImagen(contexto.contentResolver, Uri.fromFile(fichero)) }
        } finally {
            fichero.delete()
        }
        assertEquals("image/png", imagen.tipo)
        compose.setContent {
            val loader = remember { ImageLoader.Builder(contexto).build() }
            DisposableEffect(loader) { onDispose { loader.shutdown() } }
            var estado by remember { mutableStateOf(EstadoChat(imagen = imagen)) }
            LogollingTheme {
                EditorMensaje(estado, {}, {}, { estado = estado.copy(imagen = null) }, {}, loader)
            }
        }
        compose.onNodeWithContentDescription("Vista previa").assertIsDisplayed()
        compose.onNodeWithContentDescription("Enviar mensaje").assertIsEnabled()
        compose.onNodeWithText("Cancelar").performClick()
        compose.onNodeWithContentDescription("Vista previa").assertDoesNotExist()
        compose.onNodeWithContentDescription("Enviar mensaje").assertIsNotEnabled()
    }

    private class Api : MensajesApi {
        var abierto: Long? = null
        var envio: CrearMensajeDto? = null
        var falla = false
        var vacia = false

        override suspend fun conversaciones(): List<ConversacionDto> {
            if (falla) throw IOException()
            if (vacia) return emptyList()
            return listOf(
                ConversacionDto(1, "Ana", "López Díaz", null, "¡Hola!", "2026-12-03T10:00:00", 2),
                ConversacionDto(7_000_000_003, "Luis", "Ríos", null, "De acuerdo", "2026-12-02T10:00:00", 0)
            )
        }

        override suspend fun mensajes(id: Long, antesDe: Long?, despuesDe: Long?, limite: Int?): List<MensajeDto> {
            abierto = id
            if (despuesDe != null) return emptyList()
            return listOf(
                MensajeDto(1, id, 42, "Recibido", "2026-12-02T09:00:00", true, null),
                MensajeDto(2, id, 31, "De acuerdo", "2026-12-02T10:00:00", true, null)
            )
        }

        override suspend fun marcarLeidos(id: Long, hasta: Long) = Unit
        override suspend fun enviar(mensaje: CrearMensajeDto): MensajeDto {
            envio = mensaje
            return MensajeDto(3, mensaje.idConversacion, mensaje.idEmisor, mensaje.contenido,
                "2026-12-02T11:00:00", false, null)
        }
        override suspend fun enviarImagen(id: Long, imagen: MultipartBody.Part): MensajeDto = error("No se envía al cancelar")
    }
}
