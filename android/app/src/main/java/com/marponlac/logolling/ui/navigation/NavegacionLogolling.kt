package com.marponlac.logolling.ui.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.marponlac.logolling.R
import com.marponlac.logolling.data.model.BorradorPublicacion
import com.marponlac.logolling.data.model.Publicacion
import com.marponlac.logolling.ui.components.NavigationBarLogolling
import com.marponlac.logolling.ui.screens.*
import com.marponlac.logolling.viewmodel.CatalogoViewModel

enum class Destino(val nombre: String, val icono: Int) {
    INICIO("Inicio", R.drawable.ic_inicio),
    BUSCAR("Buscar", R.drawable.ic_buscar),
    MENSAJES("Mensajes", R.drawable.ic_mensajes),
    FAVORITO("Favorito", R.drawable.ic_favorito),
    USUARIO("Usuario", R.drawable.ic_usuario)
}

private enum class SeccionUsuario { PUBLICACIONES, CREAR }

@Composable
fun NavegacionLogolling(
    vm: CatalogoViewModel = viewModel(factory = CatalogoViewModel.Factory),
    fotoUsuario: String? = null,
    cargarPropias: (suspend () -> List<Publicacion>)? = null,
    eliminarPropia: (suspend (Long) -> Unit)? = null,
    crearPublicacion: (suspend (BorradorPublicacion) -> Unit)? = null,
    contactar: ((Publicacion) -> Unit)? = null,
    perfil: @Composable (Modifier, () -> Unit) -> Unit = { modifier, abrirMisPublicaciones ->
        UsuarioScreen(modifier, abrirMisPublicaciones)
    }
) {
    val estado by vm.estado.collectAsStateWithLifecycle()
    var actual by rememberSaveable { mutableStateOf(Destino.INICIO) }
    var seccionUsuario by rememberSaveable { mutableStateOf<SeccionUsuario?>(null) }
    var idSeleccionado by rememberSaveable { mutableStateOf<Long?>(null) }
    var propias by remember(cargarPropias) { mutableStateOf<List<Publicacion>?>(null) }
    val foco = LocalFocusManager.current
    val listaInicio = rememberLazyListState()
    val categorias = rememberLazyListState()
    val listaBuscar = rememberLazyListState()
    val favoritos = rememberLazyListState()
    val listaPropias = rememberLazyListState()
    val estadosPantalla = rememberSaveableStateHolder()

    fun cerrarDetalle() {
        idSeleccionado = null
        vm.cerrarDetalle()
    }

    fun navegar(destino: Destino) {
        foco.clearFocus()
        cerrarDetalle()
        seccionUsuario = null
        actual = destino
    }

    fun volver() {
        foco.clearFocus()
        when {
            idSeleccionado != null -> cerrarDetalle()
            seccionUsuario == SeccionUsuario.CREAR -> seccionUsuario = SeccionUsuario.PUBLICACIONES
            seccionUsuario == SeccionUsuario.PUBLICACIONES -> seccionUsuario = null
            else -> navegar(Destino.INICIO)
        }
    }

    fun abrirPublicacion(id: Long) {
        foco.clearFocus()
        idSeleccionado = id
    }

    LaunchedEffect(idSeleccionado) { idSeleccionado?.let(vm::cargarDetalle) }
    BackHandler(idSeleccionado != null || actual != Destino.INICIO, onBack = ::volver)

    Scaffold(
        modifier = Modifier.safeDrawingPadding(),
        contentWindowInsets = WindowInsets(0),
        bottomBar = {
            NavigationBarLogolling(actual, ::navegar, Modifier.padding(bottom = 8.dp))
        }
    ) { margen ->
        val id = idSeleccionado
        if (id != null) {
            val detalle = estado.detalle?.takeIf { it.id == id }
            val publicacion = detalle?.publicacion
            when {
                publicacion != null -> key(id) {
                    DetalleScreen(publicacion, margen, estado.disponibilidades[id], ::volver, contactar)
                }
                else -> Column(Modifier.fillMaxSize().padding(margen)) {
                    CabeceraCatalogo(::volver)
                    val error = detalle?.error
                    if (error != null) {
                        ErrorConReintento(error) { vm.cargarDetalle(id) }
                    } else {
                        CircularProgressIndicator(Modifier.align(Alignment.CenterHorizontally))
                    }
                }
            }
        } else {
            when (actual) {
                Destino.INICIO -> InicioScreen(
                    estado, vm, listaInicio, categorias, margen, fotoUsuario,
                    abrirPerfil = { navegar(Destino.USUARIO) },
                    abrirCategoria = {
                        vm.seleccionarCategoria(it)
                        navegar(Destino.BUSCAR)
                    },
                    abrirPublicacion = ::abrirPublicacion
                )
                Destino.BUSCAR -> BuscarScreen(estado, vm, listaBuscar, margen, ::volver, ::abrirPublicacion)
                Destino.MENSAJES -> MensajesScreen(Modifier.padding(margen))
                Destino.FAVORITO -> estadosPantalla.SaveableStateProvider(Destino.FAVORITO.name) {
                    FavoritosScreen(estado, vm::alternarFavorito, favoritos, margen, ::volver, ::abrirPublicacion)
                }
                Destino.USUARIO -> when (seccionUsuario) {
                    null -> perfil(Modifier.padding(margen)) {
                        foco.clearFocus()
                        seccionUsuario = SeccionUsuario.PUBLICACIONES
                    }
                    SeccionUsuario.PUBLICACIONES -> MisPublicacionesScreen(
                        publicaciones = propias,
                        alActualizar = { propias = it },
                        cargar = cargarPropias,
                        eliminar = eliminarPropia,
                        lista = listaPropias,
                        margen = margen,
                        volver = ::volver,
                        crear = { seccionUsuario = SeccionUsuario.CREAR },
                        abrirPublicacion = ::abrirPublicacion
                    )
                    SeccionUsuario.CREAR -> estadosPantalla.SaveableStateProvider(SeccionUsuario.CREAR.name) {
                        CrearPublicacionScreen(
                            categorias = estado.categorias,
                            margen = margen,
                            volver = ::volver,
                            alCrear = crearPublicacion,
                            alCrearse = {
                                propias = null
                                estadosPantalla.removeState(SeccionUsuario.CREAR.name)
                                volver()
                            },
                            cargandoCategorias = estado.cargandoCategorias,
                            errorCategorias = estado.errorCategorias,
                            reintentarCategorias = vm::cargarCategorias
                        )
                    }
                }
            }
        }
    }
}
