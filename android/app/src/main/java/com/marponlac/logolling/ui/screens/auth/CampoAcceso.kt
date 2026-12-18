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
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import com.marponlac.logolling.data.model.ClaveNueva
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
internal fun Requisitos(clave: ClaveNueva) {
    val filas = listOf(
        clave.longitud to "Entre 8 y 100 caracteres",
        clave.mayuscula to "Al menos una mayúscula",
        clave.numero to "Al menos un número",
        clave.especial to "Al menos un carácter especial",
    )
    filas.forEach { (cumple, texto) ->
        Text(
            text = "${if (cumple) "✓" else "✗"} $texto",
            modifier = Modifier.semantics {
                stateDescription = if (cumple) "Cumplido" else "Pendiente"
            },
            color = if (cumple) Color(0xff88cca6) else Color(0xffff9191),
            style = MaterialTheme.typography.bodySmall,
        )
    }
}

@Composable
internal fun CoincidenciaClave(clave: String, confirmacion: String) {
    if (confirmacion.isNotEmpty()) {
        val coincide = clave == confirmacion
        Text(
            if (coincide) "✓ Las contraseñas coinciden" else "✗ Las contraseñas no coinciden",
            color = if (coincide) Color(0xff88cca6) else Color(0xffff9191),
            style = MaterialTheme.typography.bodySmall,
        )
    }
}
