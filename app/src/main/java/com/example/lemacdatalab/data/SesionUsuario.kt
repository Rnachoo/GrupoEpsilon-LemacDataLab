package com.example.lemacdatalab.data

import android.content.Context
import android.os.SystemClock
import androidx.core.content.edit
import com.example.lemacdatalab.data.seguridad.AlmacenSeguro
import com.example.lemacdatalab.domain.RolUsuario
import com.example.lemacdatalab.model.Usuario
import com.example.lemacdatalab.domain.superaSegundoPlano
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Usuario autenticado durante la ejecución de la app
object SesionUsuario {
    val rol: RolUsuario?
        get() = usuarioActual?.let { RolUsuario.detectarRol(it.identificadorSintetico) }

    var usuarioActual: Usuario? = null
        private set

    val idUsuario: Int?
        get() = usuarioActual?.idUsuario

    // Acceso directo al ID sintético del usuario logueado (ej: "AX-7B99" o "BZ-4M12")
    val identificadorSintetico: String
        get() = usuarioActual?.identificadorSintetico ?: "SIN-ID"

    // token cifrado en keystore
    val token: String?
        get() = if (usuarioActual != null) AlmacenSeguro.obtenerToken() else null

    private var ultimaActividad = 0L
    private var enSegundoPlanDesde = 0L
    private var expiradaEnSegundoPlano = false

    fun iniciar(usuario: Usuario, token: String? = null) {
        usuarioActual = usuario
        if (token != null) AlmacenSeguro.guardarToken(token) else AlmacenSeguro.borrarToken()
        ultimaActividad = SystemClock.elapsedRealtime()
        enSegundoPlanDesde = 0L
        expiradaEnSegundoPlano = false
    }

    fun cerrar() {
        usuarioActual = null
        AlmacenSeguro.borrarToken()
        enSegundoPlanDesde = 0L
        expiradaEnSegundoPlano = false
    }

    fun marcarSegundoPlano(ahora: Long) {
        if (usuarioActual != null) enSegundoPlanDesde = ahora
    }

    // expira tras 5 min fuera
    fun volverPrimerPlano(ahora: Long) {
        if (superaSegundoPlano(enSegundoPlanDesde, ahora)) expiradaEnSegundoPlano = true
        enSegundoPlanDesde = 0L
    }

    // cada toque reinicia el reloj, salvo que la sesión ya haya expirado
    fun registrarActividad() {
        if (!sesionExpirada()) ultimaActividad = SystemClock.elapsedRealtime()
    }

    fun sesionExpirada(): Boolean =
        usuarioActual != null && (expiradaEnSegundoPlano ||
                SystemClock.elapsedRealtime() - ultimaActividad > TIEMPO_INACTIVIDAD_MS)

    // la guía de bienvenida se recuerda en el dispositivo aunque se cierre la app
    fun onboardingVisto(context: Context): Boolean =
        preferencias(context).getBoolean(ONBOARDING_VISTO, false)

    fun marcarOnboardingVisto(context: Context) {
        preferencias(context).edit { putBoolean(ONBOARDING_VISTO, true) }
    }

    // guarda la versión del deslinde aceptada y la fecha, por usuario
    fun registrarConsentimiento(
        context: Context,
        version: String = VERSION_DESLINDE,
        fechaUtc: Long = System.currentTimeMillis()
    ) {
        val id = identificadorSintetico
        preferencias(context).edit {
            putString("consentimiento_version_$id", version)
            putLong("consentimiento_fecha_$id", fechaUtc)
        }
    }

    fun consentimiento(context: Context): String? {
        val id = identificadorSintetico
        val version = preferencias(context).getString("consentimiento_version_$id", null) ?: return null
        val fecha = preferencias(context).getLong("consentimiento_fecha_$id", 0L)
        val formato = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        return "Versión $version, aceptada el ${formato.format(Date(fecha))}"
    }

    fun ultimaSyncUtc(context: Context, idUsuario: Int): Long =
        preferencias(context).getLong("ultima_sync_utc_$idUsuario", 0L)

    fun guardarUltimaSyncUtc(context: Context, idUsuario: Int, marcaUtc: Long) {
        preferencias(context).edit { putLong("ultima_sync_utc_$idUsuario", marcaUtc) }
    }

    private fun preferencias(context: Context) =
        context.getSharedPreferences(PREFERENCIAS, Context.MODE_PRIVATE)

    private const val PREFERENCIAS = "lemac_preferencias"
    private const val ONBOARDING_VISTO = "onboarding_visto"
    private const val TIEMPO_INACTIVIDAD_MS = 5 * 60 * 1000L

    const val VERSION_DESLINDE = "1.0"
}