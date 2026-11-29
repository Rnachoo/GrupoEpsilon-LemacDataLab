package com.example.lemacdatalab.data

import android.content.Context
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.lemacdatalab.data.seguridad.AlmacenSeguro
import com.example.lemacdatalab.data.seguridad.CifradoBaseDatos
import net.zetetic.database.sqlcipher.SQLiteDatabase
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import android.database.sqlite.SQLiteDatabase as SQLiteEnClaro

@RunWith(AndroidJUnit4::class)
class SeguridadTest {

    private lateinit var context: Context
    private val nombreBase = "seguridad_test.db"

    @Before
    fun preparar() {
        context = InstrumentationRegistry.getInstrumentation().targetContext
        AlmacenSeguro.iniciar(context)
        context.deleteDatabase(nombreBase)
    }

    @After
    fun limpiar() {
        AlmacenSeguro.borrarToken()
        context.deleteDatabase(nombreBase)
    }

    // ---------- token ----------

    @Test
    fun token_seGuardaCifradoYSeRecupera() {
        AlmacenSeguro.guardarToken("tok-lemac-prueba")

        val guardado = context.getSharedPreferences("lemac_seguro", Context.MODE_PRIVATE)
            .getString("token_cifrado", null)

        assertFalse(guardado.isNullOrBlank())
        assertFalse(guardado!!.contains("tok-lemac"))
        assertEquals("tok-lemac-prueba", AlmacenSeguro.obtenerToken())
    }

    @Test
    fun tokenBorrado_yaNoSeRecupera() {
        AlmacenSeguro.guardarToken("tok-lemac-prueba")
        AlmacenSeguro.borrarToken()

        assertNull(AlmacenSeguro.obtenerToken())
    }

    @Test
    fun tokenExpirado_seBorra() {
        AlmacenSeguro.guardarToken("tok-lemac-prueba", ahoraUtc = 1_000L)

        assertNull(AlmacenSeguro.obtenerToken(ahoraUtc = 1_001L + AlmacenSeguro.DURACION_TOKEN_MS))
    }

    @Test
    fun cerrarSesion_borraElToken() {
        SesionUsuario.iniciar(com.example.lemacdatalab.model.Usuario(1, "AX-7B99", "2026-10-12"), "tok-1")
        SesionUsuario.cerrar()

        assertNull(AlmacenSeguro.obtenerToken())
    }

    // ---------- base de datos ----------

    @Test
    fun claveDeLaBase_esEstable() {
        assertEquals(AlmacenSeguro.claveBaseDatos(context), AlmacenSeguro.claveBaseDatos(context))
    }

    @Test
    fun baseEnClaro_quedaCifradaYConservaSusDatos() {
        val archivo = context.getDatabasePath(nombreBase)
        archivo.parentFile?.mkdirs()
        SQLiteEnClaro.openOrCreateDatabase(archivo, null).use { db ->
            db.execSQL("CREATE TABLE nota (texto TEXT)")
            db.execSQL("INSERT INTO nota VALUES ('dato sintetico')")
            db.version = 5
        }
        assertTrue(CifradoBaseDatos.esBaseSinCifrar(archivo))

        val clave = "clave-de-prueba"
        CifradoBaseDatos.prepararArchivo(context, nombreBase, clave)

        assertFalse(CifradoBaseDatos.esBaseSinCifrar(archivo))
        val cifrada = SQLiteDatabase.openDatabase(archivo.path, clave, null, SQLiteDatabase.OPEN_READWRITE, null, null)
        cifrada.rawQuery("SELECT texto FROM nota", emptyArray()).use { cursor ->
            assertTrue(cursor.moveToFirst())
            assertEquals("dato sintetico", cursor.getString(0))
        }
        assertEquals(5, cifrada.version)
        cifrada.close()
    }
}
