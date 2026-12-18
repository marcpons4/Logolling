package com.marponlac.logolling.data.repository

import com.marponlac.logolling.data.model.*
import com.marponlac.logolling.data.remote.api.*
import com.marponlac.logolling.data.remote.parteMultipart
import com.marponlac.logolling.data.remote.dto.*
import com.marponlac.logolling.data.remote.dto.FranjaDto
import retrofit2.HttpException
import retrofit2.Response

/** Reúne las lecturas que necesita cada pantalla y adapta las respuestas opcionales de Spring. */
internal class IntercambioRepository(
    private val api: IntercambioApi,
    private val catalogo: CatalogoApi,
) {
    suspend fun perfil(id: Long) = api.perfil(id)

    suspend fun semana(cambios: List<FranjaDto>) = api.semana(Semana(cambios))

    suspend fun telefonoPropio() = api.identidad().telefono.orEmpty()

    suspend fun editarPerfil(datos: DatosPerfil, foto: ImagenSeleccionada?, quitarFoto: Boolean) =
        api.editarPerfil(datos, foto?.parteMultipart(), quitarFoto)

    suspend fun clave(actual: String, nueva: String) =
        api.clave(mapOf("actual" to actual, "nueva" to nueva))

    suspend fun acuerdo(chat: Long) = opcional(api.acuerdo(chat))

    suspend fun cambiar(id: Long, estado: String) = api.cambiar(id, estado)

    suspend fun chatExistente(publicacion: Long, solicitante: Long) =
        requireNotNull(
            api.bandeja()
                .first { it.idPublicacion == publicacion && it.idInteresado == solicitante }
                .idConversacion
        )

    suspend fun solicitar(id: Long) = api.solicitar(id).idConversacion

    suspend fun eliminar(id: Long) = api.eliminar(id)

    suspend fun guardar(
        id: Long?, oferta: Oferta, imagen: ImagenSeleccionada? = null, quitarImagen: Boolean = false,
        intento: String? = null,
    ) {
        // El alta y su imagen se envían juntas para poder reintentar una subida rechazada.
        val parte = imagen?.parteMultipart()
        if (id == null) api.crear(oferta, parte, intento) else api.editar(id, oferta, parte, quitarImagen)
    }

    suspend fun formulario(usuario: Long, id: Long?) =
        requireNotNull(catalogo.obtenerCategorias().body()).filterNotNull().map { it.aModelo() } to
            id?.let { buscado ->
                perfil(usuario).publicaciones.first { it.id == buscado }.aModelo()
            }

    suspend fun detalle(id: Long, usuario: Long): DetalleOferta {
        val respuesta = catalogo.obtenerPublicacion(id)
        val ficha =
            if (respuesta.code() == 404)
                perfil(usuario).publicaciones.firstOrNull { it.id == id }?.aModelo()
                    ?: throw HttpException(respuesta)
            else requireNotNull(respuesta.body()).aModelo()
        val autor = perfil(ficha.idUsuario)
        val disponibilidad =
            if (ficha.estado == EstadoPublicacion.ACTIVA)
                catalogo.obtenerDisponibilidad(id).body()?.estado
            else null
        return DetalleOferta(ficha, autor, opcional(api.ultimo(id)), disponibilidad)
    }

    private fun <T> opcional(respuesta: Response<T>): T? {
        if (respuesta.code() == 404) return null
        if (!respuesta.isSuccessful) throw HttpException(respuesta)
        return respuesta.body()
    }
}

internal data class DetalleOferta(
    val ficha: Publicacion,
    val perfil: PerfilDto,
    val acuerdo: Acuerdo?,
    val disponibilidad: EstadoDisponibilidad?,
)
