package com.example.lemacdatalab.data.seguridad

import android.content.Context
import net.zetetic.database.sqlcipher.SQLiteDatabase
import java.io.File

object CifradoBaseDatos {

    private var libreriaCargada = false

    private fun cargarLibreria() {
        if (!libreriaCargada) {
            System.loadLibrary("sqlcipher")
            libreriaCargada = true
        }
    }

    // cifra base antigua en claro
    fun prepararArchivo(context: Context, nombre: String, clave: String) {
        cargarLibreria()
        val archivo = context.getDatabasePath(nombre)
        if (!archivo.exists() || !esBaseSinCifrar(archivo)) return

        val temporal = File(archivo.parentFile, "$nombre.cifrada")
        temporal.delete()

        val flags = SQLiteDatabase.OPEN_READWRITE or SQLiteDatabase.CREATE_IF_NECESSARY
        val db = SQLiteDatabase.openDatabase(archivo.path, "", null, flags, null, null)
        db.disableWriteAheadLogging()
        val version = db.version
        val tablas = contarTablas(db)
        db.rawExecSQL("ATTACH DATABASE '${temporal.path}' AS cifrada KEY '$clave'")
        db.rawExecSQL("SELECT sqlcipher_export('cifrada')")
        db.rawExecSQL("DETACH DATABASE cifrada")
        db.close()

        // copia version y verifica
        val exportada = temporal.exists() && try {
            val cifrada = SQLiteDatabase.openDatabase(temporal.path, clave, null, flags, null, null)
            cifrada.version = version
            val ok = contarTablas(cifrada) == tablas
            cifrada.close()
            ok
        } catch (_: Exception) {
            false
        }

        // sin exportar se reinicia
        listOf("", "-wal", "-shm", "-journal").forEach { File(archivo.path + it).delete() }
        if (exportada) temporal.renameTo(archivo) else temporal.delete()
    }

    private fun contarTablas(db: SQLiteDatabase): Int =
        db.rawQuery("SELECT COUNT(*) FROM sqlite_master WHERE type = 'table'", emptyArray()).use {
            if (it.moveToFirst()) it.getInt(0) else 0
        }

    fun esBaseSinCifrar(archivo: File): Boolean {
        val cabecera = ByteArray(CABECERA_SQLITE.size)
        val leidos = archivo.inputStream().use { it.read(cabecera) }
        return leidos == cabecera.size && cabecera.contentEquals(CABECERA_SQLITE)
    }

    private val CABECERA_SQLITE = "SQLite format 3\u0000".toByteArray(Charsets.US_ASCII)
}
