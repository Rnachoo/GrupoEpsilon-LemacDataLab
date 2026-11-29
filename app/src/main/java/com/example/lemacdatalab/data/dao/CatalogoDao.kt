package com.example.lemacdatalab.data.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.example.lemacdatalab.model.CatalogoCache

@Dao
interface CatalogoDao {

    @Upsert
    suspend fun guardar(cache: CatalogoCache)

    @Query("SELECT * FROM catalogo_cache WHERE clave = :clave LIMIT 1")
    suspend fun obtener(clave: String): CatalogoCache?
}
