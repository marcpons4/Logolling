package com.marponlac.logolling.ui.screens.auth

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.text.input.*
import androidx.compose.foundation.text.KeyboardOptions
import com.marponlac.logolling.ui.theme.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun Registro(modifier: Modifier, cargando: Boolean, volver: () -> Unit, registrar: (String,String,String,String) -> Unit) {
    var nombre by rememberSaveable { mutableStateOf("") }
    var apellidos by rememberSaveable {mutableStateOf("") }
    var email by rememberSaveable {mutableStateOf("") }
    var contraseña by androidx.compose.runtime.remember {mutableStateOf("") }
    var confirmarContraseña by androidx.compose.runtime.remember {mutableStateOf("") }
    Column(modifier.fillMaxSize().background(Fondo).verticalScroll(rememberScrollState()).padding(40.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Row(modifier = Modifier.padding(vertical = 32.dp)) {
            Text("Registro", fontSize = 50.sp, color = Color.White)
        }
        Row() {
            TextField(nombre, singleLine = true, onValueChange = {nombre = it},
                label = {Text("Nombre", color = Color.White)},
                colors = TextFieldDefaults.colors(unfocusedContainerColor = Primario,
                    focusedContainerColor = Primario,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    cursorColor = Color.White
                ))
        }
        Spacer(Modifier.padding(4.dp))
        Row() {
            TextField(apellidos, singleLine = true, onValueChange = {apellidos = it},
                label = {Text("Apellidos", color = Color.White)},
                colors = TextFieldDefaults.colors(unfocusedContainerColor = Primario,
                    focusedContainerColor = Primario,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    cursorColor = Color.White
                ))
        }
        Spacer(Modifier.padding(4.dp))
        Row() {
            TextField(email, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email), onValueChange = {email = it},
                label = {Text("Email", color = Color.White)},
                colors = TextFieldDefaults.colors(unfocusedContainerColor = Primario,
                    focusedContainerColor = Primario,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    cursorColor = Color.White
                ))
        }
        Spacer(Modifier.padding(4.dp))
        Row() {
            TextField(contraseña, singleLine = true, visualTransformation = PasswordVisualTransformation(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password), onValueChange = {contraseña = it},
                label = {Text("Contraseña", color = Color.White)},
                colors = TextFieldDefaults.colors(unfocusedContainerColor = Primario,
                    focusedContainerColor = Primario,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    cursorColor = Color.White
                ))
        }
        Spacer(Modifier.padding(4.dp))
        Row() {
            TextField(confirmarContraseña, singleLine = true, visualTransformation = PasswordVisualTransformation(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password), onValueChange = {confirmarContraseña = it},
                label = {Text("Confirmar contraseña", color = Color.White)},
                colors = TextFieldDefaults.colors(unfocusedContainerColor = Primario,
                    focusedContainerColor = Primario,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    cursorColor = Color.White
                ))

        }
        if (confirmarContraseña.isNotEmpty() && confirmarContraseña != contraseña) Text("Las contraseñas no coinciden")
        Row() {
            TextButton(enabled = !cargando, onClick = volver, colors = ButtonDefaults.buttonColors(containerColor = Fondo, contentColor = Acento)) {
                Text("Iniciar sesión")
            }
        }
        Spacer(Modifier.padding(4.dp))
        Row() {
            Button(enabled = !cargando && nombre.trim().length in 1..50 && apellidos.trim().length in 1..100 && android.util.Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches() && email.trim().length <= 254 && contraseña.length in 8..100 && contraseña == confirmarContraseña, onClick = { registrar(nombre.trim(), apellidos.trim(), email.trim(), contraseña) }, colors = ButtonDefaults.buttonColors(containerColor = Primario, contentColor = Color.White)) {
                Text("Registrarse")
            }
        }

    }
}