package com.marponlac.logolling.Pantallas

// ================= IMPORTACIONES =================

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// ================= COLORES DE LA APLICACIÓN =================

// Definimos los colores para reutilizarlos en toda la pantalla.
private val primario = Color(0xFF874783)
private val fondo = Color(0xFF0A0A14)
private val acento = Color(0xFF35B8D0)
private val texto = Color(0xFFFFFFFF)


// ============================================================
// PANTALLA PRINCIPAL DEL LOGIN
// ============================================================

@Composable
fun Login(
    modifier: Modifier = Modifier,

    // Función que se ejecutará al pulsar iniciar sesión.
    // Recibirá el usuario y la contraseña.
    onLogin: (String, String) -> Unit,

    // Función que permitirá acceder a la pantalla de registro.
    onRegistro: () -> Unit
) {

    // ================= ESTADOS =================

    // Variable donde almacenamos el usuario introducido.
    var usuario by rememberSaveable {
        mutableStateOf("")
    }

    // Variable donde almacenamos la contraseña.
    var contrasenya by rememberSaveable {
        mutableStateOf("")
    }

    // Variable donde almacenamos la confirmación de la contraseña.
    var confirmarContrasenya by rememberSaveable {
        mutableStateOf("")
    }

    // Comprobamos que las dos contraseñas coincidan.
    val contrasenyasCoinciden =
        contrasenya.isNotEmpty() &&
                contrasenya == confirmarContrasenya

    // ================= DISEÑO =================

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(fondo),
        contentAlignment = Alignment.Center
    ) {

        // Columna que contiene todos los elementos del login.
        // verticalScroll permite utilizar la pantalla si el teclado
        // reduce el espacio disponible.
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 450.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 48.dp),

            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            // ================= TÍTULO =================

            Text(
                text = "Inicio de sesión",
                color = texto,
                fontSize = 27.sp,
                fontFamily = FontFamily.Monospace,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(42.dp))

            // ================= CAMPO USUARIO =================

            Column(
                modifier = Modifier.fillMaxWidth()
            ) {

                // Etiqueta situada encima del campo.
                Text(
                    text = "Usuario",
                    color = texto,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(bottom = 5.dp)
                )

                // Campo donde se introduce el usuario o correo.
                CampoUsuario(
                    usuario = usuario,
                    onValueChange = { usuario = it }
                )
            }

            Spacer(modifier = Modifier.height(36.dp))

            // ================= CAMPO CONTRASEÑA =================

            Column(
                modifier = Modifier.fillMaxWidth()
            ) {

                Text(
                    text = "Contraseña",
                    color = texto,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(bottom = 5.dp)
                )

                // Campo donde se introduce la contraseña.
                CampoContrasenya(
                    contrasenya = contrasenya,
                    onValueChange = { contrasenya = it }
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // ================= CONFIRMAR CONTRASEÑA =================

            Column(
                modifier = Modifier.fillMaxWidth()
            ) {

                // Etiqueta situada encima del campo.
                Text(
                    text = "Confirmar contraseña",
                    color = texto,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(bottom = 5.dp)
                )

                // Campo donde se vuelve a introducir la contraseña.
                CampoContrasenya(
                    contrasenya = confirmarContrasenya,
                    onValueChange = { confirmarContrasenya = it },
                    etiqueta = "Confirmar contraseña"
                )

                // Mostramos un mensaje cuando las contraseñas no coinciden.
                if (confirmarContrasenya.isNotEmpty() &&
                    !contrasenyasCoinciden) {

                    Text(
                        text = "Las contraseñas no coinciden",
                        color = Color.Red,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(top = 5.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // ================= ENLACE DE REGISTRO =================

            // Colocamos el mensaje y el enlace en una misma fila.
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {

                Text(
                    text = "¿Aún no tienes cuenta? ",
                    color = texto,
                    fontSize = 10.sp
                )

                Text(
                    text = "Registrarse",
                    color = acento,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,

                    // Al pulsar se ejecuta la navegación al registro.
                    modifier = Modifier.clickable {
                        onRegistro()
                    }
                )
            }

            Spacer(modifier = Modifier.height(50.dp))

            // ================= BOTÓN INICIAR SESIÓN =================

            Button(
                onClick = {
                    // Enviamos los datos a la función de autenticación.
                    // La comprobación de la base de datos se añadirá después.
                    onLogin(usuario.trim(), contrasenya)
                },

                // Solo se permite pulsar si los tres campos están completos
                // y las dos contraseñas coinciden.
                enabled = usuario.isNotBlank() &&
                        contrasenya.isNotBlank() &&
                        confirmarContrasenya.isNotBlank() &&
                        contrasenyasCoinciden,

                modifier = Modifier.height(48.dp),

                // Forma redondeada del botón.
                shape = RoundedCornerShape(50.dp),

                colors = ButtonDefaults.buttonColors(
                    containerColor = primario,
                    contentColor = texto,
                    disabledContainerColor = primario.copy(alpha = 0.5f)
                )
            ) {

                Text(
                    text = "Iniciar sesión",
                    fontSize = 13.sp,
                    fontFamily = FontFamily.Monospace
                )
            }
        }
    }
}


// ============================================================
// COMPONENTE PARA INTRODUCIR EL USUARIO
// ============================================================

@Composable
fun CampoUsuario(
    usuario: String,
    onValueChange: (String) -> Unit
) {

    TextField(
        value = usuario,

        // Actualizamos el estado cuando el usuario escribe.
        onValueChange = { onValueChange(it) },

        // Texto que aparece cuando el campo está vacío.
        placeholder = {
            Text(
                text = "Usuario",
                color = texto.copy(alpha = 0.8f),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
                fontSize = 13.sp
            )
        },

        singleLine = true,

        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp),

        // Centramos el texto introducido.
        textStyle = TextStyle(
            color = texto,
            textAlign = TextAlign.Center,
            fontSize = 13.sp
        ),

        // Indicamos que se puede introducir un usuario o correo.
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Email
        ),

        // Configuramos los colores del campo.
        colors = TextFieldDefaults.colors(
            focusedContainerColor = primario,
            unfocusedContainerColor = primario,
            focusedTextColor = texto,
            unfocusedTextColor = texto,
            cursorColor = texto,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent
        ),

        // Redondeamos las esquinas del campo.
        shape = RoundedCornerShape(12.dp)
    )
}


// ============================================================
// COMPONENTE PARA INTRODUCIR LA CONTRASEÑA
// ============================================================

@Composable
fun CampoContrasenya(
    contrasenya: String,
    onValueChange: (String) -> Unit,

    // Permite utilizar el componente para ambos campos.
    etiqueta: String = "Contraseña"
) {

    TextField(
        value = contrasenya,

        // Actualizamos la contraseña cuando el usuario escribe.
        onValueChange = { onValueChange(it) },

        placeholder = {
            Text(
                text = etiqueta,
                color = texto.copy(alpha = 0.8f),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
                fontSize = 13.sp
            )
        },

        singleLine = true,

        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp),

        // Centramos el texto de la contraseña.
        textStyle = TextStyle(
            color = texto,
            textAlign = TextAlign.Center,
            fontSize = 13.sp
        ),

        // Ocultamos los caracteres de la contraseña.
        visualTransformation = PasswordVisualTransformation(),

        // Mostramos el teclado de tipo contraseña.
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Password
        ),

        colors = TextFieldDefaults.colors(
            focusedContainerColor = primario,
            unfocusedContainerColor = primario,
            focusedTextColor = texto,
            unfocusedTextColor = texto,
            cursorColor = texto,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent
        ),

        shape = RoundedCornerShape(12.dp)
    )
}
