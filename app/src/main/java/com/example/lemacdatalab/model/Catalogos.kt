package com.example.lemacdatalab.model

import androidx.room.Entity
import androidx.room.PrimaryKey

data class Catalogos(
    val contextosAnimo: List<String>,
    val habilidadesDbt: List<String>,
    val tiposEntradaNeuro: List<String>,
    val estrategiasNeuro: List<String>,
    val resultadosNeuro: List<String>,
    val desencadenantesAdiccion: List<String>,
    val accionesProtectorasAdiccion: List<String>,
    val estadosObjetivoAdiccion: List<String>
)

@Entity(tableName = "catalogo_cache")
data class CatalogoCache(
    @PrimaryKey
    val clave: String,
    val json: String,
    val actualizadoEnUtc: Long
)
