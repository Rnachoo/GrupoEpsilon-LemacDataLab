package com.example.lemacdatalab.native

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.content.edit
import com.example.lemacdatalab.domain.ConfigRecordatorio
import com.example.lemacdatalab.domain.HORA_RECORDATORIO_DEFECTO
import com.example.lemacdatalab.domain.MINUTO_RECORDATORIO_DEFECTO
import com.example.lemacdatalab.domain.esHoraValida
import com.example.lemacdatalab.domain.proximoRecordatorioMs

object RecordatorioDiario {

    fun leer(context: Context): ConfigRecordatorio {
        val prefs = preferencias(context)
        return ConfigRecordatorio(
            activo = prefs.getBoolean(ACTIVO, false),
            hora = prefs.getInt(HORA, HORA_RECORDATORIO_DEFECTO),
            minuto = prefs.getInt(MINUTO, MINUTO_RECORDATORIO_DEFECTO)
        )
    }

    // guarda y reprograma
    fun guardar(context: Context, config: ConfigRecordatorio) {
        if (!esHoraValida(config.hora, config.minuto)) return
        preferencias(context).edit {
            putBoolean(ACTIVO, config.activo)
            putInt(HORA, config.hora)
            putInt(MINUTO, config.minuto)
        }
        programar(context)
    }

    // alarma inexacta con ventana
    fun programar(context: Context) {
        val config = leer(context)
        val alarmas = context.getSystemService(AlarmManager::class.java) ?: return
        val intent = intentAlarma(context)
        alarmas.cancel(intent)
        if (!config.activo) return
        alarmas.setWindow(
            AlarmManager.RTC_WAKEUP,
            proximoRecordatorioMs(System.currentTimeMillis(), config.hora, config.minuto),
            VENTANA_MS,
            intent
        )
    }

    private fun intentAlarma(context: Context): PendingIntent =
        PendingIntent.getBroadcast(
            context,
            0,
            Intent(context, RecordatorioReceiver::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

    private fun preferencias(context: Context) =
        context.getSharedPreferences(PREFERENCIAS, Context.MODE_PRIVATE)

    private const val VENTANA_MS = 15 * 60 * 1000L
    private const val PREFERENCIAS = "lemac_recordatorio"
    private const val ACTIVO = "activo"
    private const val HORA = "hora"
    private const val MINUTO = "minuto"
}

// muestra y programa manana
class RecordatorioReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (!RecordatorioDiario.leer(context).activo) return
        NotificacionHelper.mostrarRecordatorio(context)
        RecordatorioDiario.programar(context)
    }
}

// reprograma tras reiniciar
class ReinicioReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED || intent.action == Intent.ACTION_MY_PACKAGE_REPLACED) {
            RecordatorioDiario.programar(context)
        }
    }
}
