package com.marponlac.logolling.ui.screens.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.input.*
import androidx.compose.ui.unit.dp
import com.marponlac.logolling.ui.theme.*

@Composable
internal fun CampoAcceso(
    etiqueta: String,
    valor: String,
    cambiar: (String) -> Unit,
    tipo: KeyboardType = KeyboardType.Text,
    error: Boolean =
        tipo == KeyboardType.Email &&
            valor.isNotEmpty() &&
            !android.util.Patterns.EMAIL_ADDRESS.matcher(valor.trim()).matches(),
) {
    var visible by remember { mutableStateOf(false) }
    val clave = tipo == KeyboardType.Password
    val forma = RoundedCornerShape(14.dp)
    OutlinedTextField(
        valor,
        cambiar,
        Modifier.fillMaxWidth()
            .background(Brush.verticalGradient(listOf(Primario.copy(alpha = .20f), Fondo)), forma),
        singleLine = true,
        isError = error,
        shape = forma,
        label = { Text(etiqueta) },
        keyboardOptions = KeyboardOptions(keyboardType = tipo),
        visualTransformation =
            if (clave && !visible) PasswordVisualTransformation() else VisualTransformation.None,
        trailingIcon =
            if (clave) {
                {
                    IconButton(onClick = { visible = !visible }) {
                        Icon(
                            androidx.compose.ui.res.painterResource(
                                com.marponlac.logolling.R.drawable.ic_ojo_historial
                            ),
                            if (visible) "Ocultar contraseña" else "Mostrar contraseña",
                            tint = if (visible) Primario else Texto,
                        )
                    }
                }
            } else null,
    )
}

@Composable
internal fun Requisitos(clave: String, repetir: String? = null) {
    fun linea(cumple: Boolean, neutro: Boolean) =
        when {
            neutro -> "○" to Texto
            cumple -> "✓" to Color(0xff88cca6)
            else -> "✗" to Color(0xffff9191)
        }
    val filas =
        listOf(
            linea(clave.length in 8..100, clave.isEmpty()) to "Entre 8 y 100 caracteres",
            linea(clave.isNotBlank(), clave.isEmpty()) to
                "Contiene algún carácter distinto de espacio",
        ) +
            if (repetir != null)
                listOf(linea(clave == repetir, repetir.isEmpty()) to "Las contraseñas coinciden")
            else emptyList()
    filas.forEach { (marca, texto) ->
        Text(
            "${marca.first} $texto",
            color = marca.second,
            style = MaterialTheme.typography.bodySmall,
        )
    }
}
