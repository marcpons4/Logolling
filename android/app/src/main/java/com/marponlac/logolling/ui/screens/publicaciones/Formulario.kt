package com.marponlac.logolling.ui.screens.publicaciones

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.marponlac.logolling.data.model.*
import com.marponlac.logolling.data.remote.*
import com.marponlac.logolling.data.remote.dto.Oferta
import com.marponlac.logolling.ui.components.*

@Composable
internal fun Formulario(
    id: Long?,
    sesion: SesionApiLogolling,
    volver: () -> Unit,
    guardado: (eliminada: Boolean) -> Unit,
) {
    DatosRemotos(id ?: "nueva", { sesion.intercambio.formulario(sesion.idUsuario, id) }) {
        (categorias, p) ->
        var titulo by remember { mutableStateOf(p?.titulo.orEmpty()) }
        var descripcion by remember { mutableStateOf(p?.descripcion.orEmpty()) }
        var ubicacion by remember { mutableStateOf(p?.ubicacion.orEmpty()) }
        var modalidad by remember { mutableStateOf(p?.modalidad ?: Modalidad.ONLINE) }
        var categoria by remember { mutableStateOf(p?.tipoServicio ?: categorias.firstOrNull()) }
        var borrar by remember { mutableStateOf(false) }
        val (ocupado, enviar) = accionRemota()
        Column(
            Modifier.verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            CabeceraCatalogo(
                volver,
                if (id == null) "Nueva publicación" else "Editar publicación",
            ) {
                if (id != null)
                    IconButton(onClick = { borrar = true }) {
                        Icon(
                            androidx.compose.ui.res.painterResource(
                                com.marponlac.logolling.R.drawable.ic_eliminar
                            ),
                            "Eliminar publicación",
                        )
                    }
            }
            OutlinedTextField(titulo, { titulo = it }, label = { Text("Título del servicio") })
            Selector("Categoría", categoria?.nombre.orEmpty(), categorias.map { it.nombre }) {
                categoria = categorias[it]
            }
            Selector("Modalidad", modalidad.name, Modalidad.entries.map { it.name }) {
                modalidad = Modalidad.entries[it]
            }
            OutlinedTextField(
                ubicacion,
                { ubicacion = it },
                label = { Text("Provincia y localidad") },
            )
            OutlinedTextField(
                descripcion,
                { descripcion = it },
                minLines = 3,
                label = { Text("Descripción") },
            )
            Row {
                TextButton(onClick = volver, enabled = !ocupado) { Text("Cancelar") }
                Button(
                    enabled =
                        !ocupado &&
                            titulo.isNotBlank() &&
                            titulo.length <= 100 &&
                            ubicacion.length <= 150 &&
                            descripcion.isNotBlank() &&
                            categoria != null,
                    onClick = {
                        enviar {
                            val oferta =
                                Oferta(
                                    titulo.trim(),
                                    descripcion.trim(),
                                    requireNotNull(categoria).id,
                                    modalidad,
                                    ubicacion.trim().ifEmpty { null },
                                    p?.imagen,
                                )
                            sesion.intercambio.guardar(id, oferta)
                            guardado(false)
                        }
                    },
                ) {
                    Text(if (id == null) "Crear publicación" else "Guardar cambios")
                }
            }
        }
        if (borrar && id != null)
            AlertDialog(
                onDismissRequest = { borrar = false },
                text = {
                    Text(
                        "¿Estás seguro de que quieres eliminar esta publicación? Los acuerdos activos impiden eliminarla."
                    )
                },
                dismissButton = { TextButton(onClick = { borrar = false }) { Text("Cancelar") } },
                confirmButton = {
                    TextButton(
                        enabled = !ocupado,
                        onClick = {
                            enviar {
                                sesion.intercambio.eliminar(id)
                                guardado(true)
                            }
                        },
                    ) {
                        Text("Eliminar")
                    }
                },
            )
    }
}

@Composable
private fun Selector(
    titulo: String,
    valor: String,
    opciones: List<String>,
    seleccionar: (Int) -> Unit,
) {
    var abierto by remember { mutableStateOf(false) }
    Box {
        OutlinedButton(onClick = { abierto = true }) { Text("$titulo · $valor") }
        DropdownMenu(abierto, { abierto = false }) {
            opciones.forEachIndexed { i, texto ->
                DropdownMenuItem(
                    { Text(texto) },
                    {
                        seleccionar(i)
                        abierto = false
                    },
                )
            }
        }
    }
}
