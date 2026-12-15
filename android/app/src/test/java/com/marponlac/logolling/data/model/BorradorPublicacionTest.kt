package com.marponlac.logolling.data.model

import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class BorradorPublicacionTest {
    private val borrador = BorradorPublicacion(
        "Clases", "Clases de Java", 3, Modalidad.ONLINE,
        ubicacion = null, imagenLocal = null, disponibilidad = emptyList()
    )

    @Test
    fun admiteLosCamposOpcionalesVaciosYLasLongitudesMaximas() {
        assertNull(borrador.validar())
        assertNull(borrador.copy(titulo = "x".repeat(100), ubicacion = "x".repeat(150)).validar())
    }

    @Test
    fun rechazaCamposObligatoriosVaciosYLongitudesSuperioresAlContrato() {
        assertNotNull(borrador.copy(titulo = " ").validar())
        assertNotNull(borrador.copy(titulo = "x".repeat(101)).validar())
        assertNotNull(borrador.copy(descripcion = " ").validar())
        assertNotNull(borrador.copy(idTipoServicio = null).validar())
        assertNotNull(borrador.copy(idTipoServicio = 0).validar())
        assertNotNull(borrador.copy(modalidad = null).validar())
        assertNotNull(borrador.copy(ubicacion = "x".repeat(151)).validar())
    }
}
