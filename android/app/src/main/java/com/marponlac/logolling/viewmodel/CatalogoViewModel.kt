package com.marponlac.logolling.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.marponlac.logolling.data.model.Disponibilidad
import com.marponlac.logolling.data.model.Publicacion
import com.marponlac.logolling.data.model.TipoServicio
import com.marponlac.logolling.data.remote.RetrofitClient
import com.marponlac.logolling.data.repository.CatalogoRepository
import com.marponlac.logolling.data.repository.ErrorCatalogo
import com.marponlac.logolling.data.model.EstadoDisponibilidad
import com.marponlac.logolling.data.repository.FavoritosRepository
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

/** Estado que observan las pantallas del catálogo al recomponerse. */
data class EstadoCatalogo(
    val disponibilidades: Map<Long, Disponibilidad> = emptyMap(),
    val categorias: List<TipoServicio> = emptyList(),
    val publicaciones: List<Publicacion> = emptyList(),
    val favoritos: Map<Long, Publicacion> = emptyMap(),
    val textoBusqueda: String = "",
    val categoriasBuscar: Set<Int> = emptySet(),
    val cargando: Boolean = true,
    val cargandoCategorias: Boolean = false,
    val cargandoSiguiente: Boolean = false,
    val error: String? = null,
    val errorCategorias: String? = null,
    val pagina: Int = 0,
    val haySiguiente: Boolean = false,
    val categoriasInicio: Set<Int> = emptySet(),
    val enBuscar: Boolean = false,
    val ubicacion: String = "",
    val disponibilidad: EstadoDisponibilidad? = null
) {
    val sinResultados: Boolean
        get() = !cargando && error == null && publicaciones.isEmpty()

    val errorInicialCompartido: Boolean
        get() = error != null && error == errorCategorias && publicaciones.isEmpty()
}

