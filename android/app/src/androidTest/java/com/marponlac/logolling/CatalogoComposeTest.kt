package com.marponlac.logolling

import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import com.marponlac.logolling.ui.components.Favorito
import com.marponlac.logolling.ui.components.TarjetaCategoria
import com.marponlac.logolling.ui.theme.Primario
import org.junit.Assert.assertTrue
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.marponlac.logolling.data.model.*
import com.marponlac.logolling.ui.components.TarjetaPublicacion
import com.marponlac.logolling.ui.components.NavigationBarLogolling
import com.marponlac.logolling.ui.navigation.Destino
import com.marponlac.logolling.data.remote.api.CatalogoApi
import com.marponlac.logolling.data.remote.dto.*
import com.marponlac.logolling.data.repository.CatalogoRepository
import com.marponlac.logolling.ui.navigation.NavegacionLogolling
import com.marponlac.logolling.ui.theme.LogollingTheme
import com.marponlac.logolling.viewmodel.CatalogoViewModel
import retrofit2.Response
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import java.io.IOException

class CatalogoComposeTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun losIconosDeCategoriaSeDibujanYSeInviertenAlSeleccionar() {
        var clave by mutableStateOf("animales")
        compose.setContent {
            var seleccionada by remember(clave) { mutableStateOf(false) }
            TarjetaCategoria(TipoServicio(1, "Categoría", clave), seleccionada) {
                seleccionada = !seleccionada
            }
        }
        val tarjeta = compose.onNodeWithContentDescription("Categoría")
        fun comprobarTinta(color: Color) {
            val imagen = tarjeta.captureToImage().toPixelMap()
            // La mitad superior contiene el icono y deja fuera el texto de la etiqueta.
            val visible = (imagen.height / 6 until imagen.height / 2).any { y ->
                (imagen.width / 4 until imagen.width * 3 / 4).any { x -> imagen[x, y] == color }
            }
            assertTrue("Icono de $clave con el color esperado", visible)
        }
        for (id in listOf("animales", "cocina", "deporte", "educacion", "idiomas", "jardineria",
            "manual", "musica", "reparaciones", "tecnologia", "desconocido")) {
            compose.runOnIdle { clave = id }
            comprobarTinta(Color.White)
            tarjeta.performClick().assertIsSelected()
            comprobarTinta(Primario)
        }
    }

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
            1, 2, listOf(TipoServicio(3, "Tecnología", "tecnologia")), "Java", "Clases",
            null, Modalidad.ONLINE, null, EstadoPublicacion.ACTIVA
        )
        var imagen by mutableStateOf<String?>(null)
        var estado by mutableStateOf(EstadoDisponibilidad.DISPONIBLE)
        compose.setContent {
            var favorito by remember { mutableStateOf(false) }
            TarjetaPublicacion(
                publicacion.copy(imagen = imagen),
                modifier = Modifier.testTag("tarjeta"),
                disponibilidad = estado,
            ) {
                Favorito(favorito) { favorito = !favorito }
            }
        }
        val tarjeta = compose.onNodeWithTag("tarjeta")
        val altoSinImagen = tarjeta.fetchSemanticsNode().boundsInRoot.height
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
        val foto = compose.onNodeWithContentDescription("Java").assertIsDisplayed().fetchSemanticsNode().boundsInRoot
        val banderin = compose.onNodeWithContentDescription("Preguntar").assertIsDisplayed()
            .fetchSemanticsNode().boundsInRoot
        val ficha = tarjeta.fetchSemanticsNode().boundsInRoot
        assertTrue(ficha.height > altoSinImagen)
        assertTrue(foto.left > ficha.left && foto.right < ficha.right)
        assertTrue(foto.bottom < banderin.top && banderin.bottom <= ficha.bottom)
        compose.runOnIdle { estado = EstadoDisponibilidad.NO_DISPONIBLE }
        compose.onNodeWithContentDescription("No disponible").assertIsDisplayed()
        compose.runOnIdle { imagen = null }
        assertEquals(altoSinImagen, tarjeta.fetchSemanticsNode().boundsInRoot.height, 0f)
    }

    @Test
    fun categoriasYTarjetasMantienenElDestinoInicio() {
        abrirApp()
        val categoria = compose.onNodeWithContentDescription("Tecnología")
        categoria.performClick().assertIsSelected()
        compose.onNodeWithText("Inicio").assertIsSelected()
        categoria.performClick().assertIsNotSelected()
        esperarTexto("Java")
        compose.onNodeWithText("Java").performTouchInput { click() }
        compose.onNodeWithText("Inicio").assertIsSelected()
        compose.onNodeWithContentDescription("Añadir a favoritos").performClick()
        compose.onNodeWithText("Favorito").performClick()
        compose.onNodeWithText("Java").assertIsDisplayed()
        compose.onNodeWithContentDescription("Quitar de favoritos").performClick()
        esperarTexto("Todavía no tienes favoritos")
    }

    @Test
    fun reintentaCategoriasYPublicacionesSiFallaLaCargaInicial() {
        val api = ApiCompose().apply { fallaCatalogo = true }
        abrirApp(api)
        esperarTexto("No se pudo conectar con Logolling")
        compose.onAllNodesWithText("Reintentar").assertCountEquals(1)
        compose.runOnIdle { api.fallaCatalogo = false }
        compose.onNodeWithText("Reintentar").performClick()
        esperarTexto("Java")
        compose.onNodeWithContentDescription("Tecnología").assertIsDisplayed()
    }

    @Test
    fun buscarFiltraYConservaFavoritosAlCambiarDePestana() {
        abrirApp()
        compose.onNode(hasText("Buscar") and hasClickAction() and isSelectable()).performClick()
        compose.onNodeWithContentDescription("Buscar").performTextInput("jav")
        compose.onNodeWithText("Categoría").performClick()
        compose.onNodeWithText("Tecnología").performClick()
        compose.onNodeWithText("Listo").performClick()
        esperarTexto("Java")
        compose.onNodeWithContentDescription("Añadir a favoritos").performClick()
        compose.onNodeWithText("Favorito").performClick()
        compose.onNodeWithText("Java").assertIsDisplayed()
    }

    @Test
    fun lasSeccionesPrivadasMantienenLaBarraYSolicitanSesion() {
        abrirApp()
        compose.onNodeWithText("Mensajes").performClick()
        compose.onNodeWithText("Inicia sesión para consultar esta sección").assertIsDisplayed()
        compose.onNodeWithText("Usuario").performClick()
        compose.onNodeWithText("Historial de servicios").performClick()
        compose.onNodeWithText("Inicia sesión para consultar esta sección").assertIsDisplayed()
        compose.onNodeWithContentDescription("Volver").performClick()
        compose.onNodeWithText("Historial de servicios").assertHasClickAction()
        compose.onNodeWithText("Inicio").performClick().assertIsSelected()
    }

    private fun esperarTexto(texto: String) {
        compose.waitUntil(5_000) { compose.onAllNodesWithText(texto).fetchSemanticsNodes().isNotEmpty() }
    }

    private fun abrirApp(api: ApiCompose = ApiCompose()) {
        compose.setContent {
            val vm = remember { CatalogoViewModel(CatalogoRepository(api)) }
            LogollingTheme {
                NavegacionLogolling(vm)
            }
        }
    }

    private class ApiCompose(private val cantidad: Int = 1) : CatalogoApi {
        val categoria = TipoServicioDto(3, "Tecnología", "tecnologia")
        val ficha = PublicacionDto(1, 2, categoria, "Java", "Clases", null,
            Modalidad.ONLINE, null, EstadoPublicacion.ACTIVA)
        var fallaCatalogo = false

        override suspend fun obtenerCategorias(): Response<List<TipoServicioDto?>> {
            if (fallaCatalogo) throw IOException("Sin conexión")
            return Response.success(listOf(categoria))
        }
        override suspend fun obtenerPublicacion(id: Long) = Response.success(publicacion(id))

        override suspend fun obtenerDisponibilidad(id: Long) = Response.success(
            DisponibilidadDto(1, "10:00", "Europe/Madrid", EstadoDisponibilidad.DISPONIBLE)
        )

        override suspend fun obtenerPublicaciones(
            texto: String?, categorias: List<Int>, pagina: Int, limite: Int, semilla: Long?
        ): Response<PaginaPublicacionesDto> {
            if (fallaCatalogo) throw IOException("Sin conexión")
            val resultados = if ((texto == "jav" && 3 in categorias) || (texto == null && categorias.isEmpty())) {
                (1..cantidad).map { publicacion(it.toLong()) }
            } else {
                emptyList()
            }
            return Response.success(PaginaPublicacionesDto(resultados, pagina, false))
        }

        private fun publicacion(id: Long) =
            if (cantidad == 1) ficha else ficha.copy(id = id, titulo = "Servicio $id")
    }
}
