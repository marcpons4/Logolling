package com.marponlac.logolling.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.marponlac.logolling.data.model.Conversacion
import com.marponlac.logolling.data.model.ImagenSeleccionada
import com.marponlac.logolling.data.model.Mensaje
import com.marponlac.logolling.data.repository.MensajesRepository
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import retrofit2.HttpException

data class EstadoBandeja(
    val conversaciones: List<Conversacion> = emptyList(),
    val cargando: Boolean = true,
    val error: String? = null
)

data class EstadoChat(
    val conversacion: Conversacion? = null,
    val mensajes: List<Mensaje> = emptyList(),
    val cargando: Boolean = true,
    val error: String? = null,
    val hayAnteriores: Boolean = false,
    val cargandoAnteriores: Boolean = false,
    val errorAnteriores: String? = null,
    val texto: String = "",
    val imagen: ImagenSeleccionada? = null,
    val preparando: Boolean = false,
    val enviando: Boolean = false,
    val errorImagen: String? = null,
    val errorEnvio: String? = null
) {
    val ocupado get() = preparando || enviando
    val puedeEnviar get() = !ocupado && (imagen != null || texto.isNotBlank())
}

/** Comparte los datos entre recomposiciones. La pantalla inicia y cancela las consultas periódicas. */
class MensajesViewModel(private val repo: MensajesRepository) : ViewModel() {
    private val _bandeja = MutableStateFlow(EstadoBandeja())
    val bandeja = _bandeja.asStateFlow()
    private val _chat = MutableStateFlow(EstadoChat())
    val chat = _chat.asStateFlow()
    private var ultimoConsultado: Long? = null
    private var lecturaPendiente: Long? = null
    private var historial: Job? = null
    private var preparacion: Job? = null

    // Al cambiar de chat solo conservamos el borrador de los envíos en curso o fallidos.
    private data class Envio(val texto: String, val imagen: ImagenSeleccionada?, val error: String? = null)
    private val pendientes = mutableMapOf<Long, Envio>()

    fun abrir(conversacion: Conversacion) {
        val anterior = chat.value
        if (anterior.conversacion?.id == conversacion.id) {
            _chat.update { it.copy(conversacion = conversacion) }
            return
        }
        if (anterior.conversacion != null && anterior.errorEnvio != null) {
            pendientes[anterior.conversacion.id] = Envio(anterior.texto, anterior.imagen, anterior.errorEnvio)
        }
        historial?.cancel()
        preparacion?.cancel()
        ultimoConsultado = null
        lecturaPendiente = null
        val pendiente = pendientes[conversacion.id]
        if (pendiente?.error != null) pendientes.remove(conversacion.id)
        _chat.value = EstadoChat(
            conversacion, texto = pendiente?.texto.orEmpty(), imagen = pendiente?.imagen,
            enviando = pendiente != null && pendiente.error == null, errorEnvio = pendiente?.error
        )
    }

    // repeatOnLifecycle cancela también el delay y la petición Retrofit al salir de la pantalla.
    suspend fun actualizarMientrasVisible(id: Long?) {
        while (currentCoroutineContext().isActive) {
            if (id == null) actualizarBandeja() else actualizarChat(id)
            delay(if (id == null) 8_000L else 4_000L)
        }
    }

    private suspend fun actualizarBandeja() {
        try {
            val lista = repo.conversaciones()
            currentCoroutineContext().ensureActive()
            _bandeja.value = EstadoBandeja(lista, cargando = false)
        } catch (e: Exception) {
            currentCoroutineContext().ensureActive()
            _bandeja.update {
                it.copy(cargando = false, conversaciones = if (e.denegado()) emptyList() else it.conversaciones,
                    error = e.mensajePara("No se pudieron cargar las conversaciones"))
            }
        }
    }

    private suspend fun actualizarChat(id: Long) {
        try {
            // El cursor solo avanza con un GET. Un envío puede cruzarse con un mensaje entrante.
            val primera = ultimoConsultado == null
            val nuevos = repo.mensajes(id, despues = ultimoConsultado)
            currentCoroutineContext().ensureActive()
            val conversacion = chat.value.conversacion ?: return
            if (conversacion.id != id) return
            val ultimo = nuevos.maxOfOrNull { it.id }
            if (ultimo != null) {
                ultimoConsultado = ultimo
                if (nuevos.any { !it.propio && !it.leido } || primera && conversacion.sinLeer > 0) {
                    lecturaPendiente = ultimo
                }
            }
            _chat.update {
                it.copy(
                    mensajes = combinar(it.mensajes, nuevos), cargando = false, error = null,
                    hayAnteriores = if (primera) nuevos.size == MensajesRepository.TAMANO_PAGINA else it.hayAnteriores
                )
            }
            // Si el PATCH falla, conservamos el ID para reintentarlo en la siguiente actualización.
            lecturaPendiente?.let { hasta ->
                repo.marcarLeidos(id, hasta)
                currentCoroutineContext().ensureActive()
                if (chat.value.conversacion?.id == id) lecturaPendiente = null
            }
        } catch (e: Exception) {
            currentCoroutineContext().ensureActive()
            if (chat.value.conversacion?.id != id) return
            if (e.denegado()) {
                historial?.cancel()
                preparacion?.cancel()
                pendientes.remove(id)
                ultimoConsultado = null
                lecturaPendiente = null
                _chat.value = EstadoChat(chat.value.conversacion)
            }
            _chat.update { it.copy(cargando = false, error = e.mensajePara("No se pudo actualizar el chat")) }
        }
    }

