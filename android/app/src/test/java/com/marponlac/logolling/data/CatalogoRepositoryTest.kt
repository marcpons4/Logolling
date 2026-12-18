package com.marponlac.logolling.data

import com.marponlac.logolling.data.model.EstadoPublicacion
import com.marponlac.logolling.data.remote.RetrofitClient
import com.marponlac.logolling.data.repository.CatalogoRepository
import com.marponlac.logolling.data.repository.ErrorCatalogo
import kotlinx.coroutines.test.runTest
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class CatalogoRepositoryTest {
    private val servidor = MockWebServer()
    private lateinit var repositorio: CatalogoRepository

    @Before
    fun preparar() {
        servidor.start()
        repositorio = CatalogoRepository(RetrofitClient.crearCatalogo(servidor.url("/").toString()))
    }

    @After
    fun cerrar() {
        servidor.shutdown()
    }

    @Test
    fun convierteCategoriasYPublicacionesYEnviaFiltros() = runTest {
        servidor.enqueue(MockResponse().setBody("""[{"id":3,"nombre":"Tecnología","icono":"tecnologia"}]"""))
        assertEquals("Tecnología", repositorio.obtenerCategorias().single().nombre)
        assertEquals("/api/tipos-servicio", servidor.takeRequest().path)

        servidor.enqueue(MockResponse().setBody("""
            {"elementos":[{"id":8000000000,"idUsuario":9000000000,
               "tiposServicio":[{"id":3,"nombre":"Tecnología","icono":"tecnologia"},{"id":7,"nombre":"Idiomas","icono":"idiomas"}],
              "titulo":"Java","descripcion":"Clases","imagen":null,"modalidad":"ONLINE",
              "ubicacion":null,"estado":"ACTIVA"}],"pagina":1,"haySiguiente":true}
        """.trimIndent()))
        val resultado = repositorio.obtenerPublicaciones("Java & Kotlin", listOf(3, 7), 1, 20, semilla = 42L)
        val publicacion = resultado.elementos.single()
        assertEquals(8_000_000_000L, publicacion.id)
        assertEquals(9_000_000_000L, publicacion.idUsuario)
        assertEquals(EstadoPublicacion.ACTIVA, publicacion.estado)
        assertEquals(listOf(3, 7), publicacion.tiposServicio.map { it.id })
        assertNull(publicacion.imagen)
        assertTrue(resultado.haySiguiente)
        val url = requireNotNull(servidor.takeRequest().requestUrl)
        assertEquals("/api/publicaciones", url.encodedPath)
        assertEquals("Java & Kotlin", url.queryParameter("texto"))
        assertEquals(listOf("3", "7"), url.queryParameterValues("categoria"))
        assertEquals("42", url.queryParameter("semilla"))
        assertEquals("1", url.queryParameter("pagina"))
        assertEquals("20", url.queryParameter("limite"))
    }

    @Test
    fun diferenciaListaVaciaRespuestaIncorrectaYErrorHttp() = runTest {
        servidor.enqueue(MockResponse().setBody("""{"elementos":[],"pagina":0,"haySiguiente":false}"""))
        assertTrue(repositorio.obtenerPublicaciones(null, emptyList(), 0, 20).elementos.isEmpty())

        servidor.enqueue(MockResponse().setBody("""{"elementos":[],"pagina":1,"haySiguiente":false}"""))
        assertTrue(runCatching { repositorio.obtenerPublicaciones(null, emptyList(), 0, 20) }
            .exceptionOrNull() is ErrorCatalogo.Respuesta)

        servidor.enqueue(MockResponse().setBody("""[{"id":3,"nombre":"Incompleto"}]"""))
        assertTrue(runCatching { repositorio.obtenerCategorias() }.exceptionOrNull() is ErrorCatalogo.Respuesta)

        servidor.enqueue(MockResponse().setResponseCode(204))
        assertTrue(runCatching { repositorio.obtenerCategorias() }.exceptionOrNull() is ErrorCatalogo.Respuesta)

        servidor.enqueue(MockResponse().setResponseCode(404))
        val error = runCatching { repositorio.obtenerPublicacion(42) }.exceptionOrNull()
        assertEquals(404, (error as ErrorCatalogo.Http).codigo)
    }
}
