package com.example.lemacdatalab.native

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.lemacdatalab.R

object NotificacionHelper {

    private const val CHANNEL_RECORDATORIO = "recordatorio"
    private const val CHANNEL_REGISTROS_ANTIGUO = "registros"
    private const val ID_RECORDATORIO = 1

    // false si el usuario rechazó el permiso o apagó las notificaciones de la app
    fun notificacionesActivas(context: Context): Boolean {
        val permisoConcedido = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
        return permisoConcedido && NotificationManagerCompat.from(context).areNotificationsEnabled()
    }

    // texto generico y privado
    fun mostrarRecordatorio(context: Context) {
        if (!notificacionesActivas(context)) return
        crearCanal(context)

        val abrirApp = context.packageManager.getLaunchIntentForPackage(context.packageName)?.let {
            PendingIntent.getActivity(context, 0, it, PendingIntent.FLAG_IMMUTABLE)
        }

        // version de pantalla bloqueada
        val versionPublica = NotificationCompat.Builder(context, CHANNEL_RECORDATORIO)
            .setSmallIcon(R.drawable.ic_launcher_monochrome)
            .setContentTitle("LemacDataLab")
            .setContentText("Tienes una notificación")
            .build()

        val notificacion = NotificationCompat.Builder(context, CHANNEL_RECORDATORIO)
            .setSmallIcon(R.drawable.ic_launcher_monochrome)
            .setContentTitle("LemacDataLab")
            .setContentText("Es un buen momento para tu registro del día")
            .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
            .setPublicVersion(versionPublica)
            .setContentIntent(abrirApp)
            .setAutoCancel(true)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(ID_RECORDATORIO, notificacion)
        } catch (_: SecurityException) {
            // permiso revocado
        }
    }

    private fun crearCanal(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(NotificationManager::class.java)
        manager.deleteNotificationChannel(CHANNEL_REGISTROS_ANTIGUO)
        val canal = NotificationChannel(
            CHANNEL_RECORDATORIO,
            "Recordatorio diario",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply { description = "Aviso diario para completar tu autorregistro" }
        manager.createNotificationChannel(canal)
    }
}
