package com.marponlac.logolling.data.remote

import android.content.Context
import coil3.ImageLoader
import coil3.network.okhttp.OkHttpNetworkFetcherFactory
import com.marponlac.logolling.BuildConfig
import com.marponlac.logolling.data.remote.api.*
import com.marponlac.logolling.data.remote.dto.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import okhttp3.OkHttpClient
import retrofit2.Retrofit

/** Una sesión comparte el cliente de Retrofit y Coil. Las fotos del chat no se guardan en disco. */
class SesionApiLogolling
internal constructor(
    internal val identidad: com.marponlac.logolling.data.remote.dto.IdentidadDto,
    val idUsuario: Long,
    private val cliente: OkHttpClient,
    retrofit: Retrofit,
) {
    private val fotoActual = MutableStateFlow(identidad.fotoPerfil)
    val fotoPerfil = fotoActual.asStateFlow()

    internal fun actualizarFoto(referencia: String?) {
        fotoActual.value = referencia
    }

    internal val cuenta = retrofit.create(CuentaApi::class.java)
    val catalogo = retrofit.create(CatalogoApi::class.java)
    internal val intercambio =
        com.marponlac.logolling.data.repository.IntercambioRepository(
            retrofit.create(IntercambioApi::class.java),
            catalogo,
        )
    val mensajes = retrofit.create(MensajesApi::class.java)
    val historial = retrofit.create(HistorialApi::class.java)

    fun imagenes(contexto: Context): ImageLoader =
        ImageLoader.Builder(contexto.applicationContext)
            .components { add(OkHttpNetworkFetcherFactory(callFactory = { cliente })) }
            .diskCache(null)
            .build()
}

/** El login del equipo entrega el JWT. Nunca usamos el nombre ni un ID fijo como identidad. */
object SesionLogolling {
    private val actual = MutableStateFlow<SesionApiLogolling?>(null)
    val sesion = actual.asStateFlow()

    suspend fun conectar(token: String) {
        actual.value = verificar(token, BuildConfig.API_URL)
    }

    internal suspend fun verificar(token: String, urlBase: String): SesionApiLogolling {
        require(token.isNotBlank())
        var verificada: SesionApiLogolling? = null
        val cliente =
            RetrofitClient.clienteSesion(urlBase, token) {
                verificada?.let { actual.compareAndSet(it, null) }
            }
        val retrofit = RetrofitClient.crear(urlBase, cliente)
        val identidad = retrofit.create(SesionApi::class.java).identidad()
        val id = requireNotNull(identidad.idUsuario)
        require(id > 0)
        return SesionApiLogolling(
                identidad,
                id,
                cliente,
                retrofit,
            )
            .also { verificada = it }
    }

    fun cerrar() {
        actual.value = null
    }
}
