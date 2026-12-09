package com.example.lemacdatalab.domain

// Los 4 ámbitos de «Registro de hoy»
enum class AmbitoRegistro(val etiqueta: String) {
    ANIMO("Estado de Ánimo"),
    DBT("Diario DBT"),
    NEURO("Neurodesarrollo"),
    ADICCION("Adicciones")
}

enum class EstadoAmbito { PENDIENTE, COMPLETADO, OMITIDO }

fun estadoAmbito(omitido: Boolean, formularioValido: Boolean): EstadoAmbito = when {
    omitido -> EstadoAmbito.OMITIDO
    formularioValido -> EstadoAmbito.COMPLETADO
    else -> EstadoAmbito.PENDIENTE
}

fun puedeGuardarRegistroHoy(estados: Collection<EstadoAmbito>): Boolean =
    estados.none { it == EstadoAmbito.PENDIENTE } && estados.any { it == EstadoAmbito.COMPLETADO }

sealed interface EntradaHoy {
    val notas: String?
}

data class EntradaAnimo(val datos: DatosAnimo, override val notas: String?) : EntradaHoy

data class EntradaDbt(
    val habilidad: String,
    val intensidadEmocional: Int,
    override val notas: String?
) : EntradaHoy

data class EntradaNeuro(val datos: DatosNeuro, override val notas: String?) : EntradaHoy

data class EntradaAdiccion(val datos: DatosAdiccion, override val notas: String?) : EntradaHoy