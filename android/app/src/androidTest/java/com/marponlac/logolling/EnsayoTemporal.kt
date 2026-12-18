package com.marponlac.logolling

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.marponlac.logolling.data.model.Modalidad
import com.marponlac.logolling.data.remote.*
import com.marponlac.logolling.data.remote.dto.*
import com.marponlac.logolling.ui.navigation.LogollingConSesion
import com.marponlac.logolling.ui.theme.LogollingTheme
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.Test

class EnsayoTemporal {
    @get:Rule val compose=createComposeRule()
    @Test fun abrirServicioYCompletarDesdeChat() {
        check(BuildConfig.API_URL=="http://127.0.0.1:18571/")
        fun cuenta(nombre:String)= runBlocking {
            val clave="Aa1!" + java.util.UUID.randomUUID().toString()
            RetrofitClient.auth.registro(RegistroDto(nombre,"Ensayo",nombre+"@example.test",clave)).token
        }
        val propietaria=cuenta("Propietaria")
        val cliente=cuenta("Usuario")
        val autor=runBlocking { SesionLogolling.verificar(propietaria,BuildConfig.API_URL) }
        runBlocking {
            autor.intercambio.guardar(
                null,
                Oferta("Guitarra ensayo", "Intercambio en el barrio", listOf(1), Modalidad.PRESENCIAL, "Madrid")
            )
            SesionLogolling.conectar(cliente)
        }
        compose.setContent {LogollingTheme {LogollingConSesion()}}
        fun esperar(texto:String) {
            compose.waitUntil(20000) {compose.onAllNodesWithText(texto).fetchSemanticsNodes().isNotEmpty()}
        }
        fun pulsar(texto:String) {
            esperar(texto)
            val nodo=compose.onAllNodesWithText(texto).onFirst(); runCatching { nodo.performScrollTo() }; nodo.performClick()
        }
        pulsar("Guitarra ensayo")
        pulsar("Solicitar servicio")
        esperar("Solicitud enviada. Esperando respuesta.")
        val acuerdo=runBlocking {
            val c=autor.mensajes.conversaciones().single()
            autor.intercambio.acuerdo(c.idConversacion!!)!!
        }
        runBlocking { autor.intercambio.cambiar(acuerdo.idServicio,"ACEPTADO") }
        pulsar("Confirmar")
        pulsar("Confirmar finalización")
        esperar("Esperando a la otra persona")
        runBlocking { autor.intercambio.cambiar(acuerdo.idServicio,"COMPLETADO") }
        pulsar("Ver historial")
        esperar("Utilizados")
    }
}
