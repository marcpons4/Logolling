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

    @Test
    fun rechazaBusquedasDeMasDe200Caracteres() = runTest(dispatcher) {
        val vm = crearViewModel()
        advanceUntilIdle()
        vm.buscarPublicaciones("a".repeat(200))
        advanceUntilIdle()
        vm.buscarPublicaciones("b".repeat(201))
        advanceUntilIdle()
        assertEquals("a".repeat(200), vm.estado.value.textoBusqueda)
        assertEquals(2, api.consultas.size)
    }

    @Test
    fun detallePorIdPermiteReintentarSinCambiarLaBusqueda() = runTest(dispatcher) {
        api.detalle = { throw IOException("Sin conexión") }
        val vm = crearViewModel()
        vm.buscarPublicaciones("java")
        vm.seleccionarCategoria(3)
        advanceUntilIdle()

        vm.cargarDetalle(9)
        assertEquals(EstadoDetalle(9), vm.estado.value.detalle)
        advanceUntilIdle()
        assertNotNull(vm.estado.value.detalle?.error)
        api.detalle = { publicacion(it).copy(titulo = "Actualizado") }

        vm.cargarDetalle(9)
        advanceUntilIdle()
        assertEquals(9L, vm.estado.value.detalle?.publicacion?.id)
        assertEquals("Actualizado", vm.estado.value.detalle?.publicacion?.titulo)
        assertNull(vm.estado.value.detalle?.error)

        vm.cerrarDetalle()
        assertNull(vm.estado.value.detalle)
        assertEquals("java", vm.estado.value.textoBusqueda)
        assertEquals(3, vm.estado.value.categoriaSeleccionada)
        assertEquals(1, api.consultas.size)
    }

    @Test
    fun cierraDetalleYDescartaLaPeticionEnCurso() = runTest(dispatcher) {
        var cancelada = false
        api.detalle = {
            try {
                awaitCancellation()
            } finally {
                cancelada = true
            }
        }
        val vm = crearViewModel()
        vm.cargarDetalle(1)
        runCurrent()
        vm.cerrarDetalle()
        advanceUntilIdle()
        assertTrue(cancelada)
        assertNull(vm.estado.value.detalle)
    }

    @Test
    fun errorEnSegundaPaginaConservaElementosYPermiteReintentar() = runTest(dispatcher) {
        api.publicaciones = { _, _, pagina ->
            if (pagina == 1) throw IOException("Sin conexión")
            PaginaPublicacionesDto(listOf(publicacion(1)), pagina, true)
        }
        val vm = crearViewModel()
        advanceUntilIdle()
        vm.cargarSiguientePagina()
        advanceUntilIdle()
        assertNotNull(vm.estado.value.error)
        assertEquals(listOf(1L), vm.estado.value.publicaciones.map { it.id })

        api.publicaciones = { _, _, pagina ->
            PaginaPublicacionesDto(listOf(publicacion(1), publicacion(2)), pagina, false)
        }
        vm.cargarSiguientePagina()
        advanceUntilIdle()
        assertEquals(listOf(0, 1, 1), api.consultas.map { it.third })
        assertEquals(listOf(1L, 2L), vm.estado.value.publicaciones.map { it.id })
        assertNull(vm.estado.value.error)
    }

    private class ApiDePrueba : CatalogoApi {
        val consultas = mutableListOf<Triple<String?, Int?, Int>>()
        var detalle: suspend (Long) -> PublicacionDto = { publicacion(it) }
        var publicaciones: suspend (String?, Int?, Int) -> PaginaPublicacionesDto = { _, _, pagina ->
            PaginaPublicacionesDto(emptyList(), pagina, false)
        }

        override suspend fun obtenerCategorias() = Response.success(listOf<TipoServicioDto?>(TipoServicioDto(3, "Tecnología", "tecnologia")))
        override suspend fun obtenerPublicacion(id: Long) = Response.success(detalle(id))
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