    fun anteriores() {
        val actual = chat.value
        val id = actual.conversacion?.id ?: return
        if (!actual.hayAnteriores || actual.cargandoAnteriores) return
        _chat.update { it.copy(cargandoAnteriores = true, errorAnteriores = null) }
        historial = viewModelScope.launch {
            try {
                val pagina = repo.mensajes(id, antes = actual.mensajes.last().id)
                ensureActive()
                _chat.update {
                    it.copy(mensajes = combinar(it.mensajes, pagina), cargandoAnteriores = false,
                        hayAnteriores = pagina.size == MensajesRepository.TAMANO_PAGINA)
                }
            } catch (e: Exception) {
                ensureActive()
                _chat.update { it.copy(cargandoAnteriores = false, errorAnteriores = e.mensajePara("No se pudo cargar el historial")) }
            }
        }
    }

    fun escribir(texto: String) {
        if (texto.length <= MensajesRepository.MAX_TEXTO && !chat.value.ocupado) {
            _chat.update { it.copy(texto = texto, errorEnvio = null) }
        }
    }

    fun seleccionarImagen(leer: suspend () -> ImagenSeleccionada) {
        if (chat.value.ocupado) return
        _chat.update { it.copy(preparando = true, errorImagen = null, errorEnvio = null) }
        preparacion = viewModelScope.launch {
            try {
                val imagen = leer()
                ensureActive()
                _chat.update { it.copy(imagen = imagen, preparando = false) }
            } catch (e: Exception) {
                ensureActive()
                _chat.update { it.copy(preparando = false, errorImagen = "Elige un JPEG o PNG de hasta 5 MiB, 20 MP y 8192 px por lado") }
            }
        }
    }

    fun cancelarImagen() {
        if (!chat.value.ocupado) _chat.update { it.copy(imagen = null, errorImagen = null, errorEnvio = null) }
    }

    fun enviar() {
        val actual = chat.value
        val id = actual.conversacion?.id ?: return
        if (!actual.puedeEnviar) return
        val borrador = Envio(actual.texto, actual.imagen)
        pendientes[id] = borrador
        _chat.update { it.copy(enviando = true, errorEnvio = null, errorImagen = null) }
        // El POST puede terminar mientras leemos otro chat. Su respuesta solo pertenece al ID original.
        viewModelScope.launch {
            try {
                val enviado = if (borrador.imagen != null) repo.enviarImagen(id, borrador.imagen)
                    else repo.enviar(id, borrador.texto)
                ensureActive()
                if (pendientes[id] !== borrador) return@launch
                pendientes.remove(id)
                if (chat.value.conversacion?.id == id) {
                    _chat.update {
                        it.copy(mensajes = combinar(it.mensajes, listOf(enviado)), enviando = false,
                            imagen = null, texto = if (borrador.imagen == null) "" else borrador.texto)
                    }
                }
            } catch (e: Exception) {
                ensureActive()
                if (pendientes[id] !== borrador) return@launch
                val error = e.mensajePara("No se pudo enviar el mensaje")
                if (chat.value.conversacion?.id == id) {
                    pendientes.remove(id)
                    _chat.update { it.copy(enviando = false, errorEnvio = error) }
                } else {
                    pendientes[id] = borrador.copy(error = error)
                }
            }
        }
    }

    /** GET y POST pueden devolver el mismo mensaje. En la lista inversa el más reciente ocupa el índice 0. */
    private fun combinar(actuales: List<Mensaje>, nuevos: List<Mensaje>): List<Mensaje> =
        if (nuevos.isEmpty()) actuales else (nuevos + actuales).distinctBy { it.id }.sortedByDescending { it.id }

    private fun Exception.denegado() = this is HttpException && code() in setOf(401, 403)

    private fun Exception.mensajePara(defecto: String): String = when ((this as? HttpException)?.code()) {
        401 -> "La sesión ha caducado"
        403 -> "No tienes acceso a esta conversación"
        413 -> "La imagen supera los 5 MiB"
        415 -> "Solo se admiten imágenes JPEG o PNG"
        else -> defecto
    }
}
