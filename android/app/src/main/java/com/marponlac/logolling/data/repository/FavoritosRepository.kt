package com.marponlac.logolling.data.repository

import com.marponlac.logolling.data.model.Publicacion
import com.marponlac.logolling.data.remote.SesionApiLogolling

class FavoritosRepository(private val sesion: SesionApiLogolling, private val catalogo: CatalogoRepository) {
    suspend fun cargar(): Map<Long, Publicacion> {
        val publicaciones = sesion.cuenta.favoritos(sesion.idUsuario).mapNotNull { favorito ->
            try {
                catalogo.obtenerPublicacion(favorito.idPublicacion)
            } catch (e: ErrorCatalogo.Http) {
                // Una publicación pausada deja de ser visible en el catálogo.
                if (e.codigo == 404) null else throw e
            }
        }
        return publicaciones.associateBy { it.id }
    }

    suspend fun guardar(id: Long, marcado: Boolean) {
        if (marcado) sesion.cuenta.marcar(sesion.idUsuario, id)
        else sesion.cuenta.desmarcar(sesion.idUsuario, id)
    }
}
