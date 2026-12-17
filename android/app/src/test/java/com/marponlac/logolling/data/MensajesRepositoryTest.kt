package com.marponlac.logolling.data

import com.marponlac.logolling.data.model.ImagenSeleccionada
import com.marponlac.logolling.data.remote.api.MensajesApi
import com.marponlac.logolling.data.remote.dto.MensajeDto
import com.marponlac.logolling.data.repository.MensajesRepository
import kotlinx.coroutines.test.runTest
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class MensajesRepositoryTest {
    private val servidor = MockWebServer()
    private lateinit var repo: MensajesRepository

    @Before
    fun preparar() {
        servidor.start()
        val api = Retrofit.Builder().baseUrl(servidor.url("/"))
            .addConverterFactory(GsonConverterFactory.create()).build().create(MensajesApi::class.java)
        repo = MensajesRepository(api, 8_000_000_001)
    }

    @After
    fun cerrar() = servidor.shutdown()

    @Test
    fun ordenaBandejaYConservaNombreCompletoYNoLeidos() = runTest {
        servidor.enqueue(MockResponse().setBody("""
            [{"idConversacion":4,"nombre":"Ada","apellidos":"Vega","sinLeer":0},
             {"idConversacion":5,"nombre":"Mar","apellidos":"Roca","fechaUltimoMensaje":"2026-11-02T13:32:00","sinLeer":0},
             {"idConversacion":8000000008,"nombre":"Sol","apellidos":"López Díaz","ultimoMensaje":"Hola",
              "fechaUltimoMensaje":"2026-11-02T14:00:00","sinLeer":2}]
        """))
        val lista = repo.conversaciones()
        assertEquals("/api/conversaciones", servidor.takeRequest().path)
        assertEquals(listOf(8_000_000_008, 5L, 4L), lista.map { it.id })
        assertEquals("Sol López Díaz", lista.first().nombreCompleto)
        assertEquals(2L, lista.first().sinLeer)
        assertEquals("Hola", lista.first().ultimoMensaje)
    }

    @Test
    fun usaCursoresYConfirmaSoloHastaElUltimoRecibido() = runTest {
        servidor.enqueue(MockResponse().setBody("[]"))
        repo.mensajes(90, antes = 630)
        assertEquals("/api/mensajes/conversacion/90?antesDe=630&limite=50", servidor.takeRequest().path)
        servidor.enqueue(MockResponse().setBody("[]"))
        repo.mensajes(90, despues = 679)
        assertEquals("/api/mensajes/conversacion/90?despuesDe=679", servidor.takeRequest().path)
        servidor.enqueue(MockResponse().setResponseCode(204))
        repo.marcarLeidos(90, 679)
        val confirmacion = servidor.takeRequest()
        assertEquals("PATCH", confirmacion.method)
        assertEquals("/api/mensajes/conversacion/90/leidos?hasta=679", confirmacion.path)
    }

    @Test
    fun publicaTextoConLosIdsDeLaSesionYDelChat() = runTest {
        servidor.enqueue(MockResponse().setResponseCode(201).setBody("""
            {"idMensaje":2,"idConversacion":81,"idEmisor":8000000001,"contenido":"Hola",
             "fechaEnvio":"2026-12-01T10:00:00","leido":false}
        """))
        assertTrue(repo.enviar(81, " Hola ").propio)
        val peticion = servidor.takeRequest()
        assertEquals("/api/mensajes", peticion.path)
        assertEquals("POST", peticion.method)
        val json = peticion.body.readUtf8()
        assertTrue(json.contains("\"idEmisor\":8000000001"))
        assertTrue(json.contains("\"idConversacion\":81"))
        assertTrue(json.contains("\"contenido\":\"Hola\""))
    }

    @Test
    fun enviaMultipartConBytesYRecuperaRutaPrivada() = runTest {
        servidor.enqueue(MockResponse().setResponseCode(201).setBody("""
            {"idMensaje":9,"idConversacion":7,"idEmisor":8000000001,"contenido":"",
             "imagen":"api/mensajes/9/imagen","fechaEnvio":"2026-12-01T10:01:00","leido":false}
        """))
        val mensaje = repo.enviarImagen(7, ImagenSeleccionada("bytes de la foto".toByteArray(), "image/png"))
        assertEquals("api/mensajes/9/imagen", mensaje.imagen)
        val peticion = servidor.takeRequest()
        assertEquals("/api/mensajes/conversacion/7/imagen", peticion.path)
        assertTrue(peticion.getHeader("Content-Type")!!.startsWith("multipart/form-data"))
        val cuerpo = peticion.body.readUtf8()
        assertTrue(cuerpo.contains("name=\"imagen\""))
        assertTrue(cuerpo.contains("Content-Type: image/png"))
        assertTrue(cuerpo.contains("bytes de la foto"))
        assertFalse(cuerpo.contains("content://"))
    }

    @Test
    fun rechazaTipoTamanoRutaLocalYChatIncorrecto() = runTest {
        val grande = ImagenSeleccionada(ByteArray(ImagenSeleccionada.MAX_BYTES + 1), "image/png")
        val tipo = ImagenSeleccionada(byteArrayOf(1), "application/pdf")
        for (imagen in listOf(grande, tipo)) {
            assertTrue(runCatching { repo.enviarImagen(8, imagen) }.exceptionOrNull() is IllegalArgumentException)
        }
        assertEquals(0, servidor.requestCount)
        val mensaje = MensajeDto(1, 8, 2, "", "2026-12-02T08:30:00", false, "content://local/foto")
        assertThrows(IllegalArgumentException::class.java) { mensaje.aModelo(8, 1) }
        assertThrows(IllegalArgumentException::class.java) { mensaje.copy(imagen = null).aModelo(7, 1) }
    }
}
