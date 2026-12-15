package com.marponlac.logolling

import androidx.compose.runtime.*
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.marponlac.logolling.data.model.*
import com.marponlac.logolling.ui.components.Mytarjetapubli
import com.marponlac.logolling.ui.components.NavigationBarLogolling
import com.marponlac.logolling.ui.navigation.Destino
import com.marponlac.logolling.data.remote.api.CatalogoApi
import com.marponlac.logolling.data.remote.dto.*
import com.marponlac.logolling.data.repository.CatalogoRepository
import com.marponlac.logolling.ui.navigation.NavegacionLogolling
import com.marponlac.logolling.viewmodel.CatalogoViewModel
import retrofit2.Response
import org.junit.Rule
import org.junit.Test

class CatalogoComposeTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun soloSeSeleccionaElDestinoPulsado() {
        compose.setContent {
            var destino by remember { mutableStateOf(Destino.INICIO) }
            NavigationBarLogolling(destino, { destino = it })
        }
        Destino.entries.forEach {
            compose.onNodeWithText(it.nombre).performClick().assertIsSelected()
            compose.onAllNodes(isSelected()).assertCountEquals(1)
        }
    }

    @Test
    fun tarjetaReorganizaImagenBanderonYMarcador() {
        val publicacion = Publicacion(
            1, 2, TipoServicio(3, "Tecnología", "tecnologia"), "Java", "Clases",
            null, Modalidad.ONLINE, null, EstadoPublicacion.ACTIVA
        )
        var imagen by mutableStateOf<String?>(null)
        var estado by mutableStateOf(EstadoDisponibilidad.DISPONIBLE)
        compose.setContent {
            var favorito by remember { mutableStateOf(false) }
            Mytarjetapubli(publicacion.copy(imagen = imagen), favorito, { favorito = !favorito },
                disponibilidad = estado)
        }
        compose.onNodeWithText("Java").assertIsDisplayed()
        compose.onNodeWithContentDescription("Java").assertDoesNotExist()
        compose.onNodeWithContentDescription("Disponible").assertIsDisplayed()
        compose.onNodeWithContentDescription("Añadir a favoritos").performClick()
        compose.onNodeWithContentDescription("Quitar de favoritos").performClick()
        compose.onNodeWithContentDescription("Añadir a favoritos").assertIsDisplayed()
        compose.runOnIdle {
            imagen = "android.resource://com.marponlac.logolling/${R.drawable.ic_inicio}"
            estado = EstadoDisponibilidad.PREGUNTAR
        }
        compose.onNodeWithContentDescription("Java").assertIsDisplayed()
        compose.onNodeWithContentDescription("Preguntar").assertIsDisplayed()
        compose.runOnIdle { estado = EstadoDisponibilidad.NO_DISPONIBLE }
        compose.onNodeWithContentDescription("No disponible").assertIsDisplayed()
    }

    @Test
    fun comparteBusquedaCategoriaYFavoritosEntrePantallas() {
        val categoria = TipoServicioDto(3, "Tecnología", "tecnologia")
        val ficha = PublicacionDto(1, 2, categoria, "Java", "Clases", null,
            Modalidad.ONLINE, null, EstadoPublicacion.ACTIVA)
        val api = object : CatalogoApi {
            override suspend fun obtenerCategorias() = Response.success(listOf<TipoServicioDto?>(categoria))
            override suspend fun obtenerPublicacion(id: Long) = Response.success(ficha)
            override suspend fun obtenerDisponibilidad(id: Long) = Response.success(
                DisponibilidadDto(1, "10:00", "Europe/Madrid", EstadoDisponibilidad.DISPONIBLE)
            )
            override suspend fun obtenerPublicaciones(
                texto: String?, categoria: Int?, pagina: Int, limite: Int
            ) = Response.success(PaginaPublicacionesDto(
                if (texto == "jav" && categoria == 3) listOf(ficha) else emptyList(), 0, false
            ))
        }
        compose.setContent {
            val vm = remember { CatalogoViewModel(CatalogoRepository(api)) }
            NavegacionLogolling(vm)
        }
        compose.onNodeWithText("Tecnología").performClick()
        compose.onNode(hasSetTextAction()).performTextInput("jav")
        compose.waitUntil(5000) { compose.onAllNodesWithText("Java").fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithContentDescription("Añadir a favoritos").performClick()
        compose.onNodeWithText("Favorito").performClick()
        compose.onNodeWithText("Java").assertIsDisplayed()
        compose.onNodeWithContentDescription("Quitar de favoritos").performClick()
        compose.onNodeWithText("Todavía no tienes favoritos").assertIsDisplayed()
        compose.onNodeWithText("Inicio").performClick()
        compose.onNodeWithText("jav").assertIsDisplayed()
        compose.onNodeWithContentDescription("Añadir a favoritos").assertIsDisplayed()
    }
}