class CatalogoViewModel(
    private val repositorio: CatalogoRepository,
    private val favoritosRemotos: FavoritosRepository? = null
) : ViewModel() {

    private val estadoMutable = MutableStateFlow(EstadoCatalogo())
    val estado = estadoMutable.asStateFlow()

    private var peticionCategorias: Job? = null
    private var peticionPublicaciones: Job? = null

    private var semilla = 0L
    private val cargasHorario = mutableMapOf<Long, Job>()

    private val colaFavoritos = Mutex()
    private val avisoMutable = MutableStateFlow<String?>(null)
    val avisoFavoritos = avisoMutable.asStateFlow()
    private var favoritosCargados = false

    private suspend fun recuperarFavoritos(repo: FavoritosRepository) {
        val favoritos = repo.cargar()
        estadoMutable.update { it.copy(favoritos = favoritos) }
        favoritos.keys.forEach(::cargarDisponibilidad)
        favoritosCargados = true
    }

    // Serializar las pulsaciones conserva su orden aunque una respuesta tarde en llegar.
    private fun sincronizar(cambio: suspend (FavoritosRepository) -> Unit) {
        val repo = favoritosRemotos ?: return
        viewModelScope.launch {
            colaFavoritos.withLock {
                try {
                    cambio(repo)
                    avisoMutable.value = null
                } catch (e: kotlinx.coroutines.CancellationException) {
                    throw e
                } catch (e: Exception) {
                    favoritosCargados = false
                    avisoMutable.value = "No se pudieron sincronizar los favoritos"
                }
            }
        }
    }

    fun reintentarFavoritos() = sincronizar(::recuperarFavoritos)

    init {
        reintentarFavoritos()
        recargar()
    }

    fun alternarFavorito(publicacion: Publicacion) {
        if (favoritosRemotos != null) {
            sincronizar { repo ->
                if (!favoritosCargados) recuperarFavoritos(repo)
                val marcar = publicacion.id !in estado.value.favoritos
                repo.guardar(publicacion.id, marcar)
                estadoMutable.update {
                    it.copy(favoritos = if (marcar) it.favoritos + (publicacion.id to publicacion)
                        else it.favoritos - publicacion.id)
                }
            }
            return
        }
        estadoMutable.update { actual ->
            val favoritos = actual.favoritos
            actual.copy(
                favoritos = if (publicacion.id in favoritos) {
                    favoritos - publicacion.id
                } else {
                    favoritos + (publicacion.id to publicacion)
                }
            )
        }
    }

    fun cargarCategorias() {
        if (peticionCategorias?.isActive == true) return

        estadoMutable.update {
            it.copy(
                cargandoCategorias = true,
                errorCategorias = null
            )
        }

        peticionCategorias = viewModelScope.launch {
            try {
                val categorias = repositorio.obtenerCategorias()

                ensureActive()

                estadoMutable.update {
                    it.copy(
                        categorias = categorias,
                        cargandoCategorias = false
                    )
                }

            } catch (error: ErrorCatalogo) {
                ensureActive()

                estadoMutable.update {
                    it.copy(
                        cargandoCategorias = false,
                        errorCategorias = error.message
                    )
                }
            }
        }
    }

    fun cargarPublicaciones() {
        if (peticionPublicaciones?.isActive != true) {
            cargarPagina(0)
        }
    }

    /** Espera una pausa breve al escribir para evitar una petición por cada tecla. */
    fun buscarPublicaciones(texto: String) {
        if (texto.length > 200 || estado.value.textoBusqueda == texto) return

        estadoMutable.update {
            it.copy(textoBusqueda = texto)
        }

        cargarPagina(0, esperaMs = 300)
    }

    fun alternarCategoriaBuscar(id: Int) {
        estadoMutable.update {
            val seleccion = it.categoriasBuscar
            it.copy(categoriasBuscar = if (id in seleccion) seleccion - id else seleccion + id)
        }
        cargarPagina(0)
    }

    fun limpiarCategoriasBuscar() {
        if (estado.value.categoriasBuscar.isEmpty()) return
        estadoMutable.update { it.copy(categoriasBuscar = emptySet()) }
        cargarPagina(0)
    }

    /** Conserva la selección de cada pestaña y reinicia su paginación al volver. */
    fun mostrarBuscar(activo: Boolean) {
        if (estado.value.enBuscar == activo) return
        estadoMutable.update { it.copy(enBuscar = activo) }
        cargarPagina(0)
    }

    fun alternarCategoria(id: Int) {
        estadoMutable.update {
            val seleccion = it.categoriasInicio
            it.copy(categoriasInicio = if (id in seleccion) seleccion - id else seleccion + id)
        }
        cargarPagina(0)
    }

    fun cambiarUbicacion(valor: String) {
        estadoMutable.update { it.copy(ubicacion = valor) }
        cargarPagina(0, esperaMs = 300)
    }

    fun cambiarDisponibilidad(valor: EstadoDisponibilidad?) {
        estadoMutable.update { it.copy(disponibilidad = valor) }
        cargarPagina(0)
    }

    fun restablecerFiltros() {
        estadoMutable.update {
            it.copy(textoBusqueda = "", categoriasBuscar = emptySet(), ubicacion = "", disponibilidad = null)
        }
        cargarPagina(0)
    }

    fun recargar() {
        // La semilla cambia al abrir la sesión o al pulsar Actualizar.
        val nueva = Random.nextLong(1, 2147483646L)
        semilla = if (nueva == semilla) nueva + 1 else nueva
        cargarCategorias()
        cargarPagina(0)
    }

    fun publicacionesModificadas() = cargarPagina(0)

    fun actualizarDisponibilidad() {
        val actual = estado.value
        if (actual.enBuscar && actual.disponibilidad != null) {
            cargarPagina(0)
        } else {
            actualizarBanderines(actual.publicaciones.map(Publicacion::id).toSet())
        }
    }

    fun actualizarDisponibilidadFavoritos() = actualizarBanderines(estado.value.favoritos.keys)

    private fun actualizarBanderines(ids: Set<Long>) {
        ids.forEach { cargasHorario.remove(it)?.cancel() }
        estadoMutable.update { it.copy(disponibilidades = it.disponibilidades - ids) }
        ids.forEach(::cargarDisponibilidad)
    }

    fun cargarSiguientePagina() {
        val actual = estado.value

        if (
            actual.haySiguiente &&
            peticionPublicaciones?.isActive != true
        ) {
            cargarPagina(actual.pagina + 1)
        }
    }

    private fun cargarPagina(
        pagina: Int,
        esperaMs: Long = 0
    ) {
        peticionPublicaciones?.cancel()

        val filtros = estado.value
        val semillaDeCarga = semilla
        val primeraPagina = pagina == 0
        estadoMutable.update {
            if (primeraPagina) {
                it.copy(
                    publicaciones = emptyList(),
                    cargando = true,
                    cargandoSiguiente = false,
                    error = null,
                    pagina = 0,
                    haySiguiente = false
                )
            } else {
                it.copy(
                    cargandoSiguiente = true,
                    error = null
                )
            }
        }

        peticionPublicaciones = viewModelScope.launch {
            try {
                delay(esperaMs)

                val seleccion = if (filtros.enBuscar) filtros.categoriasBuscar
                    else filtros.categoriasInicio
                val disponibilidad = filtros.disponibilidad.takeIf { filtros.enBuscar }
                val (resultado, horarios) = repositorio.buscarPagina(
                    filtros.textoBusqueda.trim().ifEmpty { null }, seleccion,
                    if (filtros.enBuscar) filtros.ubicacion.trim() else "",
                    disponibilidad, pagina, semillaDeCarga
                )
                // Una consulta cancelada no puede publicar resultados ni errores en la pantalla.
                ensureActive()

                val ids = resultado.elementos.map(Publicacion::id).toSet()
                if (disponibilidad != null) ids.forEach { cargasHorario.remove(it)?.cancel() }
                estadoMutable.update {
                    it.copy(
                        disponibilidades = (it.disponibilidades - ids) + horarios,
                        publicaciones = (
                                it.publicaciones + resultado.elementos
                                ).distinctBy(Publicacion::id),
                        cargando = false,
                        cargandoSiguiente = false,
                        pagina = resultado.pagina,
                        haySiguiente = resultado.haySiguiente
                    )
                }

                // Con el filtro de disponibilidad ya tenemos los horarios para los banderines.
                if (disponibilidad == null) ids.forEach(::cargarDisponibilidad)

            } catch (error: ErrorCatalogo) {
                ensureActive()

                estadoMutable.update {
                    it.copy(
                        cargando = false,
                        cargandoSiguiente = false,
                        error = error.message
                    )
                }
            }
        }
    }

    private fun cargarDisponibilidad(id: Long) {
        if (cargasHorario[id]?.isActive == true) return
        cargasHorario[id] = viewModelScope.launch {
            try {
                val disponibilidad =
                    repositorio.obtenerDisponibilidad(id)

                ensureActive()

                estadoMutable.update {
                    it.copy(
                        disponibilidades = it.disponibilidades +
                                (id to disponibilidad)
                    )
                }

            } catch (error: ErrorCatalogo) {
                ensureActive()

                estadoMutable.update {
                    it.copy(
                        disponibilidades = it.disponibilidades - id
                    )
                }

            }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                CatalogoViewModel(
                    CatalogoRepository(RetrofitClient.catalogo)
                )
            }
        }
    }
}
