package com.marponlac.logolling.ui.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.marponlac.logolling.R
import com.marponlac.logolling.data.remote.SesionApiLogolling
import com.marponlac.logolling.ui.components.NavigationBarLogolling
import com.marponlac.logolling.ui.screens.buscar.BuscarScreen
import com.marponlac.logolling.ui.components.AlActualizarFranja
import com.marponlac.logolling.ui.components.LocalImagenesSesion
import com.marponlac.logolling.ui.screens.favoritos.FavoritosScreen
import com.marponlac.logolling.ui.screens.historial.HistorialScreen
import com.marponlac.logolling.ui.screens.inicio.InicioScreen
import com.marponlac.logolling.ui.screens.mensajes.MensajesScreen
import com.marponlac.logolling.ui.screens.perfil.PantallaPerfil
import com.marponlac.logolling.ui.screens.publicaciones.*
import com.marponlac.logolling.viewmodel.CatalogoViewModel

enum class Destino(val nombre: String, val icono: Int) {
    INICIO("Inicio", R.drawable.ic_inicio),
    BUSCAR("Buscar", R.drawable.ic_buscar),
    MENSAJES("Mensajes", R.drawable.ic_mensajes),
    FAVORITO("Favorito", R.drawable.ic_favorito),
    USUARIO("Usuario", R.drawable.ic_usuario),
}

