package com.marponlac.logolling.data

import com.marponlac.logolling.data.remote.api.HistorialApi
import com.marponlac.logolling.data.repository.HistorialRepository
import kotlinx.coroutines.test.runTest
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class HistorialRepositoryTest {
    private val servidor = MockWebServer()
    private lateinit var repositorio: HistorialRepository

    @Before
    fun preparar() {
        servidor.start()
        val api = Retrofit.Builder().baseUrl(servidor.url("/"))
            .addConverterFactory(GsonConverterFactory.create()).build().create(HistorialApi::class.java)
        repositorio = HistorialRepository(api)
    }

    @After fun cerrar() = servidor.shutdown()

    @Test
    fun consultaPrivadaYReintentoRecuperanLaNotaExistenteSinCrearOtra() = runTest {
        servidor.enqueue(MockResponse().setBody("""
            [{"idServicio":8000000000,"prestado":false,"titulo":"Francés","descripcion":"Clases",
              "categoria":"Idiomas","fechaServicio":null,"nombre":"Sara","apellidos":"Ruiz Ríos",
              "fotoPerfil":"/fotos/15","puntuacion":null}]
        """.trimIndent()))
        val servicio = repositorio.cargar().single()
        assertEquals("/api/servicios/historial", servidor.takeRequest().path)
        assertEquals("Sara Ruiz Ríos", servicio.nombreCompleto)
        assertTrue(servicio.puedeValorar)
        servidor.enqueue(MockResponse().setResponseCode(409))
        servidor.enqueue(MockResponse().setBody("""{"idServicio":8000000000,"puntuacion":4}"""))
        assertEquals(4, repositorio.valorar(servicio.idServicio, 4))
        val envio = servidor.takeRequest()
        assertEquals("POST", envio.method)
        assertEquals("/api/valoraciones", envio.path)
        assertEquals("""{"idServicio":8000000000,"puntuacion":4}""", envio.body.readUtf8())
        assertEquals("/api/valoraciones/8000000000", servidor.takeRequest().path)
    }

    @Test
    fun noConfundeUnPermisoDenegadoNiOtroIdConUnEnvioCorrecto() = runTest {
        servidor.enqueue(MockResponse().setResponseCode(403))
        val error = runCatching { repositorio.valorar(8L, 3) }.exceptionOrNull()
        assertEquals(403, (error as HttpException).code())
        servidor.enqueue(MockResponse().setBody("""{"idServicio":9,"puntuacion":3}"""))
        assertTrue(runCatching { repositorio.valorar(8L, 3) }.isFailure)
        assertEquals(2, servidor.requestCount)
    }
}
