package com.example.lemacdatalab.viewmodel

import com.example.lemacdatalab.domain.AccionProtectora
import com.example.lemacdatalab.domain.DesencadenanteAdiccion
import com.example.lemacdatalab.domain.EstadoObjetivo
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AdiccionUiStateTest {

    private val completo = AdiccionUiState(
        craving = 2,
        desencadenante = DesencadenanteAdiccion.ESTRES,
        accion = AccionProtectora.CAMINAR,
        estadoObjetivo = EstadoObjetivo.CUMPLIDO
    )

    // ---------- valido ----------

    @Test
    fun formularioCompleto_esValido() {
        assertTrue(completo.esValido)
    }

    @Test
    fun otroConTexto_esValido() {
        val state = completo.copy(
            desencadenante = DesencadenanteAdiccion.OTRO,
            desencadenanteOtro = "Ver publicidad"
        )
        assertTrue(state.esValido)
    }

    // ---------- invalido ----------

    @Test
    fun sinEstadoDelObjetivo_esInvalido() {
        assertFalse(completo.copy(estadoObjetivo = null).esValido)
    }

    @Test
    fun desencadenanteOtroVacio_esInvalido() {
        assertFalse(completo.copy(desencadenante = DesencadenanteAdiccion.OTRO).esValido)
    }

    @Test
    fun accionOtroSoloEspacios_esInvalido() {
        assertFalse(completo.copy(accion = AccionProtectora.OTRO, accionOtro = "   ").esValido)
    }

    // ---------- borde ----------

    @Test
    fun notasJustoEnElLimite_esValido() {
        assertTrue(completo.copy(notas = "a".repeat(AdiccionViewModel.MAX_NOTAS)).esValido)
    }

    @Test
    fun notasUnCaracterSobreElLimite_esInvalido() {
        assertFalse(completo.copy(notas = "a".repeat(AdiccionViewModel.MAX_NOTAS + 1)).esValido)
    }
}
