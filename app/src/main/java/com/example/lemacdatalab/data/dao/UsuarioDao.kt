package com.example.lemacdatalab.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Upsert
import com.example.lemacdatalab.model.Usuario

@Dao
interface UsuarioDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertar(usuario: Usuario)

    // cache del perfil remoto
    @Upsert
    suspend fun guardar(usuario: Usuario)

    // completa objetivo en cuentas antiguas
    @Query("UPDATE usuario SET objetivoPrueba = :objetivo WHERE idUsuario = :idUsuario AND objetivoPrueba IS NULL")
    suspend fun completarObjetivo(idUsuario: Int, objetivo: String)

    @Query("SELECT * FROM usuario WHERE identificadorSintetico = :identificador LIMIT 1")
    suspend fun buscarPorIdentificador(identificador: String): Usuario?
}
