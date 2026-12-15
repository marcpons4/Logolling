package com.marponlac.logolling.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.marponlac.logolling.R
import com.marponlac.logolling.data.model.Publicacion
import com.marponlac.logolling.data.repository.ErrorCatalogo
import com.marponlac.logolling.ui.components.TarjetaPropia
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch

@Composable
fun MisPublicacionesScreen(
    publicaciones: List<Publicacion>?,
    alActualizar: (List<Publicacion>) -> Unit,
    cargar: (suspend () -> List<Publicacion>)?,
    eliminar: (suspend (Long) -> Unit)?,
    lista: LazyListState,
    margen: PaddingValues,
    volver: () -> Unit,
    crear: () -> Unit,
    abrirPublicacion: (Long) -> Unit
) {
    var intento by remember { mutableIntStateOf(0) }
    var errorCarga by remember { mutableStateOf<String?>(null) }
    var confirmacion by remember { mutableStateOf<Publicacion?>(null) }
    var borrando by remember { mutableStateOf(false) }
    var errorEliminar by remember { mutableStateOf<String?>(null) }
    val alcance = rememberCoroutineScope()
    LaunchedEffect(cargar, intento) {
        if (cargar == null || publicaciones != null) return@LaunchedEffect
        errorCarga = null
        try {
            val resultado = cargar()
            ensureActive()
            alActualizar(resultado)
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            errorCarga = (error as? ErrorCatalogo)?.message ?: "No se pudieron cargar tus publicaciones."
        }
    }

    Column(Modifier.fillMaxSize()) {
        CabeceraCatalogo(volver, "Mis publicaciones") {
            IconButton(onClick = crear, enabled = !borrando) {
                Icon(painterResource(R.drawable.ic_agregar), "Añadir publicación")
            }
        }
        LazyColumn(
            state = lista,
            modifier = Modifier.fillMaxSize(),
            contentPadding = margenPublicaciones(margen),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            when {
                cargar == null -> item { Text("El listado estará disponible con la sesión del equipo.") }
                errorCarga != null -> item {
                    ErrorConReintento(errorCarga.orEmpty()) { intento++ }
                }
                publicaciones == null -> item { CircularProgressIndicator() }
                publicaciones.isEmpty() -> item { Text("Todavía no tienes publicaciones") }
                else -> items(publicaciones, key = { it.id }) { publicacion ->
                    TarjetaPropia(
                        publicacion = publicacion,
                        alAbrir = { abrirPublicacion(publicacion.id) },
                        alEliminar = { confirmacion = publicacion },
                        permiteEliminar = eliminar != null && !borrando
                    )
                }
            }
        }
    }

    confirmacion?.let { publicacion ->
        AlertDialog(
            onDismissRequest = {
                if (!borrando) {
                    confirmacion = null
                    errorEliminar = null
                }
            },
            title = { Text("Eliminar publicación") },
            text = { Text(errorEliminar ?: "¿Quieres eliminar «${publicacion.titulo}»?") },
            confirmButton = {
                TextButton(enabled = !borrando, onClick = {
                    if (eliminar == null || borrando) return@TextButton
                    borrando = true
                    errorEliminar = null
                    alcance.launch {
                        try {
                            eliminar(publicacion.id)
                            ensureActive()
                            alActualizar(publicaciones.orEmpty().filterNot { it.id == publicacion.id })
                            confirmacion = null
                        } catch (error: CancellationException) {
                            throw error
                        } catch (error: Exception) {
                            errorEliminar = (error as? ErrorCatalogo)?.message ?: "No se pudo eliminar la publicación."
                        } finally {
                            borrando = false
                        }
                    }
                }) {
                    Text(when {
                        borrando -> "Eliminando…"
                        errorEliminar != null -> "Reintentar"
                        else -> "Eliminar"
                    })
                }
            },
            dismissButton = {
                TextButton(enabled = !borrando, onClick = {
                    confirmacion = null
                    errorEliminar = null
                }) { Text("Cancelar") }
            }
        )
    }
}
