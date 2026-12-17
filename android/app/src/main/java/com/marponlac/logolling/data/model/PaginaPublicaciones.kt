package com.marponlac.logolling.data.model

data class PaginaPublicaciones(
    val elementos: List<Publicacion>,
    val pagina: Int,
    val haySiguiente: Boolean
)
