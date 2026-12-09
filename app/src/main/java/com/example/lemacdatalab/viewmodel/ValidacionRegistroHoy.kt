package com.example.lemacdatalab.viewmodel

import com.example.lemacdatalab.domain.AccionProtectora
import com.example.lemacdatalab.domain.ContextoMood
import com.example.lemacdatalab.domain.DatosAdiccion
import com.example.lemacdatalab.domain.DatosAnimo
import com.example.lemacdatalab.domain.DatosNeuro
import com.example.lemacdatalab.domain.DesencadenanteAdiccion
import com.example.lemacdatalab.domain.EntradaAdiccion
import com.example.lemacdatalab.domain.EntradaAnimo
import com.example.lemacdatalab.domain.EntradaDbt
import com.example.lemacdatalab.domain.EntradaNeuro
import com.example.lemacdatalab.domain.EstrategiaNeuro
import com.example.lemacdatalab.domain.HORAS_SUENO_MAX
import com.example.lemacdatalab.domain.HabilidadDbt
import com.example.lemacdatalab.domain.esOtroValido
import com.example.lemacdatalab.domain.sonNotasValidas

// ---------- Ánimo ----------

fun MoodUiState.formularioValido(): Boolean =
    contexto != null &&
            esOtroValido(contexto == ContextoMood.OTRO, contextoOtro) &&
            sonNotasValidas(notas, MoodViewModel.MAX_NOTAS) &&
            horasSuenoValidas

fun MoodUiState.conErrores(): MoodUiState = copy(
    contextoError = if (contexto == null) "Selecciona un contexto detonante" else null,
    contextoOtroError = if (!esOtroValido(contexto == ContextoMood.OTRO, contextoOtro))
        "Escribe a qué te refieres con «Otro»" else null,
    notasError = if (!sonNotasValidas(notas, MoodViewModel.MAX_NOTAS))
        "Máximo ${MoodViewModel.MAX_NOTAS} caracteres" else null,
    horasSuenoError = if (!horasSuenoValidas) "Ingresa un número entre 0 y $HORAS_SUENO_MAX" else null
)

fun MoodUiState.aEntrada(): EntradaAnimo? {
    val elegido = contexto ?: return null
    return EntradaAnimo(
        datos = DatosAnimo(
            depresion = depresion,
            elevacion = elevacion,
            horasSueno = horasSueno.toIntOrNull(),
            altoRiesgo = altoRiesgo,
            sintomasPsicoticos = sintomasPsicoticos,
            contexto = if (elegido == ContextoMood.OTRO) contextoOtro.trim() else elegido.etiqueta
        ),
        notas = notas.ifBlank { null }
    )
}

// ---------- DBT ----------

fun DbtUiState.formularioValido(): Boolean =
    habilidad != null &&
            esOtroValido(habilidad == HabilidadDbt.OTRO, habilidadOtro) &&
            sonNotasValidas(notas, DbtViewModel.MAX_NOTAS)

fun DbtUiState.conErrores(): DbtUiState = copy(
    habilidadError = if (habilidad == null) "Seleccionar una habilidad es obligatorio" else null,
    habilidadOtroError = if (!esOtroValido(habilidad == HabilidadDbt.OTRO, habilidadOtro))
        "Escribe cuál habilidad pusiste en práctica" else null,
    notasError = if (!sonNotasValidas(notas, DbtViewModel.MAX_NOTAS))
        "Las notas exceden el límite de ${DbtViewModel.MAX_NOTAS}" else null
)

fun DbtUiState.aEntrada(): EntradaDbt? {
    val elegida = habilidad ?: return null
    return EntradaDbt(
        habilidad = if (elegida == HabilidadDbt.OTRO) habilidadOtro.trim() else elegida.etiqueta,
        intensidadEmocional = intensidadEmocional,
        notas = notas.ifBlank { null }
    )
}

// ---------- Neurodesarrollo (usa esValido de NeuroUiState) ----------

fun NeuroUiState.conErrores(): NeuroUiState = copy(
    tipoEntradaError = if (tipoEntrada == null) "Selecciona el tipo de entrada" else null,
    estrategiaError = if (estrategia == null) "Selecciona una estrategia" else null,
    estrategiaOtroError = if (!esOtroValido(estrategia == EstrategiaNeuro.OTRO, estrategiaOtro))
        "Escribe qué estrategia usaste" else null,
    resultadoError = if (resultado == null) "Selecciona cómo te fue" else null,
    notasError = if (!sonNotasValidas(notas, NeuroViewModel.MAX_NOTAS))
        "Máximo ${NeuroViewModel.MAX_NOTAS} caracteres" else null
)

fun NeuroUiState.aEntrada(): EntradaNeuro? {
    val tipo = tipoEntrada ?: return null
    val elegida = estrategia ?: return null
    val resultadoElegido = resultado ?: return null
    return EntradaNeuro(
        datos = DatosNeuro(
            tipoEntrada = tipo.etiqueta,
            intensidad = intensidad,
            estrategia = if (elegida == EstrategiaNeuro.OTRO) estrategiaOtro.trim() else elegida.etiqueta,
            resultadoPercibido = resultadoElegido.etiqueta
        ),
        notas = notas.ifBlank { null }
    )
}

// ---------- Adicciones (usa esValido de AdiccionUiState) ----------

fun AdiccionUiState.conErrores(): AdiccionUiState = copy(
    desencadenanteError = if (desencadenante == null) "Selecciona un desencadenante" else null,
    desencadenanteOtroError = if (!esOtroValido(desencadenante == DesencadenanteAdiccion.OTRO, desencadenanteOtro))
        "Escribe qué lo desencadenó" else null,
    accionError = if (accion == null) "Selecciona una acción protectora" else null,
    accionOtroError = if (!esOtroValido(accion == AccionProtectora.OTRO, accionOtro))
        "Escribe qué acción usaste" else null,
    estadoObjetivoError = if (estadoObjetivo == null) "Selecciona cómo vas con tu objetivo" else null,
    notasError = if (!sonNotasValidas(notas, AdiccionViewModel.MAX_NOTAS))
        "Máximo ${AdiccionViewModel.MAX_NOTAS} caracteres" else null
)

fun AdiccionUiState.aEntrada(): EntradaAdiccion? {
    val elegido = desencadenante ?: return null
    val accionElegida = accion ?: return null
    val estado = estadoObjetivo ?: return null
    return EntradaAdiccion(
        datos = DatosAdiccion(
            craving = craving,
            desencadenante = if (elegido == DesencadenanteAdiccion.OTRO) desencadenanteOtro.trim() else elegido.etiqueta,
            accionProtectora = if (accionElegida == AccionProtectora.OTRO) accionOtro.trim() else accionElegida.etiqueta,
            estadoObjetivo = estado.etiqueta
        ),
        notas = notas.ifBlank { null }
    )
}