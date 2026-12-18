package com.marponlac.logolling.ui.screens.publicaciones

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.rememberViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.marponlac.logolling.data.model.*
import com.marponlac.logolling.data.remote.*
import com.marponlac.logolling.data.remote.dto.Oferta
import com.marponlac.logolling.ui.components.*
import com.marponlac.logolling.ui.theme.Primario
import com.marponlac.logolling.ui.theme.Texto
import com.marponlac.logolling.viewmodel.EditorImagenViewModel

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
        var seleccion by remember { mutableStateOf(p?.tiposServicio.orEmpty().map { it.id }.toSet()) }
        var borrar by remember { mutableStateOf(false) }
        val intento = rememberSaveable { java.util.UUID.randomUUID().toString() }
        val editor: EditorImagenViewModel = viewModel(viewModelStoreOwner = rememberViewModelStoreOwner())
        val foto by editor.estado.collectAsStateWithLifecycle()
        val (borrando, enviar) = accionRemota()
        val ocupado = foto.ocupado || borrando
        LaunchedEffect(foto.guardado) {
            if (foto.guardado) guardado(false)
        }
        Column(
            Modifier.verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            CabeceraCatalogo(
                volver,
                if (id == null) "Nueva publicación" else "Editar publicación",
            ) {
                if (id != null)
                    IconButton(onClick = { borrar = true }, enabled = !ocupado) {
                        Icon(
                            androidx.compose.ui.res.painterResource(
                                com.marponlac.logolling.R.drawable.ic_eliminar
                            ),
                            "Eliminar publicación",
                        )
                    }
            }
            OutlinedTextField(titulo, { titulo = it }, label = { Text("Título del servicio") })
            Text("Categorías (elige al menos una)")
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                categorias.forEach { categoria ->
                    FilterChip(
                        selected = categoria.id in seleccion,
                        onClick = {
                            seleccion = if (categoria.id in seleccion) seleccion - categoria.id
                                else seleccion + categoria.id
                        },
                        enabled = !ocupado,
                        label = { Text(categoria.nombre) },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = Primario,
                            labelColor = Texto,
                            selectedContainerColor = Texto,
                            selectedLabelColor = Primario,
                        ),
                    )
                }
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
            CampoImagen(editor, foto, p?.imagen)
            Row {
                TextButton(onClick = volver, enabled = !ocupado) { Text("Cancelar") }
                Button(
                    enabled =
                        !ocupado &&
                            titulo.isNotBlank() &&
                            titulo.length <= 100 &&
                            ubicacion.length <= 150 &&
                            descripcion.isNotBlank() &&
                            seleccion.isNotEmpty(),
                    onClick = {
                        val oferta = Oferta(
                            titulo.trim(), descripcion.trim(), seleccion.sorted(), modalidad,
                            ubicacion.trim().ifEmpty { null },
                        )
                        editor.guardar { imagen, quitarImagen ->
                            sesion.intercambio.guardar(id, oferta, imagen, quitarImagen, intento)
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
