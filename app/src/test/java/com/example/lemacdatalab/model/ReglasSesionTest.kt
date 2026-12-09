package com.example.lemacdatalab.model

import com.example.lemacdatalab.domain.*

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ReglasSesionTest {

    private val hora = 60 * 60 * 1000L

    // ---------- token ----------

    @Test
    fun tokenRecienGuardado_esVigente() {
        assertTrue(tokenVigente(guardadoEnUtc = 1_000L, ahoraUtc = 2_000L, duracionMs = hora))
    }

    @Test
    fun tokenJustoEnElLimite_esVigente() {
        assertTrue(tokenVigente(guardadoEnUtc = 1_000L, ahoraUtc = 1_000L + hora, duracionMs = hora))
    }

    @Test
    fun tokenUnMilisegundoDespuesDelLimite_expira() {
        assertFalse(tokenVigente(guardadoEnUtc = 1_000L, ahoraUtc = 1_001L + hora, duracionMs = hora))
    }

    @Test
    fun tokenSinFechaDeGuardado_noEsVigente() {
        assertFalse(tokenVigente(guardadoEnUtc = 0L, ahoraUtc = 2_000L, duracionMs = hora))
    }

    @Test
    fun relojAtrasado_invalidaElToken() {
        assertFalse(tokenVigente(guardadoEnUtc = 5_000L, ahoraUtc = 4_000L, duracionMs = hora))
    }

    // ---------- segundo plano ----------

    @Test
    fun cincoMinutosExactosFuera_noCierraSesion() {
        assertFalse(superaSegundoPlano(desdeMs = 10_000L, ahoraMs = 10_000L + LIMITE_SEGUNDO_PLANO_MS))
    }

    @Test
    fun masDeCincoMinutosFuera_cierraSesion() {
        assertTrue(superaSegundoPlano(desdeMs = 10_000L, ahoraMs = 10_001L + LIMITE_SEGUNDO_PLANO_MS))
    }

    @Test
    fun sinPasarASegundoPlano_noCierraSesion() {
        assertFalse(superaSegundoPlano(desdeMs = 0L, ahoraMs = 99_999_999L))
    }
}
