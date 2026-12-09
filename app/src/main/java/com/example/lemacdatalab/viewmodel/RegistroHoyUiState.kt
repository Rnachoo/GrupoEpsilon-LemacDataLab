package com.example.lemacdatalab.viewmodel

import com.example.lemacdatalab.domain.AmbitoRegistro
import com.example.lemacdatalab.domain.EstadoAmbito
import com.example.lemacdatalab.domain.estadoAmbito
import com.example.lemacdatalab.domain.formularioValido
import com.example.lemacdatalab.domain.puedeGuardarRegistroHoy

// Estado de «Registro de hoy»: reutiliza el estado de formulario de cada ámbito
data class RegistroHoyUiState(
    val animo: MoodUiState = MoodUiState(),
    val dbt: DbtUiState = DbtUiState(),
    val neuro: NeuroUiState = NeuroUiState(),
    val adiccion: AdiccionUiState = AdiccionUiState(),
    val omitidos: Set<AmbitoRegistro> = emptySet(),
    val mensajeError: String? = null,
    val guardado: Boolean = false,
    val alertaCritica: Boolean = false
) {
    fun estadoDe(ambito: AmbitoRegistro): EstadoAmbito = estadoAmbito(
        omitido = ambito in omitidos,
        formularioValido = when (ambito) {
            AmbitoRegistro.ANIMO -> animo.formularioValido()
            AmbitoRegistro.DBT -> dbt.formularioValido()
            AmbitoRegistro.NEURO -> neuro.esValido
            AmbitoRegistro.ADICCION -> adiccion.esValido
        }
    )

    val estados: Map<AmbitoRegistro, EstadoAmbito>
        get() = AmbitoRegistro.entries.associateWith { estadoDe(it) }

    val puedeGuardar: Boolean
        get() = puedeGuardarRegistroHoy(estados.values)

    val totalCompletados: Int get() = estados.values.count { it == EstadoAmbito.COMPLETADO }
    val totalOmitidos: Int get() = estados.values.count { it == EstadoAmbito.OMITIDO }
    val totalPendientes: Int get() = estados.values.count { it == EstadoAmbito.PENDIENTE }
}