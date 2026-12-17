package com.marponlac.logolling.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.marponlac.logolling.data.model.ServicioCompletado
import com.marponlac.logolling.data.repository.HistorialRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class FiltroHistorial(val titulo: String) {
    PRESTADOS("Prestados"), UTILIZADOS("Utilizados")
}

data class EstadoHistorial(
    val filtro: FiltroHistorial = FiltroHistorial.PRESTADOS,
    val servicios: List<ServicioCompletado> = emptyList(),
    val cargando: Boolean = false,
    val errorCarga: Boolean = false,
    val guardando: Set<Long> = emptySet(),
    val pendientes: Map<Long, Int> = emptyMap()
) {
    // Cambiar de pestaña solo filtra mis resultados. El rol lo calcula el servidor con el JWT.
    val visibles get() = servicios.filter { it.prestado == (filtro == FiltroHistorial.PRESTADOS) }
}

/** Comparte las valoraciones de ambas pestañas y distingue los envíos por ID de servicio. */
class HistorialViewModel(private val repositorio: HistorialRepository) : ViewModel() {
    private val mutable = MutableStateFlow(EstadoHistorial())
    val estado = mutable.asStateFlow()

    fun seleccionar(filtro: FiltroHistorial) {
        mutable.update { it.copy(filtro = filtro) }
    }

    fun cargar() {
        if (mutable.value.cargando || mutable.value.guardando.isNotEmpty()) return
        mutable.update { it.copy(cargando = true, errorCarga = false) }
        viewModelScope.launch {
            try {
                val servicios = repositorio.cargar()
                mutable.update { it.copy(servicios = servicios, cargando = false, pendientes = emptyMap()) }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                mutable.update { it.copy(cargando = false, errorCarga = true) }
            }
        }
    }

    fun valorar(idServicio: Long, puntos: Int) {
        val actual = mutable.value
        if (actual.cargando || puntos !in 1..5 || idServicio in actual.guardando) return
        if (actual.servicios.none { it.idServicio == idServicio && it.puedeValorar }) return
        mutable.update { it.copy(guardando = it.guardando + idServicio, pendientes = it.pendientes - idServicio) }
        // El cambio de pestaña no interrumpe el envío. Solo se colorean las estrellas confirmadas.
        viewModelScope.launch {
            try {
                val guardada = repositorio.valorar(idServicio, puntos)
                mutable.update { estado ->
                    estado.copy(
                        servicios = estado.servicios.map {
                            if (it.idServicio == idServicio) it.copy(puntuacion = guardada) else it
                        },
                        guardando = estado.guardando - idServicio
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                mutable.update {
                    it.copy(guardando = it.guardando - idServicio, pendientes = it.pendientes + (idServicio to puntos))
                }
            }
        }
    }
}
