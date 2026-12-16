package com.marponlac.logolling.viewmodel

import androidx.lifecycle.ViewModelStore
import com.marponlac.logolling.data.model.Conversacion
import com.marponlac.logolling.data.model.ImagenSeleccionada
import com.marponlac.logolling.data.remote.api.MensajesApi
import com.marponlac.logolling.data.remote.dto.*
import com.marponlac.logolling.data.repository.MensajesRepository
import kotlinx.coroutines.*
import kotlinx.coroutines.test.*
import okhttp3.MultipartBody
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class MensajesViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val store = ViewModelStore()
    private val api = Api()
    private val vm = MensajesViewModel(MensajesRepository(api, 12))
    private val conversacion = Conversacion(23, "A. Ruiz", null, null, null, 1)

    @Before
    fun preparar() {
        Dispatchers.setMain(dispatcher)
        store.put("chat", vm)
    }

    @After
    fun cerrar() {
        store.clear()
        Dispatchers.resetMain()
    }

    @Test
    fun elPollingSoloConsultaLaPantallaVisibleYNoSeSaltaMensajesAlEnviar() = runTest(dispatcher) {
        val bandeja = backgroundScope.launch { vm.actualizarMientrasVisible(null) }
        runCurrent()
        assertTrue(api.consultas.isEmpty())
        assertNull(vm.chat.value.conversacion)
        bandeja.cancel()
        vm.abrir(conversacion)
        val actualizacion = backgroundScope.launch { vm.actualizarMientrasVisible(23) }
        runCurrent()
        assertEquals(23L, api.consultas.single().first)
        assertFalse(vm.chat.value.mensajes.single().propio)
        assertEquals(listOf(1L), api.leidos)

        vm.escribir("Enviado")
        vm.enviar()
        runCurrent()
        assertTrue(vm.chat.value.mensajes.first().propio)
        advanceTimeBy(4_000)
        runCurrent()
        assertEquals(1L, api.consultas.last().second)
        assertEquals(listOf(3L, 2L, 1L), vm.chat.value.mensajes.map { it.id })
        actualizacion.cancel()
        advanceTimeBy(15_000)
        assertEquals(2, api.consultas.size)
    }

    @Test
    fun falloYReintentoConservanElTextoYLaImagenSinDuplicados() = runTest(dispatcher) {
        vm.abrir(conversacion)
        vm.escribir("Borrador")
        api.falla = true
        vm.enviar()
        runCurrent()
        assertNotNull(vm.chat.value.errorEnvio)
        assertEquals("Borrador", vm.chat.value.texto)
        api.falla = false
        vm.enviar()
        vm.enviar()
        runCurrent()
        assertEquals(1, api.enviados)
        assertEquals("", vm.chat.value.texto)

        val imagen = ImagenSeleccionada(byteArrayOf(1), "image/jpeg")
        vm.seleccionarImagen { imagen }
        runCurrent()
        vm.cancelarImagen()
        assertNull(vm.chat.value.imagen)
        vm.seleccionarImagen { imagen }
        runCurrent()
        api.falla = true
        vm.enviar()
        runCurrent()
        assertSame(imagen, vm.chat.value.imagen)
        api.falla = false
        vm.enviar()
        runCurrent()
        assertNull(vm.chat.value.imagen)
        assertNull(vm.chat.value.errorEnvio)
        assertEquals("api/mensajes/4/imagen", vm.chat.value.mensajes.first().imagen)
    }

    @Test
    fun cambiarDeChatNoCancelaElEnvioNiMezclaSusRespuestas() = runTest(dispatcher) {
        api.demora = 500
        vm.abrir(conversacion)
        vm.escribir("En camino")
        vm.enviar()
        runCurrent()
        vm.abrir(conversacion.copy(id = 49))
        advanceUntilIdle()
        assertEquals(1, api.enviados)
        assertTrue(vm.chat.value.mensajes.isEmpty())

        api.falla = true
        vm.abrir(conversacion)
        vm.escribir("Segundo intento")
        vm.enviar()
        runCurrent()
        vm.abrir(conversacion.copy(id = 49))
        advanceUntilIdle()
        assertNull(vm.chat.value.errorEnvio)
        vm.abrir(conversacion)
        assertNotNull(vm.chat.value.errorEnvio)
        assertEquals("Segundo intento", vm.chat.value.texto)
        api.falla = false
        vm.enviar()
        advanceUntilIdle()
        assertEquals(2, api.enviados)
    }

    @Test
    fun paginaAnterioresSinMezclarChats() = runTest(dispatcher) {
        api.paginaCompleta = true
        vm.abrir(conversacion)
        val carga = backgroundScope.launch { vm.actualizarMientrasVisible(23) }
        runCurrent()
        assertTrue(vm.chat.value.hayAnteriores)
        vm.anteriores()
        runCurrent()
        assertEquals(51, vm.chat.value.mensajes.size)
        assertFalse(vm.chat.value.hayAnteriores)
        carga.cancel()
        vm.abrir(conversacion.copy(id = 49))
        assertTrue(vm.chat.value.mensajes.isEmpty())
    }

    private class Api : MensajesApi {
        val consultas = mutableListOf<Pair<Long, Long?>>()
        val leidos = mutableListOf<Long>()
        var falla = false
        var enviados = 0
        var demora = 0L
        var paginaCompleta = false

        private fun dto(id: Long, emisor: Long = 26) =
            MensajeDto(id, 23, emisor, "Texto", "2026-12-02T12:00:00", false, null)

        override suspend fun conversaciones() = emptyList<ConversacionDto>()

        override suspend fun mensajes(id: Long, antesDe: Long?, despuesDe: Long?, limite: Int?): List<MensajeDto> {
            consultas.add(id to despuesDe)
            return when {
                paginaCompleta && antesDe == null -> (2L..51L).map { dto(it) }
                despuesDe == null -> listOf(dto(1))
                else -> listOf(dto(2), dto(3, 12))
            }
        }

        override suspend fun marcarLeidos(id: Long, hasta: Long) { leidos.add(hasta) }

        override suspend fun enviar(mensaje: CrearMensajeDto): MensajeDto {
            delay(demora)
            if (falla) throw IOException()
            enviados++
            return dto(3, mensaje.idEmisor)
        }

        override suspend fun enviarImagen(id: Long, imagen: MultipartBody.Part): MensajeDto {
            if (falla) throw IOException()
            return dto(4, 12).copy(imagen = "api/mensajes/4/imagen")
        }
    }
}
