package com.marponlac.logolling.ui.screens.perfil

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import com.marponlac.logolling.data.remote.*
import com.marponlac.logolling.data.remote.api.*
import com.marponlac.logolling.data.remote.dto.*
import com.marponlac.logolling.ui.components.*
import com.marponlac.logolling.ui.screens.auth.*

@Composable
internal fun DialogoPerfil(
    dialogo: String,
    perfil: PerfilDto,
    sesion: SesionApiLogolling,
    cerrar: () -> Unit,
    alGuardar: () -> Unit,
) {
    if (dialogo == "perfil")
        DatosRemotos(sesion.idUsuario, { sesion.intercambio.telefonoPropio() }) { telefono ->
            ContenidoDialogo(dialogo, perfil, sesion, telefono, cerrar, alGuardar)
        }
    else ContenidoDialogo(dialogo, perfil, sesion, "", cerrar, alGuardar)
}

@Composable
private fun ContenidoDialogo(
    dialogo: String,
    perfil: PerfilDto,
    sesion: SesionApiLogolling,
    telefonoInicial: String,
    cerrar: () -> Unit,
    alGuardar: () -> Unit,
) {
    var telefono by remember { mutableStateOf(telefonoInicial) }
    val (ocupado, enviar) = accionRemota()
    var nombre by remember { mutableStateOf(perfil.nombre) }
    var apellidos by remember { mutableStateOf(perfil.apellidos) }
    var descripcion by remember { mutableStateOf(perfil.descripcion.orEmpty()) }
    var actual by remember { mutableStateOf("") }
    var nueva by remember { mutableStateOf("") }
    var repetir by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = { if (!ocupado) cerrar() },
        title = {
            Text(
                when (dialogo) {
                    "salir" -> "¿Estás seguro de que quieres cerrar sesión?"
                    "contacto" -> "Contacto con administración"
                    "perfil" -> "Editar perfil"
                    else -> "Cambiar contraseña"
                }
            )
        },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                when (dialogo) {
                    "perfil" -> {
                        CampoAcceso("Nombre", nombre, { nombre = it })
                        CampoAcceso("Apellidos", apellidos, { apellidos = it })
                        CampoAcceso("Teléfono", telefono, { telefono = it }, KeyboardType.Phone)
                        OutlinedTextField(
                            descripcion,
                            { descripcion = it },
                            label = { Text("Descripción") },
                        )
                    }
                    "clave" -> {
                        CampoAcceso("Actual", actual, { actual = it }, KeyboardType.Password)
                        CampoAcceso(
                            "Nueva contraseña",
                            nueva,
                            { nueva = it },
                            KeyboardType.Password,
                        )
                        CampoAcceso(
                            "Confirmar contraseña",
                            repetir,
                            { repetir = it },
                            KeyboardType.Password,
                        )
                        Requisitos(nueva, repetir)
                    }
                    "contacto" -> Text("El proyecto aún no tiene un destinatario configurado.")
                }
            }
        },
        dismissButton = {
            TextButton(enabled = !ocupado, onClick = { cerrar() }) { Text("Cancelar") }
        },
        confirmButton = {
            Button(
                enabled =
                    !ocupado &&
                        (dialogo != "perfil" ||
                            nombre.isNotBlank() &&
                                nombre.length <= 50 &&
                                apellidos.isNotBlank() &&
                                apellidos.length <= 100 &&
                                descripcion.length <= 1000 &&
                                telefono.length <= 20) &&
                        (dialogo != "clave" ||
                            actual.isNotEmpty() &&
                                nueva.isNotBlank() &&
                                nueva.length in 8..100 &&
                                repetir == nueva),
                onClick = {
                    when (dialogo) {
                        "salir" -> SesionLogolling.cerrar()
                        "perfil" ->
                            enviar {
                                sesion.intercambio.editarPerfil(
                                    nombre,
                                    apellidos,
                                    descripcion,
                                    telefono,
                                )
                                alGuardar()
                            }
                        "clave" ->
                            enviar {
                                sesion.intercambio.clave(actual, nueva)
                                cerrar()
                            }
                        else -> cerrar()
                    }
                },
            ) {
                Text(
                    when (dialogo) {
                        "salir" -> "Cerrar sesión"
                        "contacto" -> "Entendido"
                        else -> "Guardar"
                    }
                )
            }
        },
    )
}
