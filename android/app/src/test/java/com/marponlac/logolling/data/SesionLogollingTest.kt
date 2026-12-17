package com.marponlac.logolling.data

import com.marponlac.logolling.data.remote.RetrofitClient
import com.marponlac.logolling.data.remote.SesionLogolling
import kotlinx.coroutines.test.runTest
import okhttp3.Request
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.Assert.*
import org.junit.Test
import retrofit2.HttpException

class SesionLogollingTest {
    @Test
    fun usaLaIdentidadDelServidorYComparteElJwt() = runTest {
        MockWebServer().use { api ->
            api.enqueue(MockResponse().setBody("""{"idUsuario":8000000012}"""))
            api.enqueue(MockResponse().setBody("[]"))
            api.enqueue(MockResponse().setBody("[]"))
            val sesion = SesionLogolling.verificar("prueba", api.url("/").toString())
            assertEquals(8_000_000_012L, sesion.idUsuario)
            sesion.mensajes.conversaciones()
            sesion.historial.historial()
            for (ruta in listOf("usuarios/me", "conversaciones", "servicios/historial")) {
                val peticion = api.takeRequest()
                assertEquals("/api/$ruta", peticion.path)
                assertEquals("Bearer prueba", peticion.getHeader("Authorization"))
            }
        }
    }

    @Test
    fun rechazaJwtInvalidoYNoLoEnviaAFotosExternas() = runTest {
        MockWebServer().use { api ->
            api.enqueue(MockResponse().setResponseCode(401))
            val url = api.url("/").toString()
            val error = runCatching { SesionLogolling.verificar("invalido", url) }.exceptionOrNull()
            assertEquals(401, (error as HttpException).code())
            val cliente = RetrofitClient.clienteSesion(url, "privado")
            MockWebServer().use { fotos ->
                fotos.enqueue(MockResponse())
                cliente.newCall(Request.Builder().url(fotos.url("/api/avatar")).build()).execute().close()
                assertNull(fotos.takeRequest().getHeader("Authorization"))
            }
        }
    }
}
