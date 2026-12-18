package com.marponlac.logolling.ui.screens.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.*
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.marponlac.logolling.ui.theme.*
import com.marponlac.logolling.data.model.ClaveNueva

@Composable
fun Registro(
    modifier: Modifier,
    cargando: Boolean,
    volver: () -> Unit,
    registrar: (String, String, String, String) -> Unit,
) {
    var nombre by rememberSaveable { mutableStateOf("") }
    var apellidos by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var contraseña by androidx.compose.runtime.remember { mutableStateOf("") }
    var confirmarContraseña by androidx.compose.runtime.remember { mutableStateOf("") }
    val requisitos = ClaveNueva(contraseña)
    Column(
        modifier
            .fillMaxSize()
            .background(Fondo)
            .verticalScroll(rememberScrollState())
            .padding(40.dp),
        verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(modifier = Modifier.padding(vertical = 32.dp)) {
            Text("Registro", fontSize = 50.sp, color = Color.White)
        }
        CampoAcceso("Nombre", nombre, { nombre = it })
        CampoAcceso("Apellidos", apellidos, { apellidos = it })
        CampoAcceso("Email", email, { email = it }, KeyboardType.Email)
        CampoAcceso("Contraseña", contraseña, { contraseña = it }, KeyboardType.Password)
        Requisitos(requisitos)
        CampoAcceso(
            "Confirmar contraseña",
            confirmarContraseña,
            { confirmarContraseña = it },
            KeyboardType.Password,
            error = confirmarContraseña.isNotEmpty() && confirmarContraseña != contraseña,
        )
        CoincidenciaClave(contraseña, confirmarContraseña)
        Row() {
            TextButton(
                enabled = !cargando,
                onClick = volver,
                colors = ButtonDefaults.buttonColors(containerColor = Fondo, contentColor = Acento),
            ) {
                Text("Iniciar sesión")
            }
        }
        Spacer(Modifier.padding(4.dp))
        Row() {
            Button(
                enabled =
                    !cargando &&
                        nombre.trim().length in 1..50 &&
                        apellidos.trim().length in 1..100 &&
                        android.util.Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches() &&
                        email.trim().length <= 254 &&
                        requisitos.valida &&
                        contraseña == confirmarContraseña,
                onClick = { registrar(nombre.trim(), apellidos.trim(), email.trim(), contraseña) },
                colors =
                    ButtonDefaults.buttonColors(
                        containerColor = Primario,
                        contentColor = Color.White,
                    ),
            ) {
                Text("Registrarse")
            }
        }
    }
}
