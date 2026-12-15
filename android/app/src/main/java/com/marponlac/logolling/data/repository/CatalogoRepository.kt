package com.marponlac.logolling.data.repository

import com.google.gson.JsonParseException
import com.google.gson.stream.MalformedJsonException
import com.marponlac.logolling.data.remote.api.CatalogoApi
import com.marponlac.logolling.data.remote.dto.requerido
import retrofit2.HttpException
import retrofit2.Response
import java.io.EOFException
import java.io.IOException

sealed class ErrorCatalogo(mensaje: String, causa: Exception) : Exception(mensaje, causa) {
    class Red(causa: IOException) : ErrorCatalogo("No se pudo conectar con Logolling", causa)
    class Http(val codigo: Int, causa: HttpException) : ErrorCatalogo("Error del servidor ($codigo)", causa)
    class Respuesta(causa: Exception) : ErrorCatalogo("El servidor devolvió datos incorrectos", causa)
}

class CatalogoRepository(private val api: CatalogoApi) {
    suspend fun obtenerCategorias() = solicitar {
        api.obtenerCategorias().contenido().map { requerido(it).aModelo() }
    }

    suspend fun obtenerPublicaciones(texto: String?, categoria: Int?, pagina: Int, limite: Int) = solicitar {
        val respuesta = api.obtenerPublicaciones(texto, categoria, pagina, limite).contenido().aModelo()
        if (respuesta.pagina != pagina || respuesta.elementos.size > limite ||
            (respuesta.haySiguiente && respuesta.elementos.isEmpty())) {
            throw JsonParseException("Paginación inconsistente en la respuesta")
        }
        respuesta
    }

    suspend fun obtenerPublicacion(id: Long) = solicitar {
        val publicacion = api.obtenerPublicacion(id).contenido().aModelo()
        if (publicacion.id != id) throw JsonParseException("El ID de la publicación no coincide")
        publicacion
    }

    suspend fun obtenerDisponibilidad(id: Long) = solicitar {
        api.obtenerDisponibilidad(id).contenido().aModelo()
    }

    private fun <T : Any> Response<T>.contenido(): T {
        if (!isSuccessful) {
            errorBody()?.close()
            throw HttpException(this)
        }
        return requerido(body())
    }

    // Las llamadas suspend de Retrofit cancelan OkHttp al cancelar la corrutina.
    private suspend fun <T> solicitar(peticion: suspend () -> T): T = try {
        peticion()
    } catch (error: HttpException) {
        throw ErrorCatalogo.Http(error.code(), error)
    } catch (error: JsonParseException) {
        throw ErrorCatalogo.Respuesta(error)
    } catch (error: MalformedJsonException) {
        throw ErrorCatalogo.Respuesta(error)
    } catch (error: EOFException) {
        throw ErrorCatalogo.Respuesta(error)
    } catch (error: IOException) {
        throw ErrorCatalogo.Red(error)
    }
}
