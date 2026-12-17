package com.marponlac.logolling.ui.screens.perfil

import android.widget.Toast
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.marponlac.logolling.data.remote.*
import com.marponlac.logolling.data.remote.api.*
import com.marponlac.logolling.data.remote.dto.*
import com.marponlac.logolling.data.remote.dto.FranjaDto
import com.marponlac.logolling.ui.components.*
import com.marponlac.logolling.ui.screens.auth.*
import com.marponlac.logolling.ui.theme.Primario
import com.marponlac.logolling.viewmodel.PerfilViewModel

internal fun PerfilDto.nota() =
    media?.let {
        "%.1f de 5 (%d valoraciones)"
            .format(java.util.Locale.forLanguageTag("es-ES"), it, valoraciones)
    } ?: "Sin valoraciones"

@Composable
internal fun PantallaPerfil(sesion: SesionApiLogolling, id: Long, abrir: (String) -> Unit) {
    val lista = rememberLazyListState()
    var revision by remember { mutableIntStateOf(0) }
    val vm = viewModel(key = "perfil/$id") { PerfilViewModel(sesion.intercambio, id) }
    val estado by vm.estado.collectAsStateWithLifecycle()
    LaunchedEffect(id, revision) { vm.cargar() }
    estado.error?.let {
        Text(it)
        TextButton(onClick = { vm.cargar() }) { Text("Reintentar") }
    }
    if (estado.error == null && estado.perfil == null) LinearProgressIndicator()
    key(revision) {
        estado.perfil?.let { perfil ->
            val propio = id == sesion.idUsuario
            val contexto = LocalContext.current
            var dialogo by remember { mutableStateOf("") }
            var editar by remember { mutableStateOf(false) }
            val cambios = remember { mutableStateMapOf<Pair<Int, String>, FranjaDto>() }
            val (ocupado, enviar) = accionRemota()
            LazyColumn(
                state = lista,
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                item {
                    if (propio)
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            TextButton(onClick = { dialogo = "perfil" }) { Text("Editar perfil") }
                        }
                    Row(
                        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        AvatarUsuario(
                            perfil.nombre + " " + perfil.apellidos,
                            perfil.fotoPerfil,
                            Modifier.size(80.dp),
                        )
                        Column {
                            Text(perfil.nombre, style = MaterialTheme.typography.headlineSmall)
                            Text(perfil.apellidos)
                            perfil.media?.let { media ->
                                Text(
                                    "★".repeat(media.toInt().coerceIn(0, 5)) +
                                        "☆".repeat(5 - media.toInt().coerceIn(0, 5)),
                                    color = com.marponlac.logolling.ui.theme.Acento,
                                )
                            }
                            Text(perfil.nota())
                        }
                    }
                    if (propio)
                        TextButton(
                            onClick = {
                                Toast.makeText(contexto, "Próximamente", Toast.LENGTH_SHORT).show()
                            }
                        ) {
                            Text("Cambiar foto")
                        }
                }
                item {
                    Text("Descripción", color = Primario)
                    Text(
                        perfil.descripcion.orEmpty(),
                        Modifier.fillMaxWidth()
                            .border(1.dp, Primario, RoundedCornerShape(12.dp))
                            .padding(12.dp),
                    )
                }
                item {
                    Text("Disponibilidad", color = Primario)
                    if (propio && !editar)
                        TextButton(onClick = { editar = true }) { Text("Editar disponibilidad") }
                    CalendarioDisponibilidad(
                        perfil.calendario + cambios.values,
                        id,
                        if (editar && !ocupado)
                            { fila -> cambios[fila.diaSemana to fila.hora.take(5)] = fila }
                        else null,
                    )
                    if (editar)
                        Row {
                            TextButton(
                                enabled = !ocupado,
                                onClick = {
                                    editar = false
                                    cambios.clear()
                                },
                            ) {
                                Text("Cancelar")
                            }
                            Button(
                                enabled = !ocupado,
                                onClick = {
                                    enviar {
                                        sesion.intercambio.semana(cambios.values.toList())
                                        revision++
                                    }
                                },
                            ) {
                                Text("Guardar disponibilidad")
                            }
                        }
                }
                item {
                    Text(if (propio) "Mis publicaciones" else "Publicaciones", color = Primario)
                    if (propio)
                        TextButton(onClick = { abrir("nueva") }) {
                            Text(
                                if (perfil.publicaciones.isEmpty()) "Crear mi primera publicación"
                                else "+ Crear publicación"
                            )
                        }
                    if (perfil.publicaciones.isEmpty())
                        Text(if (propio) "Todavía no tienes publicaciones" else "Sin publicaciones")
                }
                items(perfil.publicaciones) { dto ->
                    val p = dto.aModelo()
                    val ahora = java.time.ZonedDateTime.now(java.time.ZoneId.of("Europe/Madrid"))
                    val disponible =
                        perfil.calendario
                            .find {
                                it.diaSemana == ahora.dayOfWeek.value &&
                                    it.hora.take(2).toIntOrNull() == ahora.hour
                            }
                            ?.estado
                            ?: com.marponlac.logolling.data.model.EstadoDisponibilidad.NO_DISPONIBLE
                    Column(Modifier.clickable { abrir("detalle/${p.id}") }) {
                        TarjetaServicio(
                            p.titulo,
                            p.fotoAutor,
                            disponible,
                            nombre = p.nombreAutor.orEmpty(),
                            accion = {
                                if (propio)
                                    TextButton(onClick = { abrir("editar/${p.id}") }) {
                                        Text("Editar")
                                    }
                            },
                        ) {
                            Text(p.descripcion, maxLines = 2)
                            Text(p.tipoServicio.nombre)
                        }
                        p.imagen
                            ?.takeIf { it.isNotBlank() }
                            ?.let {
                                coil3.compose.AsyncImage(
                                    urlFotoPerfil(it),
                                    p.titulo,
                                    Modifier.fillMaxWidth().height(150.dp),
                                )
                            }
                    }
                }
                if (propio)
                    item {
                        TextButton(onClick = { abrir("historial") }) {
                            Text("Historial de servicios")
                        }
                        Text("Correo electrónico", color = Primario)
                        Text(sesion.identidad.email.orEmpty())
                        TextButton(onClick = { dialogo = "clave" }) { Text("Cambiar contraseña") }
                        TextButton(onClick = { dialogo = "contacto" }) {
                            Text("Contactar con administrador")
                        }
                        TextButton(onClick = { dialogo = "salir" }) { Text("Cerrar sesión") }
                    }
            }
            if (dialogo.isNotEmpty())
                key(dialogo) {
                    DialogoPerfil(
                        dialogo,
                        perfil,
                        sesion,
                        { dialogo = "" },
                        {
                            dialogo = ""
                            revision++
                        },
                    )
                }
        }
    }
}
