package com.marponlac.logolling.ui.screens.auth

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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.marponlac.logolling.ui.theme.*

@Composable
fun Login(
    modifier: Modifier = Modifier,
    cargando: Boolean,
    onLogin: (String, String) -> Unit,
    onRegistro: () -> Unit,
) {

    var email by rememberSaveable { mutableStateOf("") }

    var contrasenya by androidx.compose.runtime.remember { mutableStateOf("") }

    Box(modifier = modifier.fillMaxSize().background(Fondo), contentAlignment = Alignment.Center) {
        Column(
            modifier =
                Modifier.fillMaxWidth()
                    .widthIn(max = 450.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 48.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = "Inicio de sesión",
                color = Texto,
                fontSize = 27.sp,
                fontFamily = Iosevka,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(42.dp))

            CampoAcceso("Email", email, { email = it }, KeyboardType.Email)
            CampoAcceso("Contraseña", contrasenya, { contrasenya = it }, KeyboardType.Password)
            Requisitos(contrasenya)
            Spacer(modifier = Modifier.height(20.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                Text(text = "¿Aún no tienes cuenta? ", color = Texto, fontSize = 10.sp)

                Text(
                    text = "Registrarse",
                    color = Acento,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable { onRegistro() },
                )
            }

            Spacer(modifier = Modifier.height(50.dp))

            Button(
                onClick = { onLogin(email.trim(), contrasenya) },
                enabled =
                    !cargando &&
                        android.util.Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches() &&
                        contrasenya.isNotEmpty(),
                modifier = Modifier.height(48.dp),
                shape = RoundedCornerShape(50.dp),
                colors =
                    ButtonDefaults.buttonColors(
                        containerColor = Primario,
                        contentColor = Texto,
                        disabledContainerColor = Primario.copy(alpha = 0.5f),
                    ),
            ) {
                Text(text = "Iniciar sesión", fontSize = 13.sp, fontFamily = Iosevka)
            }
        }
    }
}
