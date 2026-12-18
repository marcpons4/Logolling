package com.marponlac.logolling.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.marponlac.logolling.data.remote.dto.PerfilDto
import com.marponlac.logolling.data.repository.IntercambioRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

internal data class EstadoPerfil(val perfil: PerfilDto? = null, val error: String? = null)

internal class PerfilViewModel(
    private val repositorio: IntercambioRepository,
    private val usuario: Long,
) : ViewModel() {
    private val actual = MutableStateFlow(EstadoPerfil())
    val estado = actual.asStateFlow()
    private var peticion: Job? = null

    fun cargar() {
        peticion?.cancel()
        peticion = viewModelScope.launch {
            actual.update { EstadoPerfil(it.perfil?.copy(disponibilidadActual = null)) }
            try {
                val perfil = repositorio.perfil(usuario)
                ensureActive()
                actual.value = EstadoPerfil(perfil)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                actual.update { it.copy(error = "No se pudo cargar el perfil. Comprueba la conexión.") }
            }
        }
    }
}
