package com.marponlac.logolling.ui.components

import androidx.compose.material3.*
import androidx.compose.runtime.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import retrofit2.HttpException

internal fun mensajePeticion(e: Exception) =
    when {
        e is java.io.IOException -> "Error de conexión. Comprueba la red."
        e is HttpException && e.code() == 401 -> "La sesión ha caducado."
        e is HttpException && e.code() in 400..499 ->
            "La operación no está permitida. Comprueba los datos y el estado del servicio."
        else -> "No se pudo completar la petición al servidor."
    }

@Composable
internal fun <T : Any> DatosRemotos(
    clave: Any,
    cargar: suspend () -> T,
    contenido: @Composable (T) -> Unit,
) {
    var intento by remember(clave) { mutableIntStateOf(0) }
    var datos by remember(clave, intento) { mutableStateOf<T?>(null) }
    var error by remember(clave, intento) { mutableStateOf<String?>(null) }
    LaunchedEffect(clave, intento) {
        try {
            datos = cargar()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            error = mensajePeticion(e)
        }
    }
    datos?.let { contenido(it) }
        ?: if (error == null) LinearProgressIndicator()
        else {
            Text(error.orEmpty())
            TextButton(onClick = { intento++ }) { Text("Reintentar") }
        }
}

@Composable
internal fun accionRemota(): Pair<Boolean, (suspend () -> Unit) -> Unit> {
    val scope = rememberCoroutineScope()
    var ocupado by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    error?.let {
        AlertDialog(
            onDismissRequest = { error = null },
            text = { Text(it) },
            confirmButton = { TextButton(onClick = { error = null }) { Text("Entendido") } },
        )
    }
    return ocupado to
        { accion ->
            if (!ocupado) {
                ocupado = true
                scope.launch {
                    try {
                        accion()
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        error = mensajePeticion(e)
                    } finally {
                        ocupado = false
                    }
                }
            }
        }
}
