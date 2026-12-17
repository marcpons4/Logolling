package com.marponlac.logolling.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.marponlac.logolling.data.model.EstadoDisponibilidad
import com.marponlac.logolling.data.remote.SesionApiLogolling
import com.marponlac.logolling.data.remote.dto.FranjaDto
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

internal data class EstadoPerfil(
    val franjas: List<FranjaDto> = emptyList(),
    val ocupado: Boolean = false,
    val error: String? = null
)

internal class PerfilViewModel(private val sesion: SesionApiLogolling) : ViewModel() {
    private val actual = MutableStateFlow(EstadoPerfil())
    val estado = actual.asStateFlow()

    init { cargar() }

    fun cargar() = consultar { sesion.cuenta.calendario(sesion.idUsuario) }

    fun guardar(dia: Int, hora: String, estado: EstadoDisponibilidad) = consultar {
        val fila = sesion.cuenta.guardar(FranjaDto(sesion.idUsuario, dia, hora, estado))
        actual.value.franjas.filterNot { it.diaSemana == dia && it.hora.take(5) == hora } + fila
    }

    // Publicamos el nuevo horario cuando el servidor confirma la escritura.
    private fun consultar(peticion: suspend () -> List<FranjaDto>) {
        if (actual.value.ocupado) return
        actual.value = actual.value.copy(ocupado = true, error = null)
        viewModelScope.launch {
            try {
                actual.value = EstadoPerfil(peticion())
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                actual.value = actual.value.copy(ocupado = false, error = "No se pudo sincronizar el calendario")
            }
        }
    }
}
