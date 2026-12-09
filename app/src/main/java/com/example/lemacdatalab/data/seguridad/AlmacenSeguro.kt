package com.example.lemacdatalab.data.seguridad

import android.content.Context
import android.content.SharedPreferences
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import androidx.core.content.edit
import com.example.lemacdatalab.domain.tokenVigente
import java.security.KeyStore
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

object AlmacenSeguro {

    private var preferencias: SharedPreferences? = null

    fun iniciar(context: Context) {
        if (preferencias == null) {
            preferencias = context.applicationContext.getSharedPreferences(PREFERENCIAS, Context.MODE_PRIVATE)
        }
    }

    // ---------- token ----------

    fun guardarToken(token: String, ahoraUtc: Long = System.currentTimeMillis()) {
        preferencias?.edit {
            putString(TOKEN, cifrar(token.toByteArray(Charsets.UTF_8)))
            putLong(TOKEN_GUARDADO_EN, ahoraUtc)
        }
    }

    // devuelve token vigente o null
    fun obtenerToken(ahoraUtc: Long = System.currentTimeMillis()): String? {
        val prefs = preferencias ?: return null
        val cifrado = prefs.getString(TOKEN, null) ?: return null
        if (!tokenVigente(prefs.getLong(TOKEN_GUARDADO_EN, 0L), ahoraUtc, DURACION_TOKEN_MS)) {
            borrarToken()
            return null
        }
        return try {
            String(descifrar(cifrado), Charsets.UTF_8)
        } catch (_: Exception) {
            borrarToken()
            null
        }
    }

    fun borrarToken() {
        preferencias?.edit {
            remove(TOKEN)
            remove(TOKEN_GUARDADO_EN)
        }
    }

    // ---------- clave de la base ----------

    // clave sqlcipher protegida
    fun claveBaseDatos(context: Context): String {
        iniciar(context)
        val prefs = requireNotNull(preferencias)
        prefs.getString(CLAVE_BD, null)?.let { return String(descifrar(it), Charsets.UTF_8) }

        val bytes = ByteArray(32).also { SecureRandom().nextBytes(it) }
        val clave = bytes.joinToString("") { "%02x".format(it) }
        prefs.edit(commit = true) { putString(CLAVE_BD, cifrar(clave.toByteArray(Charsets.UTF_8))) }
        return clave
    }

    // ---------- keystore ----------

    private fun cifrar(datos: ByteArray): String {
        val cipher = Cipher.getInstance(TRANSFORMACION)
        cipher.init(Cipher.ENCRYPT_MODE, claveMaestra())
        val resultado = cipher.iv + cipher.doFinal(datos)
        return Base64.encodeToString(resultado, Base64.NO_WRAP)
    }

    private fun descifrar(texto: String): ByteArray {
        val bytes = Base64.decode(texto, Base64.NO_WRAP)
        val iv = bytes.copyOfRange(0, LARGO_IV)
        val cipher = Cipher.getInstance(TRANSFORMACION)
        cipher.init(Cipher.DECRYPT_MODE, claveMaestra(), GCMParameterSpec(128, iv))
        return cipher.doFinal(bytes.copyOfRange(LARGO_IV, bytes.size))
    }

    private fun claveMaestra(): SecretKey {
        val keyStore = KeyStore.getInstance(KEYSTORE).apply { load(null) }
        (keyStore.getEntry(ALIAS, null) as? KeyStore.SecretKeyEntry)?.let { return it.secretKey }

        val generador = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE)
        generador.init(
            KeyGenParameterSpec.Builder(ALIAS, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build()
        )
        return generador.generateKey()
    }

    const val DURACION_TOKEN_MS = 8 * 60 * 60 * 1000L

    private const val KEYSTORE = "AndroidKeyStore"
    private const val ALIAS = "lemac_clave_maestra"
    private const val TRANSFORMACION = "AES/GCM/NoPadding"
    private const val LARGO_IV = 12
    private const val PREFERENCIAS = "lemac_seguro"
    private const val TOKEN = "token_cifrado"
    private const val TOKEN_GUARDADO_EN = "token_guardado_en"
    private const val CLAVE_BD = "clave_bd_cifrada"
}
