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
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EstadoDetalle(
    val id: Long,
    val publicacion: Publicacion? = null,
    val error: String? = null
)

data class EstadoCatalogo(
    val disponibilidades: Map<Long, Disponibilidad> = emptyMap(),
    val categorias: List<TipoServicio> = emptyList(),
    val publicaciones: List<Publicacion> = emptyList(),
    val favoritos: Map<Long, Publicacion> = emptyMap(),
    val textoBusqueda: String = "",
    val categoriaSeleccionada: Int? = null,
    val cargando: Boolean = true,
    val cargandoCategorias: Boolean = false,
    val cargandoSiguiente: Boolean = false,
    val error: String? = null,
    val errorCategorias: String? = null,
    val pagina: Int = 0,
    val haySiguiente: Boolean = false,
    val detalle: EstadoDetalle? = null
) {
    val sinResultados: Boolean
        get() = !cargando && error == null && publicaciones.isEmpty()

    val errorInicialCompartido: Boolean
        get() = error != null && error == errorCategorias && publicaciones.isEmpty()
}

class CatalogoViewModel(
    private val repositorio: CatalogoRepository
) : ViewModel() {

    private val estadoMutable = MutableStateFlow(EstadoCatalogo())
    val estado = estadoMutable.asStateFlow()

    private var peticionCategorias: Job? = null
    private var peticionPublicaciones: Job? = null
    private var peticionDetalle: Job? = null

    private val disponibilidadesEnCarga = mutableSetOf<Long>()

    init {
        recargar()
    }

    // Favoritos de sesión hasta que la API exponga el recurso por usuario.
    fun alternarFavorito(publicacion: Publicacion) {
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

    // CARGAR CATEGORÍAS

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

    // CARGAR PUBLICACIONES

    fun cargarPublicaciones() {
        if (peticionPublicaciones?.isActive != true) {
            cargarPagina(0)
        }
    }

    // BUSCAR PUBLICACIONES

    fun buscarPublicaciones(texto: String) {
        if (texto.length > 200 || estado.value.textoBusqueda == texto) return

        estadoMutable.update {
            it.copy(textoBusqueda = texto)
        }

        cargarPagina(0, esperaMs = 300)
    }

    // FILTRAR POR CATEGORÍA

    fun seleccionarCategoria(categoria: Int?) {
        if (estado.value.categoriaSeleccionada == categoria) return

        estadoMutable.update {
            it.copy(categoriaSeleccionada = categoria)
        }

        cargarPagina(0)
    }

    // RECARGAR CATÁLOGO

    fun recargar() {
        cargarCategorias()
        cargarPagina(0)
    }

    // CARGAR SIGUIENTE PÁGINA

    fun cargarSiguientePagina() {
        val actual = estado.value

        if (
            actual.haySiguiente &&
            peticionPublicaciones?.isActive != true
        ) {
            cargarPagina(actual.pagina + 1)
        }
    }

    // PAGINACIÓN DE PUBLICACIONES

    private fun cargarPagina(
        pagina: Int,
        esperaMs: Long = 0
    ) {
        peticionPublicaciones?.cancel()

        val filtros = estado.value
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

                val resultado = repositorio.obtenerPublicaciones(
                    filtros.textoBusqueda.trim().ifEmpty { null },
                    filtros.categoriaSeleccionada,
                    pagina,
                    limite = 20
                )

                ensureActive()

                estadoMutable.update {
                    it.copy(
                        publicaciones = (
                                it.publicaciones + resultado.elementos
                                ).distinctBy(Publicacion::id),
                        cargando = false,
                        cargandoSiguiente = false,
                        pagina = resultado.pagina,
                        haySiguiente = resultado.haySiguiente
                    )
                }

                // Cargar disponibilidad de cada publicación

                resultado.elementos.forEach { publicacion ->
                    cargarDisponibilidad(publicacion.id)
                }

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

    fun cargarDetalle(id: Long) {
        peticionDetalle?.cancel()
        estadoMutable.update { it.copy(detalle = EstadoDetalle(id)) }
        peticionDetalle = viewModelScope.launch {
            try {
                val publicacion = repositorio.obtenerPublicacion(id)
                ensureActive()
                estadoMutable.update { actual ->
                    actual.copy(
                        detalle = EstadoDetalle(id, publicacion),
                        favoritos = if (id in actual.favoritos) {
                            actual.favoritos + (id to publicacion)
                        } else {
                            actual.favoritos
                        }
                    )
                }
                cargarDisponibilidad(id)
            } catch (error: ErrorCatalogo) {
                ensureActive()
                estadoMutable.update { it.copy(detalle = EstadoDetalle(id, error = error.message)) }
            }
        }
    }

    fun cerrarDetalle() {
        peticionDetalle?.cancel()
        estadoMutable.update { it.copy(detalle = null) }
    }

    // CARGAR DISPONIBILIDAD

    fun cargarDisponibilidad(id: Long) {

        if (!disponibilidadesEnCarga.add(id)) return

        viewModelScope.launch {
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

            } finally {
                disponibilidadesEnCarga.remove(id)
            }
        }
    }

    // FACTORY DEL VIEWMODEL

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
