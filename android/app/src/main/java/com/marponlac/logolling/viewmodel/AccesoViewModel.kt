package com.marponlac.logolling.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.marponlac.logolling.data.remote.RetrofitClient
import com.marponlac.logolling.data.remote.SesionLogolling
import com.marponlac.logolling.data.remote.dto.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException

internal data class EstadoAcceso(val cargando: Boolean = false, val error: String? = null)

internal class AccesoViewModel : ViewModel() {
    private val actual = MutableStateFlow(EstadoAcceso())
    val estado = actual.asStateFlow()

    fun limpiarError() {
        actual.value = EstadoAcceso()
    }

    fun entrar(email: String, clave: String) =
        enviar(false) { RetrofitClient.auth.login(LoginDto(email, clave)) }

    fun registrar(nombre: String, apellidos: String, email: String, clave: String) =
        enviar(true) { RetrofitClient.auth.registro(RegistroDto(nombre, apellidos, email, clave)) }

    // El ViewModel mantiene la petición en curso al girar la pantalla.
    private fun enviar(registro: Boolean, peticion: suspend () -> TokenDto) {
        if (actual.value.cargando) return
        actual.value = EstadoAcceso(cargando = true)
        viewModelScope.launch {
            var tokenRecibido = false
            try {
                val token = peticion().token
                tokenRecibido = true
                SesionLogolling.conectar(token)
                actual.value = EstadoAcceso()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val codigo = (e as? HttpException)?.code()
                val mensaje =
                    when {
                        tokenRecibido -> "No se pudo cargar el perfil. Vuelve a iniciar sesión."
                        registro && codigo == 409 -> "Este email ya está registrado"
                        !registro && codigo in listOf(401, 409) -> "Email o contraseña incorrectos"
                        registro && codigo == 400 ->
                            "Revisa los datos del registro y los requisitos de la contraseña."
                        codigo != null && codigo >= 500 ->
                            "Servidor no disponible. Inténtalo más tarde."
                        codigo != null -> "No se pudo completar el acceso ($codigo)"
                        else -> "No se pudo conectar con Logolling"
                    }
                actual.value = EstadoAcceso(error = mensaje)
            }
        }
    }
}
