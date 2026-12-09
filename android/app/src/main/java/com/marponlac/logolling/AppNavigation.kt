package com.marponlac.logolling

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.marponlac.logolling.Pantallas.Login

import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.fillMaxSize
import com.marponlac.logolling.ui.theme.screens.Registro


// Definimos las rutas de las diferentes pantallas.
sealed class Pantalla(val ruta: String) {

    object Login : Pantalla("login")

    object Registro : Pantalla("registro")

    object Inicio : Pantalla("inicio")
}

@Composable
fun Navegacion() {

    // Controlador que administra los cambios de pantalla.
    val navController = rememberNavController()

    // Definimos las pantallas disponibles en la aplicación.
    NavHost(
        navController = navController,
        startDestination = Pantalla.Login.ruta
    ) {

        // Primera pantalla: Login.
        composable(Pantalla.Login.ruta) {

            Login(

                onLogin = { usuario, contrasenya ->

                    // PENDIENTE:
                    // Comprobar los datos con la base de datos.
                    // Solo si la autenticación es correcta,
                    // navegaremos a la pantalla de inicio.

                },

                onRegistro = {

                    // Navegamos a la pantalla de registro.
                    navController.navigate(Pantalla.Registro.ruta)
                }
            )
        }

        // Segunda pantalla: Registro.
        composable(Pantalla.Registro.ruta) {
            Registro(
                modifier = Modifier.fillMaxSize()
            )
        }

        // Tercera pantalla: Inicio.
        composable(Pantalla.Inicio.ruta) {

            // PENDIENTE:
            // Aquí incorporaremos la pantalla principal
            // donde se podrán consultar los servicios.
        }
    }
}
