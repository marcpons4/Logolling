package com.marponlac.logolling.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.marponlac.logolling.data.remote.dto.Acuerdo
import com.marponlac.logolling.data.repository.IntercambioRepository
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

internal data class EstadoAcuerdo(
    val acuerdo: Acuerdo? = null,
    val cargando: Boolean = true,
    val guardando: Boolean = false,
    val error: String? = null,
)

internal class AcuerdoViewModel(
    private val repositorio: IntercambioRepository,
    private val chat: Long,
) : ViewModel() {
    private val actual = MutableStateFlow(EstadoAcuerdo())
    val estado = actual.asStateFlow()
    // Evita que una lectura lenta sustituya el resultado de una confirmación más reciente.
    private val turno = Mutex()

    suspend fun mientrasVisible() {
        while (currentCoroutineContext().isActive) {
            turno.withLock {
                try {
                    val acuerdo = repositorio.acuerdo(chat)
                    actual.update { it.copy(acuerdo = acuerdo, cargando = false, error = null) }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    actual.update {
                        it.copy(cargando = false, error = "No se pudo consultar el acuerdo.")
                    }
                    return
                }
            }
            delay(5000)
        }
    }

    fun cambiar(destino: String) {
        val acuerdo = actual.value.acuerdo ?: return
        if (actual.value.guardando) return
        actual.update { it.copy(guardando = true, error = null) }
        viewModelScope.launch {
            turno.withLock {
                try {
                    val guardado = repositorio.cambiar(acuerdo.idServicio, destino)
                    actual.update { it.copy(acuerdo = guardado, guardando = false) }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    actual.update {
                        it.copy(
                            guardando = false,
                            error =
                                "No se pudo cambiar el acuerdo. Comprueba su estado y vuelve a intentarlo.",
                        )
                    }
                }
            }
        }
    }
}
