package com.marponlac.logolling.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.JsonParser
import com.marponlac.logolling.data.model.ImagenSeleccionada
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException

internal data class EstadoEditorImagen(
    val imagen: ImagenSeleccionada? = null,
    val quitar: Boolean = false,
    val preparando: Boolean = false,
    val guardando: Boolean = false,
    val guardado: Boolean = false,
    val error: String? = null,
) {
    val ocupado get() = preparando || guardando
}

internal class EditorImagenViewModel : ViewModel() {
    private val actual = MutableStateFlow(EstadoEditorImagen())
    val estado = actual.asStateFlow()

    fun seleccionar(cargar: suspend () -> ImagenSeleccionada) {
        if (actual.value.ocupado) return
        actual.update { it.copy(preparando = true, error = null) }
        viewModelScope.launch {
            try {
                actual.value = EstadoEditorImagen(imagen = cargar())
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                actual.update {
                    it.copy(preparando = false, error = "Elige un archivo JPEG o PNG de hasta 5 MB y 20 megapíxeles.")
                }
            }
        }
    }

    fun cambiarQuitar(quitar: Boolean) {
        if (!actual.value.ocupado) actual.value = EstadoEditorImagen(quitar = quitar)
    }

    fun guardar(accion: suspend (ImagenSeleccionada?, Boolean) -> Unit) {
        val cambios = actual.value
        if (cambios.ocupado || cambios.guardado) return
        actual.value = cambios.copy(guardando = true, error = null)
        viewModelScope.launch {
            try {
                accion(cambios.imagen, cambios.quitar)
                actual.value = EstadoEditorImagen(guardado = true)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // Conservamos los datos seleccionados para volver a intentar el mismo envío.
                actual.value = cambios.copy(error = errorAlGuardarImagen(e))
            }
        }
    }
}

private fun errorAlGuardarImagen(e: Exception): String = when {
    e is HttpException -> {
        val mensaje = runCatching {
            val contenido = e.response()?.errorBody()?.use { it.string() }
            val json = JsonParser.parseString(contenido).asJsonObject
            (json.get("mensaje") ?: json.get("error"))?.asString
        }.getOrNull()
        when (e.code()) {
            401 -> "La sesión ha caducado."
            403 -> "No tienes permiso para modificar esta imagen."
            413 -> "La imagen supera los 5 MB."
            415 -> "Elige una imagen JPEG o PNG válida."
            in 400..499 -> mensaje ?: "Revisa los datos antes de guardar."
            else -> "No se pudo guardar. Vuelve a intentarlo."
        }
    }
    e is IOException -> "Se perdió la conexión. Comprueba la red y vuelve a intentarlo."
    else -> "No se pudo guardar. Vuelve a intentarlo."
}
