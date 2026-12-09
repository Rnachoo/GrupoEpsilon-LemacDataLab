package com.example.lemacdatalab.domain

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