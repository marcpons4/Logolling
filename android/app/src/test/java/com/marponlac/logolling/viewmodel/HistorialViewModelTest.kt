package com.marponlac.logolling.viewmodel

import com.marponlac.logolling.data.remote.api.HistorialApi
import com.marponlac.logolling.data.remote.dto.*
import com.marponlac.logolling.data.remote.urlFotoPerfil
import com.marponlac.logolling.data.repository.HistorialRepository
import com.marponlac.logolling.ui.components.fechaLocal
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class HistorialViewModelTest {
    private val hilo = StandardTestDispatcher()
    private val api = HistorialPrueba()
    private fun nuevo() = HistorialViewModel(HistorialRepository(api)).also { it.cargar() }

    @Before fun iniciar() = Dispatchers.setMain(hilo)
    @After fun cerrar() = Dispatchers.resetMain()

    @Test
    fun distingueFiltrosMuestraNombresYConservaElOrdenDeLaApi() = runTest(hilo) {
        val vm = nuevo()
        advanceUntilIdle()
        assertEquals("Luisa Díaz Pérez", vm.estado.value.visibles.single().nombreCompleto)
        assertFalse(vm.estado.value.visibles.single().puedeValorar)
        vm.seleccionar(FiltroHistorial.UTILIZADOS)
        assertEquals(listOf(8_000_000_001L, 2L), vm.estado.value.visibles.map { it.idServicio })
        assertEquals("Pablo Sanz", vm.estado.value.visibles.first().nombreCompleto)
        assertEquals("16/12/2026 14:05", fechaLocal(vm.estado.value.visibles.first().fechaServicio))
        assertEquals("Sin fecha", fechaLocal(null))
    }

    @Test
    fun bloqueaDoblePulsacionFueraDeRangoYPrestadosYRecuperaAlVolver() = runTest(hilo) {
        val vm = nuevo()
        advanceUntilIdle()
        vm.valorar(3L, 1)
        vm.seleccionar(FiltroHistorial.UTILIZADOS)
        vm.valorar(8_000_000_001L, 6)
        vm.valorar(8_000_000_001L, 0)
        vm.valorar(8_000_000_001L, 4)
        vm.valorar(8_000_000_001L, 5)
        advanceUntilIdle()
        vm.valorar(8_000_000_001L, 2)
        advanceUntilIdle()
        assertEquals(listOf(CrearValoracionDto(8_000_000_001L, 4)), api.envios)
        val reabierto = nuevo()
        reabierto.seleccionar(FiltroHistorial.UTILIZADOS)
        advanceUntilIdle()
        assertEquals(4, reabierto.estado.value.visibles.first().puntuacion)
        assertNull(reabierto.estado.value.visibles.last().puntuacion)
    }

    @Test
    fun siFallaElEnvioConservaElIntentoSinInventarUnaNotaGuardada() = runTest(hilo) {
        val vm = nuevo()
        advanceUntilIdle()
        vm.seleccionar(FiltroHistorial.UTILIZADOS)
        api.falla = true
        vm.valorar(2L, 1)
        advanceUntilIdle()
        assertEquals(1, vm.estado.value.pendientes[2L])
        assertNull(vm.estado.value.visibles.last().puntuacion)
        api.falla = false
        vm.valorar(2L, 1)
        advanceUntilIdle()
        assertTrue(vm.estado.value.pendientes.isEmpty())
        assertEquals(1, vm.estado.value.visibles.last().puntuacion)
    }

    @Test
    fun convierteRutasRelativasYDescartaUriLocales() {
        val referencia = "api/usuarios/123/foto/48c55c1a-5f8c-42d7-ae0c-86eae06d129d.png"
        assertTrue(urlFotoPerfil(referencia)!!.endsWith("/$referencia"))
        assertNull(urlFotoPerfil("https://fotos.example.test/avatar.png"))
        assertNull(urlFotoPerfil("api/../../fuera.png"))
        assertNull(urlFotoPerfil("file:///data/local"))
        assertNull(urlFotoPerfil("content://galeria/foto"))
    }

    private class HistorialPrueba : HistorialApi {
        val envios = mutableListOf<CrearValoracionDto>()
        var falla = false
        private val base = HistorialDto(8_000_000_001L, false, "Curso", "Descripción", "Educación",
            "2026-12-16T14:05:00", "Pablo", "Sanz", null, null)
        private var datos = listOf(base, base.copy(idServicio = 3, prestado = true, nombre = "Luisa",
            apellidos = "Díaz Pérez"), base.copy(idServicio = 2, fechaServicio = null))

        override suspend fun historial() = datos

        override suspend fun valorar(datos: CrearValoracionDto): ValoracionDto {
            if (falla) throw IOException()
            envios += datos
            this.datos = this.datos.map {
                if (it.idServicio == datos.idServicio) it.copy(puntuacion = datos.puntuacion) else it
            }
            return valoracion(datos.idServicio)
        }

        override suspend fun valoracion(idServicio: Long) =
            ValoracionDto(idServicio, datos.single { it.idServicio == idServicio }.puntuacion)
    }
}
