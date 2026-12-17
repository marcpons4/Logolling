package com.marponlac.logolling.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.marponlac.logolling.R
import com.marponlac.logolling.ui.theme.Fondo
import com.marponlac.logolling.ui.theme.Primario
import com.marponlac.logolling.ui.theme.Texto

/** Comunica cada edición a la pantalla para actualizar los resultados mientras se escribe. */
@Composable
fun Buscador(texto: String, alEditar: (String) -> Unit, modifier: Modifier = Modifier) {
    val foco = LocalFocusManager.current
    val estilo = MaterialTheme.typography.bodyLarge
    BasicTextField(
        value = texto, onValueChange = { if (it.length <= 200) alEditar(it) },
        modifier = modifier.fillMaxWidth().background(Texto, CircleShape)
            .semantics { contentDescription = "Buscar" },
        singleLine = true,
        textStyle = estilo.copy(color = Fondo),
        cursorBrush = SolidColor(Primario),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { foco.clearFocus() }),
        decorationBox = { campo ->
            Row(Modifier.heightIn(min = 50.dp).padding(horizontal = 15.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.weight(1f)) {
                    if (texto.isEmpty()) Text("Buscar", style = estilo, color = Fondo.copy(alpha = 0.45f))
                    campo()
                }
                Icon(painterResource(R.drawable.ic_lupa), null, Modifier.size(24.dp), tint = Fondo)
            }
        }
    )
}
