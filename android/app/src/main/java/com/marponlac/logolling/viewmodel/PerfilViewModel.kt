package com.marponlac.logolling.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.marponlac.logolling.data.remote.dto.PerfilDto
import com.marponlac.logolling.data.repository.IntercambioRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

internal data class EstadoPerfil(val perfil: PerfilDto? = null, val error: String? = null)

internal class PerfilViewModel(
    private val repositorio: IntercambioRepository,
    private val usuario: Long,
) : ViewModel() {
    private val actual = MutableStateFlow(EstadoPerfil())
    val estado = actual.asStateFlow()

    // Cada perfil tiene su propio ViewModel. Al volver del formulario volvemos a leer sus
    // publicaciones.
    fun cargar() =
        viewModelScope.launch {
            actual.value = EstadoPerfil()
            try {
                actual.value = EstadoPerfil(repositorio.perfil(usuario))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                actual.value =
                    EstadoPerfil(error = "No se pudo cargar el perfil. Comprueba la conexión.")
            }
        }
}
