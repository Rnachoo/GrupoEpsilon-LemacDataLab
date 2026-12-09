package com.example.lemacdatalab.domain

const val LIMITE_SEGUNDO_PLANO_MS = 5 * 60 * 1000L

fun tokenVigente(guardadoEnUtc: Long, ahoraUtc: Long, duracionMs: Long): Boolean =
    guardadoEnUtc > 0 && ahoraUtc >= guardadoEnUtc && ahoraUtc - guardadoEnUtc <= duracionMs

fun superaSegundoPlano(desdeMs: Long, ahoraMs: Long, limiteMs: Long = LIMITE_SEGUNDO_PLANO_MS): Boolean =
    desdeMs > 0 && ahoraMs - desdeMs > limiteMs
