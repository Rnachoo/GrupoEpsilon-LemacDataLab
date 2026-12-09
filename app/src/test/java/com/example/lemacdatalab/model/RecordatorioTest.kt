package com.example.lemacdatalab.model

import com.example.lemacdatalab.domain.*

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class RecordatorioTest {

    private val zona = TimeZone.getTimeZone("America/Santiago")

    private fun instante(dia: Int, hora: Int, minuto: Int): Long =
        Calendar.getInstance(zona).apply {
            clear()
            set(2026, Calendar.NOVEMBER, dia, hora, minuto, 0)
        }.timeInMillis

    // ---------- proximo disparo ----------

    @Test
    fun antesDeLaHora_disparaHoy() {
        val ahora = instante(28, 18, 30)
        assertEquals(instante(28, 20, 0), proximoRecordatorioMs(ahora, 20, 0, zona))
    }

    @Test
    fun despuesDeLaHora_disparaManana() {
        val ahora = instante(28, 21, 15)
        assertEquals(instante(29, 20, 0), proximoRecordatorioMs(ahora, 20, 0, zona))
    }

    @Test
    fun justoALaHora_pasaAManana() {
        val ahora = instante(28, 20, 0)
        assertEquals(instante(29, 20, 0), proximoRecordatorioMs(ahora, 20, 0, zona))
    }

    @Test
    fun finDeMes_pasaAlDiaSiguiente() {
        val ahora = instante(30, 23, 0)
        val esperado = Calendar.getInstance(zona).apply {
            clear()
            set(2026, Calendar.DECEMBER, 1, 8, 0, 0)
        }.timeInMillis
        assertEquals(esperado, proximoRecordatorioMs(ahora, 8, 0, zona))
    }

    // ---------- hora valida ----------

    @Test
    fun bordesDelDia_sonValidos() {
        assertTrue(esHoraValida(0, 0))
        assertTrue(esHoraValida(23, 59))
    }

    @Test
    fun horaFueraDeRango_esInvalida() {
        assertFalse(esHoraValida(24, 0))
        assertFalse(esHoraValida(-1, 30))
        assertFalse(esHoraValida(10, 60))
    }

    @Test
    fun formatoDeHora_usaDosDigitos() {
        assertEquals("08:05", formatearHora(8, 5))
    }
}
