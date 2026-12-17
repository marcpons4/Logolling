package com.marponlac.logolling.ui.screens.auth

import com.marponlac.logolling.ui.theme.*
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun Login(
    modifier: Modifier = Modifier,
    cargando: Boolean,

    onLogin: (String, String) -> Unit,

    onRegistro: () -> Unit
) {

    var email by rememberSaveable {
        mutableStateOf("")
    }

    var contrasenya by androidx.compose.runtime.remember {
        mutableStateOf("")
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Fondo),
        contentAlignment = Alignment.Center
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 450.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 48.dp),

            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text(
                text = "Inicio de sesión",
                color = Texto,
                fontSize = 27.sp,
                fontFamily = Iosevka,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(42.dp))

            Column(
                modifier = Modifier.fillMaxWidth()
            ) {

                Text(
                    text = "Email",
                    color = Texto,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(bottom = 5.dp)
                )

                CampoEmail(
                    email = email,
                    onValueChange = { email = it }
                )
            }

            Spacer(modifier = Modifier.height(36.dp))

            Column(
                modifier = Modifier.fillMaxWidth()
            ) {

                Text(
                    text = "Contraseña",
                    color = Texto,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(bottom = 5.dp)
                )

                CampoContrasenya(
                    contrasenya = contrasenya,
                    onValueChange = { contrasenya = it }
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {

                Text(
                    text = "¿Aún no tienes cuenta? ",
                    color = Texto,
                    fontSize = 10.sp
                )

                Text(
                    text = "Registrarse",
                    color = Acento,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,

                    modifier = Modifier.clickable {
                        onRegistro()
                    }
                )
            }

            Spacer(modifier = Modifier.height(50.dp))

            Button(
                onClick = {

                    onLogin(email.trim(), contrasenya)
                },

                enabled = !cargando && android.util.Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches() && contrasenya.isNotEmpty(),

                modifier = Modifier.height(48.dp),

                shape = RoundedCornerShape(50.dp),

                colors = ButtonDefaults.buttonColors(
                    containerColor = Primario,
                    contentColor = Texto,
                    disabledContainerColor = Primario.copy(alpha = 0.5f)
                )
            ) {

                Text(
                    text = "Iniciar sesión",
                    fontSize = 13.sp,
                    fontFamily = Iosevka
                )
            }
        }
    }
}

@Composable
fun CampoEmail(
    email: String,
    onValueChange: (String) -> Unit
) {

    TextField(
        value = email,

        onValueChange = { onValueChange(it) },

        placeholder = {
            Text(
                text = "Email",
                color = Texto.copy(alpha = 0.8f),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
                fontSize = 13.sp
            )
        },

        singleLine = true,

        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp),

        textStyle = TextStyle(
            color = Texto,
            textAlign = TextAlign.Center,
            fontSize = 13.sp
        ),

        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Email
        ),

        colors = TextFieldDefaults.colors(
            focusedContainerColor = Primario,
            unfocusedContainerColor = Primario,
            focusedTextColor = Texto,
            unfocusedTextColor = Texto,
            cursorColor = Texto,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent
        ),

        shape = RoundedCornerShape(12.dp)
    )
}

@Composable
fun CampoContrasenya(
    contrasenya: String,
    onValueChange: (String) -> Unit,

    etiqueta: String = "Contraseña"
) {

    TextField(
        value = contrasenya,

        onValueChange = { onValueChange(it) },

        placeholder = {
            Text(
                text = etiqueta,
                color = Texto.copy(alpha = 0.8f),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
                fontSize = 13.sp
            )
        },

        singleLine = true,

        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp),

        textStyle = TextStyle(
            color = Texto,
            textAlign = TextAlign.Center,
            fontSize = 13.sp
        ),

        visualTransformation = PasswordVisualTransformation(),

        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Password
        ),

        colors = TextFieldDefaults.colors(
            focusedContainerColor = Primario,
            unfocusedContainerColor = Primario,
            focusedTextColor = Texto,
            unfocusedTextColor = Texto,
            cursorColor = Texto,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent
        ),

        shape = RoundedCornerShape(12.dp)
    )
}
