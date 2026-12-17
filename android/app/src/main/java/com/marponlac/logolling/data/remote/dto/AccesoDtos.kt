package com.marponlac.logolling.data.remote.dto

internal class LoginDto(val email: String, val contrasena: String)
internal class RegistroDto(val nombre: String, val apellidos: String, val email: String, val contrasena: String)
internal class TokenDto(val token: String)
internal class FavoritoDto(val idPublicacion: Long)
