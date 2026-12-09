package com.example.lemacdatalab.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "catalogo_cache")
data class CatalogoCache(
    @PrimaryKey
    val clave: String,
    val json: String,
    val actualizadoEnUtc: Long
)