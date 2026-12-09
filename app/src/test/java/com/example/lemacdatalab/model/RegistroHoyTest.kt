package com.example.lemacdatalab.model

import com.example.lemacdatalab.domain.*

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RegistroHoyTest {

    @Test
    fun omitido_tienePrioridadAunqueElFormularioSeaValido() {
        assertEquals(EstadoAmbito.OMITIDO, estadoAmbito(omitido = true, formularioValido = true))
    }

    @Test
    fun formularioValido_sinOmitir_estaCompletado() {
        assertEquals(EstadoAmbito.COMPLETADO, estadoAmbito(omitido = false, formularioValido = true))
    }

    @Test
    fun formularioInvalido_sinOmitir_estaPendiente() {
        assertEquals(EstadoAmbito.PENDIENTE, estadoAmbito(omitido = false, formularioValido = false))
    }

    @Test
    fun puedeGuardar_conUnCompletadoYTresOmitidos() {
        val estados = listOf(
            EstadoAmbito.COMPLETADO, EstadoAmbito.OMITIDO, EstadoAmbito.OMITIDO, EstadoAmbito.OMITIDO
        )
        assertTrue(puedeGuardarRegistroHoy(estados))
    }

    @Test
    fun puedeGuardar_conLosCuatroCompletados() {
        assertTrue(puedeGuardarRegistroHoy(List(4) { EstadoAmbito.COMPLETADO }))
    }

    @Test
    fun noPuedeGuardar_conTodosOmitidos() {
        assertFalse(puedeGuardarRegistroHoy(List(4) { EstadoAmbito.OMITIDO }))
    }

    @Test
    fun noPuedeGuardar_siQuedaUnoPendiente() {
        val estados = listOf(
            EstadoAmbito.COMPLETADO, EstadoAmbito.PENDIENTE, EstadoAmbito.OMITIDO, EstadoAmbito.COMPLETADO
        )
        assertFalse(puedeGuardarRegistroHoy(estados))
    }
}