/** Conserva los cinco destinos originales. Historial pertenece al apartado Usuario. */
@Composable
fun NavegacionLogolling(
    vm: CatalogoViewModel = viewModel(factory = CatalogoViewModel.Factory),
    fotoUsuario: String? = null,
    mensajes: (@Composable (Modifier) -> Unit)? = null,
    perfil: (@Composable (Modifier) -> Unit)? = null,
    sesion: SesionApiLogolling? = null,
) {
    val estado by vm.estado.collectAsStateWithLifecycle()
    var actual by rememberSaveable { mutableStateOf(Destino.INICIO) }
    var historial by rememberSaveable { mutableStateOf(false) }
    var entradaMensajes by rememberSaveable { mutableIntStateOf(0) }
    val foco = LocalFocusManager.current
    val listaInicio = rememberLazyListState()
    val categorias = rememberLazyListState()
    val listaBuscar = rememberLazyListState()
    val favoritos = rememberLazyListState()
    val estadosPantalla = rememberSaveableStateHolder()

    var rutas by rememberSaveable { mutableStateOf(arrayListOf<String>()) }
    var chatInicial by rememberSaveable { mutableStateOf<Long?>(null) }
    fun abrir(ruta: String) {
        if (ruta.startsWith("chat/")) {
            rutas = arrayListOf()
            actual = Destino.MENSAJES
            chatInicial = ruta.substringAfter('/').toLong()
            entradaMensajes++
        } else rutas = ArrayList(rutas + ruta)
    }
    fun navegar(destino: Destino) {
        rutas = arrayListOf()
        chatInicial = null
        foco.clearFocus()
        // Pulsar Mensajes de nuevo desde el chat también devuelve a la bandeja.
        if (destino == Destino.MENSAJES) {
            estadosPantalla.removeState("mensajes/$entradaMensajes")
            entradaMensajes++
        }
        historial = false
        actual = destino
    }

    fun volver() {
        if (rutas.isNotEmpty()) {
            rutas = ArrayList(rutas.dropLast(1))
            return
        }
        if (historial) historial = false else navegar(Destino.INICIO)
    }

    // El ViewModel comparte los favoritos, pero aplica los filtros de la pestaña visible.
    LaunchedEffect(actual) {
        if (actual == Destino.INICIO || actual == Destino.BUSCAR)
            vm.mostrarBuscar(actual == Destino.BUSCAR)
    }
    BackHandler(rutas.isNotEmpty() || actual != Destino.INICIO, onBack = ::volver)

    Scaffold(
        modifier = Modifier.safeDrawingPadding(),
        contentWindowInsets = WindowInsets(0),
        topBar = {
            val aviso by vm.avisoFavoritos.collectAsStateWithLifecycle()
            aviso?.let { Button(onClick = vm::reintentarFavoritos) { Text("$it. Reintentar") } }
        },
        bottomBar = { NavigationBarLogolling(actual, ::navegar, Modifier.padding(bottom = 8.dp)) },
    ) { margen ->
        val ruta = rutas.lastOrNull()
        val detalle: ((Long) -> Unit)? =
            if (sesion != null) { id -> abrir("detalle/$id") } else null
        if (ruta != null && sesion != null)
            Column(Modifier.padding(margen)) {
                val id = ruta.substringAfter('/').toLongOrNull()
                when (ruta.substringBefore('/')) {
                    "detalle" ->
                        Detalle(
                            requireNotNull(id),
                            sesion,
                            id in estado.favoritos,
                            vm::alternarFavorito,
                            ::abrir,
                            ::volver,
                        )
                    "perfil" -> {
                        CabeceraCatalogo(::volver)
                        estadosPantalla.SaveableStateProvider(ruta) {
                            PantallaPerfil(sesion, requireNotNull(id), ::abrir)
                        }
                    }
                    "historial" -> HistorialScreen(Modifier, sesion.historial, ::volver)
                    "editar",
                    "nueva" ->
                        Formulario(id, sesion, ::volver) { eliminada ->
                            val anteriores = rutas.dropLast(1)
                            rutas =
                                ArrayList(
                                    if (eliminada) anteriores.filterNot { it == "detalle/$id" }
                                    else anteriores
                                )
                            vm.publicacionesModificadas()
                            vm.reintentarFavoritos()
                        }
                }
            }
        else
            when (actual) {
                Destino.INICIO ->
                    InicioScreen(
                        estado,
                        vm,
                        listaInicio,
                        categorias,
                        margen,
                        fotoUsuario,
                        nombreUsuario =
                            sesion?.identidad?.let {
                                listOfNotNull(it.nombre, it.apellidos).joinToString(" ")
                            },
                        abrirDetalle = detalle,
                        abrirPerfil = { navegar(Destino.USUARIO) },
                    )
                Destino.BUSCAR -> BuscarScreen(estado, vm, listaBuscar, margen, detalle, ::volver)
                Destino.MENSAJES ->
                    estadosPantalla.SaveableStateProvider("mensajes/$entradaMensajes") {
                        val contenido = Modifier.padding(margen)
                        when {
                            mensajes != null -> mensajes(contenido)
                            sesion == null -> SinSesion(contenido, "Mensajes", ::volver)
                            else -> {
                                val compartido = LocalImagenesSesion.current
                                val contexto = LocalContext.current
                                val local = remember(sesion, compartido) {
                                    if (compartido == null) sesion.imagenes(contexto) else null
                                }
                                DisposableEffect(local) { onDispose { local?.shutdown() } }
                                MensajesScreen(
                                    contenido,
                                    sesion.idUsuario,
                                    sesion.mensajes,
                                    compartido ?: checkNotNull(local),
                                    chatInicial,
                                    ::abrir,
                                    sesion,
                                )
                            }
                        }
                    }
                Destino.FAVORITO ->
                    estadosPantalla.SaveableStateProvider(Destino.FAVORITO.name) {
                        AlActualizarFranja(vm, vm::actualizarDisponibilidadFavoritos)
                        FavoritosScreen(
                            estado,
                            vm::alternarFavorito,
                            favoritos,
                            margen,
                            detalle,
                            ::volver,
                        )
                    }
                Destino.USUARIO -> {
                    val contenido = Modifier.padding(margen)
                    when {
                        !historial ->
                            Column(
                                contenido.fillMaxSize(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                if (sesion == null)
                                    Button(
                                        onClick = { historial = true },
                                        modifier = Modifier.padding(16.dp),
                                    ) {
                                        Text("Historial de servicios")
                                    }
                                if (sesion != null)
                                    estadosPantalla.SaveableStateProvider("propio") {
                                        PantallaPerfil(sesion, sesion.idUsuario, ::abrir)
                                    }
                                perfil?.invoke(Modifier.weight(1f))
                            }
                        sesion == null -> SinSesion(contenido, "Historial de servicios", ::volver)
                        else -> HistorialScreen(contenido, sesion.historial, ::volver)
                    }
                }
            }
    }
}

@Composable
private fun SinSesion(modifier: Modifier, titulo: String, volver: () -> Unit) {
    Column(modifier.fillMaxSize()) {
        CabeceraCatalogo(volver, titulo)
        Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
            Text("Inicia sesión para consultar esta sección")
        }
    }
}
