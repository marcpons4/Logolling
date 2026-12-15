package com.marponlac.logolling

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.marponlac.logolling.data.remote.ApiClient

@Composable
fun PruebaConexionAPI(modifier : Modifier) {

    var resultado by remember {
        mutableStateOf("Conectando...")
    }

    LaunchedEffect(Unit) {

        try {

            val respuesta = ApiClient.api.obtenerUsuarios()

            if (respuesta.isSuccessful) {

                resultado = "Conexión correcta:\n${respuesta.body()}"

            } else {

                resultado = "Error HTTP: ${respuesta.code()}"
            }

        } catch (e: Exception) {

            resultado = "Error de conexión: ${e.message}"
        }
    }

    Text(text = resultado)
}