package com.marponlac.logolling.viewmodel

import androidx.lifecycle.ViewModelStore
import com.marponlac.logolling.data.model.EstadoPublicacion
import com.marponlac.logolling.data.model.Modalidad
import com.marponlac.logolling.data.remote.api.CatalogoApi
import com.marponlac.logolling.data.remote.dto.*
import com.marponlac.logolling.data.repository.CatalogoRepository
import kotlinx.coroutines.*
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import retrofit2.Response
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class CatalogoViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val store = ViewModelStore()
    private val api = ApiDePrueba()

    @Before
    fun preparar() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun cerrar() {
        store.clear()
        Dispatchers.resetMain()
    }

    private fun crearViewModel() = CatalogoViewModel(CatalogoRepository(api)).also { store.put("catalogo", it) }

    @Test
    fun cargaCategoriasYPaginaSinPeticionesDuplicadas() = runTest(dispatcher) {
        api.publicaciones = { _, _, pagina ->
            delay(10)
            PaginaPublicacionesDto(listOf(publicacion((pagina + 1).toLong())), pagina, pagina == 0)
        }
        val vm = crearViewModel()
        assertTrue(vm.estado.value.cargando)
        advanceUntilIdle()
        assertEquals("Tecnología", vm.estado.value.categorias.single().nombre)
        assertEquals(listOf(1L), vm.estado.value.publicaciones.map { it.id })

        vm.cargarSiguientePagina()
        vm.cargarSiguientePagina()
        assertTrue(vm.estado.value.cargandoSiguiente)
        advanceUntilIdle()
        assertEquals(listOf(1L, 2L), vm.estado.value.publicaciones.map { it.id })
        assertEquals(listOf(0, 1), api.consultas.map { it.third })
        assertFalse(vm.estado.value.haySiguiente)
    }

    @Test
    fun cancelaBusquedaAnteriorYCombinaLosFiltrosVigentes() = runTest(dispatcher) {
        var cancelada = false
        api.publicaciones = { texto, _, pagina ->
            if (texto == "ja") {
                try {
                    awaitCancellation()
                } finally {
                    cancelada = true
                }
            }
            PaginaPublicacionesDto(emptyList(), pagina, false)
        }
        val vm = crearViewModel()
        runCurrent()
        vm.buscarPublicaciones("j")
        vm.buscarPublicaciones("ja")
        advanceTimeBy(300)
        runCurrent()
        vm.buscarPublicaciones("java")
        vm.seleccionarCategoria(3)
        advanceUntilIdle()
        assertTrue(cancelada)
        assertEquals(listOf(null, "ja", "java"), api.consultas.map { it.first })
        assertEquals(Triple("java", 3, 0), api.consultas.last())
        assertTrue(vm.estado.value.sinResultados)
        assertNull(vm.estado.value.error)
    }

    @Test
    fun muestraErrorDeRedYPermiteRecargar() = runTest(dispatcher) {
        api.publicaciones = { _, _, _ -> throw IOException("Sin conexión") }
        val vm = crearViewModel()
        advanceUntilIdle()
        assertFalse(vm.estado.value.cargando)
        assertFalse(vm.estado.value.sinResultados)
        assertNotNull(vm.estado.value.error)

        api.publicaciones = { _, _, pagina -> PaginaPublicacionesDto(emptyList(), pagina, false) }
        vm.recargar()
        advanceUntilIdle()
        assertNull(vm.estado.value.error)
        assertTrue(vm.estado.value.sinResultados)
    }

    @Test
    fun borrarTextoConservaCategoriaYRespetaLos300ms() = runTest(dispatcher) {
        val vm = crearViewModel()
        vm.seleccionarCategoria(3)
        advanceUntilIdle()
        vm.buscarPublicaciones("java")
        advanceTimeBy(299)
        assertNull(api.consultas.last().first)
        vm.buscarPublicaciones("jav")
        advanceTimeBy(299)
        assertNull(api.consultas.last().first)
        advanceTimeBy(1)
        runCurrent()
        assertEquals(Triple("jav", 3, 0), api.consultas.last())
        vm.buscarPublicaciones("")
        advanceUntilIdle()
        assertEquals(Triple(null, 3, 0), api.consultas.last())
    }

    @Test
    fun favoritosSobrevivenAlFiltroYSeEliminanPorId() = runTest(dispatcher) {
        val vm = crearViewModel()
        val elemento = publicacion(7).aModelo()
        vm.alternarFavorito(elemento)
        vm.seleccionarCategoria(3)
        advanceUntilIdle()
        assertEquals(elemento, vm.estado.value.favoritos[7L])
        vm.alternarFavorito(elemento.copy(titulo = "Nuevo título"))
        assertTrue(vm.estado.value.favoritos.isEmpty())
    }

    private class ApiDePrueba : CatalogoApi {
        val consultas = mutableListOf<Triple<String?, Int?, Int>>()
        var publicaciones: suspend (String?, Int?, Int) -> PaginaPublicacionesDto = { _, _, pagina ->
            PaginaPublicacionesDto(emptyList(), pagina, false)
        }

        override suspend fun obtenerCategorias() = Response.success(listOf<TipoServicioDto?>(TipoServicioDto(3, "Tecnología", "tecnologia")))
        override suspend fun obtenerPublicacion(id: Long) = Response.success(publicacion(id))
        override suspend fun obtenerDisponibilidad(id: Long): Response<DisponibilidadDto> = Response.success(null)

        override suspend fun obtenerPublicaciones(texto: String?, categoria: Int?, pagina: Int, limite: Int): Response<PaginaPublicacionesDto> {
            consultas += Triple(texto, categoria, pagina)
            return Response.success(publicaciones(texto, categoria, pagina))
        }
    }

    companion object {
        private fun publicacion(id: Long) = PublicacionDto(
            id, 1L, TipoServicioDto(3, "Tecnología", "tecnologia"), "Java", "Clases",
            null, Modalidad.ONLINE, null, EstadoPublicacion.ACTIVA
        )
    }
}
