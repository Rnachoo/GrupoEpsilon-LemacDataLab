package com.example.lemacdatalab.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.lemacdatalab.data.dao.AdminDao
import com.example.lemacdatalab.data.dao.CatalogoDao
import com.example.lemacdatalab.data.dao.ContenidoDao
import com.example.lemacdatalab.data.dao.RegistroDetalleDao
import com.example.lemacdatalab.data.dao.RegistroMaestroDao
import com.example.lemacdatalab.data.dao.UsuarioDao
import com.example.lemacdatalab.data.seguridad.AlmacenSeguro
import com.example.lemacdatalab.data.seguridad.CifradoBaseDatos
import com.example.lemacdatalab.model.AdiccionDetalle
import com.example.lemacdatalab.model.CatalogoCache
import com.example.lemacdatalab.model.ContenidoEducativo
import com.example.lemacdatalab.model.DbtDetalle
import com.example.lemacdatalab.model.MoodDetalle
import com.example.lemacdatalab.model.NeuroDetalle
import com.example.lemacdatalab.model.RegistroMaestro
import com.example.lemacdatalab.model.RegistroVersion
import com.example.lemacdatalab.model.Usuario
import net.zetetic.database.sqlcipher.SupportOpenHelperFactory


@Database(
    entities = [
        Usuario::class,
        RegistroMaestro::class,
        MoodDetalle::class,
        DbtDetalle::class,
        NeuroDetalle::class,
        AdiccionDetalle::class,
        RegistroVersion::class,
        ContenidoEducativo::class,
        CatalogoCache::class
    ],
    version = 5,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun usuarioDao(): UsuarioDao
    abstract fun registroMaestroDao(): RegistroMaestroDao
    abstract fun registroDetalleDao(): RegistroDetalleDao
    abstract fun contenidoDao(): ContenidoDao
    abstract fun catalogoDao(): CatalogoDao

    abstract fun adminDao(): AdminDao

    companion object {
        private const val NOMBRE = "lemac_database"

        @Volatile
        private var instancia: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase =
            instancia ?: synchronized(this) {
                val clave = AlmacenSeguro.claveBaseDatos(context)
                CifradoBaseDatos.prepararArchivo(context, NOMBRE, clave)
                instancia ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    NOMBRE
                )
                    .openHelperFactory(SupportOpenHelperFactory(clave.toByteArray(Charsets.UTF_8)))
                    .addMigrations(MIGRATION_3_4, MIGRATION_4_5)
                    .fallbackToDestructiveMigrationFrom(true, 1, 2)
                    .build().also { instancia = it }
            }
    }
}