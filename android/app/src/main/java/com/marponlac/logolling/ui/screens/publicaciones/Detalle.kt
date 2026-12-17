package com.marponlac.logolling.ui.screens.publicaciones

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.marponlac.logolling.data.model.Publicacion
import com.marponlac.logolling.data.remote.*
import com.marponlac.logolling.ui.components.*
import com.marponlac.logolling.ui.screens.perfil.*

@Composable
internal fun Detalle(
    id: Long,
    sesion: SesionApiLogolling,
    favorito: Boolean,
    alternar: (Publicacion) -> Unit,
    abrir: (String) -> Unit,
    volver: () -> Unit,
) {
    DatosRemotos(id, { sesion.intercambio.detalle(id, sesion.idUsuario) }) {
        (p, perfil, acuerdo, disponibilidad) ->
        val activo = acuerdo?.estado in listOf("PENDIENTE", "ACEPTADO", "EN_CURSO")
        val (ocupado, enviar) = accionRemota()
        Column(
            Modifier.verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            CabeceraCatalogo(volver) { Favorito(favorito) { alternar(p) } }
            Row(
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                horizontalArrangement = Arrangement.End,
                modifier = Modifier.fillMaxWidth(),
            ) {
                TextButton(onClick = { abrir("perfil/${p.idUsuario}") }) {
                    Text(p.nombreAutor.orEmpty())
                }
                AvatarUsuario(p.nombreAutor.orEmpty(), p.fotoAutor, Modifier.size(60.dp))
            }
            Text(perfil.nota())
            Text(p.titulo, style = MaterialTheme.typography.headlineMedium)
            Text(
                listOfNotNull(p.tipoServicio.nombre, p.modalidad.name, p.ubicacion)
                    .joinToString(" · ")
            )
            p.imagen
                ?.takeIf { it.isNotBlank() }
                ?.let {
                    AsyncImage(urlFotoPerfil(it), p.titulo, Modifier.fillMaxWidth().height(180.dp))
                }
            Text("Descripción")
            Text(p.descripcion)
            disponibilidad?.let { Text(it.etiqueta) }
            Text("Disponibilidad")
            CalendarioDisponibilidad(perfil.calendario, p.idUsuario)
            if (p.idUsuario == sesion.idUsuario)
                Button(onClick = { abrir("editar/$id") }) { Text("Editar publicación") }
            else
                Button(
                    enabled = !ocupado,
                    onClick = {
                        enviar {
                            val chat =
                                if (activo) sesion.intercambio.chatExistente(id, sesion.idUsuario)
                                else sesion.intercambio.solicitar(id)
                            abrir("chat/$chat")
                        }
                    },
                ) {
                    Text(if (activo) "Continuar conversación" else "Solicitar servicio")
                }
        }
    }
}
