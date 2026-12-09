package com.example.lemacdatalab.viewmodel

import com.example.lemacdatalab.domain.AccionProtectora
import com.example.lemacdatalab.domain.DesencadenanteAdiccion
import com.example.lemacdatalab.domain.EstadoObjetivo
import com.example.lemacdatalab.domain.esOtroValido
import com.example.lemacdatalab.domain.sonNotasValidas

data class AdiccionUiState(
    val objetivo: String? = null,
    val craving: Int = 0, // escala 0 a 4
    val desencadenante: DesencadenanteAdiccion? = null,
    val desencadenanteOtro: String = "",
    val accion: AccionProtectora? = null,
    val accionOtro: String = "",
    val estadoObjetivo: EstadoObjetivo? = null,
    val notas: String = "",
    val desencadenanteError: String? = null,
    val desencadenanteOtroError: String? = null,
    val accionError: String? = null,
    val accionOtroError: String? = null,
    val estadoObjetivoError: String? = null,
    val notasError: String? = null,
    val guardado: Boolean = false,
    val alertaCritica: Boolean = false,
    val idRegistro: Int? = null
) {
    val esEdicion: Boolean get() = idRegistro != null

    val esValido: Boolean
        get() = desencadenante != null &&
                accion != null &&
                estadoObjetivo != null &&
                esOtroValido(desencadenante == DesencadenanteAdiccion.OTRO, desencadenanteOtro) &&
                esOtroValido(accion == AccionProtectora.OTRO, accionOtro) &&
                sonNotasValidas(notas, AdiccionViewModel.MAX_NOTAS)
}
