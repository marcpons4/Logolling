package com.marponlac.logolling.ui.components

import com.marponlac.logolling.R
import org.junit.Assert.assertEquals
import org.junit.Test

class IconoCategoriaTest {
    @Test
    fun resuelveLosDiezIdentificadoresDelServidor() {
        val iconos = mapOf(
            "animales" to R.drawable.ic_animales,
            "cocina" to R.drawable.ic_cocina,
            "deporte" to R.drawable.ic_deporte,
            "educacion" to R.drawable.ic_educacion,
            "idiomas" to R.drawable.ic_idiomas,
            "jardineria" to R.drawable.ic_jardineria,
            "manual" to R.drawable.ic_manual,
            "musica" to R.drawable.ic_musica,
            "reparaciones" to R.drawable.ic_reparaciones,
            "tecnologia" to R.drawable.ic_tecno
        )
        iconos.forEach { (clave, esperado) -> assertEquals(clave, esperado, iconoCategoria(clave)) }
    }

    @Test
    fun muestraElGenericoParaUnaClaveNuevaOVacia() {
        assertEquals(R.drawable.ic_categoria, iconoCategoria("otra"))
        assertEquals(R.drawable.ic_categoria, iconoCategoria(""))
    }
}
