package com.example.lemacdatalab.domain

import java.util.Calendar
import java.util.TimeZone

const val HORA_RECORDATORIO_DEFECTO = 20
const val MINUTO_RECORDATORIO_DEFECTO = 0

data class ConfigRecordatorio(
    val activo: Boolean = false,
    val hora: Int = HORA_RECORDATORIO_DEFECTO,
    val minuto: Int = MINUTO_RECORDATORIO_DEFECTO
)

fun esHoraValida(hora: Int, minuto: Int): Boolean = hora in 0..23 && minuto in 0..59

fun formatearHora(hora: Int, minuto: Int): String = "%02d:%02d".format(hora, minuto)

// siguiente disparo, hoy o manana
fun proximoRecordatorioMs(
    ahoraMs: Long,
    hora: Int,
    minuto: Int,
    zona: TimeZone = TimeZone.getDefault()
): Long {
    val calendario = Calendar.getInstance(zona).apply {
        timeInMillis = ahoraMs
        set(Calendar.HOUR_OF_DAY, hora)
        set(Calendar.MINUTE, minuto)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    if (calendario.timeInMillis <= ahoraMs) calendario.add(Calendar.DAY_OF_YEAR, 1)
    return calendario.timeInMillis
}
