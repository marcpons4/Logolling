package com.marponlac.logolling.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.marponlac.logolling.data.model.BorradorPublicacion
import com.marponlac.logolling.data.model.EstadoDisponibilidad
import com.marponlac.logolling.data.model.FranjaSemanal
import com.marponlac.logolling.data.model.Modalidad
import com.marponlac.logolling.data.model.TipoServicio
import com.marponlac.logolling.data.repository.ErrorCatalogo
import com.marponlac.logolling.ui.components.etiqueta
import com.marponlac.logolling.ui.theme.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch

@Composable
fun CrearPublicacionScreen(
    categorias: List<TipoServicio>,
    margen: PaddingValues,
    volver: () -> Unit,
    alCrear: (suspend (BorradorPublicacion) -> Unit)?,
    alCrearse: () -> Unit,
    cargandoCategorias: Boolean = false,
    errorCategorias: String? = null,
    reintentarCategorias: () -> Unit = {}
) {
    var titulo by rememberSaveable { mutableStateOf("") }
    var descripcion by rememberSaveable { mutableStateOf("") }
    var ubicacion by rememberSaveable { mutableStateOf("") }
    var categoriaId by rememberSaveable { mutableStateOf<Int?>(null) }
    var modalidad by rememberSaveable { mutableStateOf<Modalidad?>(null) }
    var imagen by rememberSaveable { mutableStateOf<String?>(null) }
    val contexto = LocalContext.current
    val alcance = rememberCoroutineScope()
    var guardando by remember { mutableStateOf(false) }
    var error by rememberSaveable { mutableStateOf<String?>(null) }
    val selector = rememberLauncherForActivityResult(PickVisualMedia()) { uri ->
        if (uri != null) {
            try {
                contexto.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
                error = null
            } catch (_: SecurityException) {
                error = "Puede que tengas que volver a seleccionar la imagen al reabrir la aplicación."
            }
            imagen = uri.toString()
        }
    }

    // Borrador local. Cada día de la semana tiene 24 franjas de una hora.
    var franjas by rememberSaveable { mutableStateOf(IntArray(7 * 24)) }
    val opciones = listOf(null, EstadoDisponibilidad.DISPONIBLE,
        EstadoDisponibilidad.PREGUNTAR, EstadoDisponibilidad.NO_DISPONIBLE)

    FichaServicio(margen, volver) {
        CampoServicio(titulo, "Título", esTitulo = true) { titulo = it }
        if (cargandoCategorias) AvisoFicha("Cargando categorías…")
        if (errorCategorias != null) ErrorConReintento(errorCategorias, reintentarCategorias)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SelectorEtiqueta(
                categorias.find { it.id == categoriaId }?.nombre ?: "Categoría",
                categorias, { it.nombre }
            ) { categoriaId = it.id }
            SelectorEtiqueta(modalidad?.etiqueta ?: "Modalidad", Modalidad.entries, { it.etiqueta }) {
                modalidad = it
            }
        }
        CampoServicio(ubicacion, "Ubicación") { ubicacion = it }
        Box(
            fotoServicio.border(1.dp, MoradoEtiqueta, RoundedCornerShape(10.dp))
                .clickable { selector.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly)) },
            contentAlignment = Alignment.Center
        ) {
            if (imagen == null) {
                Text("+  Seleccionar fotografía")
            } else {
                AsyncImage(imagen, "Cambiar fotografía", Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
            }
        }
        if (imagen != null) {
            TextButton(onClick = { imagen = null }) { Text("Quitar fotografía", fontFamily = Inter) }
        }
        CampoServicio(descripcion, "Descripción", multilinea = true) { descripcion = it }
        CalendarioSemanal(
            estado = { dia, hora -> opciones[franjas[(dia - 1) * 24 + hora]] },
            alPulsar = { dia, hora ->
                val indice = (dia - 1) * 24 + hora
                franjas = franjas.copyOf().apply { this[indice] = (this[indice] + 1) % opciones.size }
            }
        )
        AvisoFicha("Toca una franja para cambiarla entre disponible, preguntar y no disponible.")
        error?.let { AvisoFicha(it) }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(
                modifier = Modifier.weight(1f),
                enabled = !guardando,
                colors = ButtonDefaults.buttonColors(containerColor = Primario, contentColor = Texto),
                onClick = {
                    if (guardando) return@Button
                    val borrador = BorradorPublicacion(
                        titulo.trim(), descripcion.trim(), categoriaId?.takeIf { id ->
                            categorias.any { it.id == id }
                        },
                        modalidad, ubicacion.trim().ifEmpty { null }, imagen?.let(Uri::parse),
                        franjas.indices.mapNotNull { indice ->
                            opciones[franjas[indice]]?.let { FranjaSemanal(indice / 24 + 1, indice % 24, it) }
                        }
                    )
                    error = borrador.validar()
                    if (error != null) return@Button
                    if (alCrear == null) {
                        error = "Borrador conservado. La creación requiere la API autenticada."
                        return@Button
                    }
                    guardando = true
                    alcance.launch {
                        try {
                            alCrear(borrador)
                            ensureActive()
                            alCrearse()
                        } catch (fallo: CancellationException) {
                            throw fallo
                        } catch (fallo: Exception) {
                            error = (fallo as? ErrorCatalogo)?.message ?: "No se pudo crear la publicación. Reintenta."
                        } finally {
                            guardando = false
                        }
                    }
                }
            ) {
                Text(if (guardando) "Guardando…" else "Crear", fontFamily = Inter)
            }
            TextButton(onClick = volver, modifier = Modifier.weight(1f), enabled = !guardando) {
                Text("Cancelar", fontFamily = Inter, color = Texto)
            }
        }
        if (alCrear == null) AvisoFicha("Borrador local")
    }
}

@Composable
private fun CampoServicio(
    valor: String, etiqueta: String, esTitulo: Boolean = false, multilinea: Boolean = false,
    alCambiar: (String) -> Unit
) {
    val estilo = if (esTitulo) tituloServicio else LocalTextStyle.current
    BasicTextField(
        value = valor,
        onValueChange = alCambiar,
        singleLine = !multilinea,
        minLines = if (multilinea) 3 else 1,
        textStyle = estilo,
        cursorBrush = SolidColor(Texto),
        modifier = Modifier.fillMaxWidth().semantics { contentDescription = etiqueta }
            .border(1.dp, Texto.copy(alpha = 0.4f), RoundedCornerShape(10.dp)).padding(10.dp),
        decorationBox = { campo ->
            Box {
                if (valor.isEmpty()) {
                    Text(etiqueta, Modifier.fillMaxWidth(), style = estilo, color = Texto.copy(alpha = 0.7f))
                }
                campo()
            }
        }
    )
}

@Composable
private fun <T> SelectorEtiqueta(
    etiqueta: String, opciones: List<T>, nombre: (T) -> String, elegir: (T) -> Unit
) {
    var abierto by remember { mutableStateOf(false) }
    Box {
        EtiquetaServicio(
            etiqueta,
            Modifier.clickable(enabled = opciones.isNotEmpty()) { abierto = true },
            desplegable = true
        )
        DropdownMenu(expanded = abierto, onDismissRequest = { abierto = false }, containerColor = Fondo) {
            opciones.forEach { opcion ->
                DropdownMenuItem(
                    text = { Text(nombre(opcion), fontFamily = Inter, fontSize = 16.sp) },
                    onClick = {
                        elegir(opcion)
                        abierto = false
                    }
                )
            }
        }
    }
}
