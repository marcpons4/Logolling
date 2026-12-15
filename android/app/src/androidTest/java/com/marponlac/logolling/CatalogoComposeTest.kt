package com.marponlac.logolling

import androidx.compose.runtime.*
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.espresso.Espresso.closeSoftKeyboard
import org.junit.Assert.assertEquals
import com.marponlac.logolling.data.model.*
import com.marponlac.logolling.ui.components.Mytarjetapubli
import com.marponlac.logolling.ui.components.NavigationBarLogolling
import com.marponlac.logolling.ui.navigation.Destino
import com.marponlac.logolling.data.remote.api.CatalogoApi
import com.marponlac.logolling.data.remote.dto.*
import com.marponlac.logolling.data.repository.CatalogoRepository
import com.marponlac.logolling.ui.navigation.NavegacionLogolling
import com.marponlac.logolling.ui.theme.LogollingTheme
import com.marponlac.logolling.viewmodel.CatalogoViewModel
import retrofit2.Response
import org.junit.Rule
import org.junit.Test
import java.io.IOException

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
                disponibilidad = estado, mostrarImagenServicio = true)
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
    fun comparteElCatalogoYPermiteBuscarFavoritosPorSeparado() {
        abrirApp()
        compose.onNodeWithContentDescription("Tecnología").performClick()
        compose.onNodeWithText("Ubicación no disponible").assertIsNotEnabled()
        compose.onNode(hasSetTextAction()).performTextInput("jav")
        esperarTexto("Java")
        compose.onNodeWithContentDescription("Añadir a favoritos").performClick()
        compose.onNodeWithText("Java actualizado").assertDoesNotExist()

        compose.onNodeWithText("Favorito").performClick()
        compose.onNode(hasSetTextAction()).performTextInput("kotlin")
        compose.onNodeWithText("Sin resultados").assertIsDisplayed()
        compose.onNode(hasSetTextAction()).performTextClearance()
        compose.onNodeWithText("Java").performClick()
        esperarTexto("Java actualizado")
        compose.onNodeWithContentDescription("Volver").performClick()
        compose.onNodeWithContentDescription("Quitar de favoritos").performClick()
        compose.onNodeWithText("Todavía no tienes favoritos").assertIsDisplayed()

        compose.onNode(
            hasText("Buscar") and SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Tab)
        ).performClick()
        compose.onNodeWithText("jav").assertIsDisplayed()
        compose.onNodeWithText("Tecnología").assertIsDisplayed()
        compose.onNodeWithContentDescription("Añadir a favoritos").assertIsDisplayed()
        compose.onNode(hasSetTextAction()).performTextClearance()
        esperarTexto("Sin resultados")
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
    fun detalleInformaDelErrorYReintentaEnLaMismaPantalla() {
        val api = ApiCompose()
        api.fallaDetalle = true
        abrirApp(api)
        esperarTexto("Java")
        compose.onNodeWithText("Java").performClick()
        esperarTexto("No se pudo conectar con Logolling")
        compose.runOnIdle { api.fallaDetalle = false }
        compose.onNodeWithText("Reintentar").performClick()
        esperarTexto("Java actualizado")
        compose.onNodeWithContentDescription("Volver").performClick()
        compose.onNodeWithText("Java").assertIsDisplayed()
    }

    @Test
    fun vuelveDelDetalleDeBuscarALaMismaPosicionDelListado() {
        abrirApp(ApiCompose(cantidad = 12))
        compose.onNode(
            hasText("Buscar") and SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Tab)
        ).performClick()
        esperarTexto("Servicio 1")
        compose.onNode(hasScrollToIndexAction()).performScrollToIndex(7)
        val tarjeta = compose.onNodeWithText("Servicio 8")
        val posicion = tarjeta.fetchSemanticsNode().boundsInRoot.top
        tarjeta.performClick()
        esperarTexto("Servicio 8 actualizado")
        compose.onNodeWithContentDescription("Volver").performClick()
        tarjeta.assertIsDisplayed()
        assertEquals(posicion, tarjeta.fetchSemanticsNode().boundsInRoot.top, 1f)
    }

    @Test
    fun misPublicacionesConservaElBorradorYLaFranjaAlCancelar() {
        abrirApp()
        compose.onNodeWithText("Usuario").performClick()
        compose.onNodeWithText("Mis publicaciones").performClick()
        compose.onNodeWithContentDescription("Añadir publicación").performClick()
        compose.onNodeWithText("Crear").performScrollTo().performClick()
        compose.onNodeWithText("Introduce un título.").performScrollTo().assertIsDisplayed()

        compose.onNodeWithContentDescription("Título").performScrollTo().performTextInput("Mi servicio")
        closeSoftKeyboard()
        val franja = compose.onNodeWithContentDescription("L 08:00")
        franja.performScrollTo().performClick()
        franja.assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Disponible"))
        compose.onNodeWithText("Cancelar").performScrollTo().performClick()
        compose.onNodeWithText("Mis publicaciones").assertIsDisplayed()
        compose.onNodeWithContentDescription("Añadir publicación").performClick()
        compose.onNodeWithText("Mi servicio").performScrollTo().assertIsDisplayed()
        franja.performScrollTo()
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Disponible"))
    }

    @Test
    fun eliminarUnaPublicacionPropiaRequiereConfirmacionYRespuesta() {
        val api = ApiCompose()
        var intentos = 0
        abrirApp(api, cargarPropias = { listOf(api.ficha.aModelo()) }, eliminar = {
            intentos++
            if (intentos == 1) throw IOException("Sin conexión")
        })
        compose.onNodeWithText("Usuario").performClick()
        compose.onNodeWithText("Mis publicaciones").performClick()
        esperarTexto("Java")
        compose.onNodeWithText("Java").performClick()
        esperarTexto("Java actualizado")
        compose.onNodeWithContentDescription("Volver").performClick()
        compose.onNodeWithContentDescription("Eliminar publicación").performClick()
        compose.onNodeWithText("Cancelar").performClick()
        compose.onNodeWithText("Java").assertIsDisplayed()

        compose.onNodeWithContentDescription("Eliminar publicación").performClick()
        compose.onNodeWithText("Eliminar", substring = false).performClick()
        esperarTexto("No se pudo eliminar la publicación.")
        compose.onNodeWithText("Java").assertExists()
        compose.onNodeWithText("Reintentar").performClick()
        esperarTexto("Todavía no tienes publicaciones")
    }

    private fun esperarTexto(texto: String) {
        compose.waitUntil(5_000) { compose.onAllNodesWithText(texto).fetchSemanticsNodes().isNotEmpty() }
    }

    private fun abrirApp(
        api: ApiCompose = ApiCompose(),
        cargarPropias: (suspend () -> List<Publicacion>)? = null,
        eliminar: (suspend (Long) -> Unit)? = null
    ) {
        compose.setContent {
            val vm = remember { CatalogoViewModel(CatalogoRepository(api)) }
            LogollingTheme {
                NavegacionLogolling(vm, cargarPropias = cargarPropias, eliminarPropia = eliminar)
            }
        }
    }

    private class ApiCompose(private val cantidad: Int = 1) : CatalogoApi {
        val categoria = TipoServicioDto(3, "Tecnología", "tecnologia")
        val ficha = PublicacionDto(1, 2, categoria, "Java", "Clases", null,
            Modalidad.ONLINE, null, EstadoPublicacion.ACTIVA)
        var fallaDetalle = false
        var fallaCatalogo = false

        override suspend fun obtenerCategorias(): Response<List<TipoServicioDto?>> {
            if (fallaCatalogo) throw IOException("Sin conexión")
            return Response.success(listOf(categoria))
        }
        override suspend fun obtenerPublicacion(id: Long): Response<PublicacionDto> {
            if (fallaDetalle) throw IOException("Sin conexión")
            return Response.success(publicacion(id).let { it.copy(titulo = "${it.titulo} actualizado") })
        }

        override suspend fun obtenerDisponibilidad(id: Long) = Response.success(
            DisponibilidadDto(1, "10:00", "Europe/Madrid", EstadoDisponibilidad.DISPONIBLE)
        )

        override suspend fun obtenerPublicaciones(
            texto: String?, categoria: Int?, pagina: Int, limite: Int
        ): Response<PaginaPublicacionesDto> {
            if (fallaCatalogo) throw IOException("Sin conexión")
            val resultados = if ((texto == "jav" && categoria == 3) || (texto == null && categoria == null)) {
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
