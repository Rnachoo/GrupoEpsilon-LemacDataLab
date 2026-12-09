package com.example.lemacdatalab.domain

// Separador de columnas: punto y coma, porque Excel en español (Chile) lo usa por defecto
internal const val SEPARADOR_CSV = ";"

internal val ENCABEZADOS_CSV = listOf(
    "Fecha", "Hora", "Ámbito", "Estado del registro", "Nivel (0 a 4)", "Etiqueta de la escala",
    "Depresión (0 a 4)", "Elevación (0 a 4)", "Horas de sueño", "Alto riesgo",
    "Síntomas psicóticos", "Contexto",
    "Habilidad DBT", "Intensidad emocional (0 a 4)",
    "Tipo de entrada", "Intensidad (0 a 4)", "Estrategia", "Resultado percibido",
    "Craving (0 a 4)", "Desencadenante", "Acción protectora", "Estado del objetivo",
    "Notas"
)

fun registrosACsv(registros: List<RegistroHistorial>): String = buildString {
    appendLine(ENCABEZADOS_CSV.joinToString(SEPARADOR_CSV) { escaparCampoCsv(it) })
    registros.forEach { r ->
        val nivelEscala = valorEscalaRegistro(r)
        val etiqueta = nivelEscala?.let { etiquetaEscala(it) }.orEmpty()
        appendLine(
            listOf(
                r.fechaHoraCreacion.substringBefore(' '),
                r.fechaHoraCreacion.substringAfter(' ', ""),
                nombreAmbito(r.tipoArea),
                capitalizarPrimera(r.estadoRegistro),
                nivelEscala?.toString().orEmpty(),
                etiqueta,
                r.depresion?.toString().orEmpty(),
                r.elevacion?.toString().orEmpty(),
                r.horasSueno?.toString().orEmpty(),
                siNo(r.altoRiesgo),
                siNo(r.sintomasPsicoticos),
                r.contexto.orEmpty(),
                r.habilidad.orEmpty(),
                r.nivelImpulso?.toString().orEmpty(),
                r.tipoEntrada.orEmpty(),
                r.intensidadNeuro?.toString().orEmpty(),
                r.estrategia.orEmpty(),
                r.resultadoPercibido.orEmpty(),
                r.craving?.toString().orEmpty(),
                r.desencadenante.orEmpty(),
                r.accionProtectora.orEmpty(),
                r.estadoObjetivo.orEmpty(),
                r.notasOpcionales.orEmpty()
            ).joinToString(SEPARADOR_CSV) { escaparCampoCsv(it) }
        )
    }
}

internal fun valorEscalaRegistro(r: RegistroHistorial): Int? = when (r.tipoArea) {
    "animo" -> r.nivelIntensidad
        ?: if (r.depresion != null || r.elevacion != null) {
            nivelResumenAnimo(r.depresion ?: 0, r.elevacion ?: 0)
        } else {
            null
        }
    "dbt" -> r.nivelImpulso
    "neurodesarrollo" -> r.intensidadNeuro
    "adicciones" -> r.craving
    else -> r.nivelIntensidad
}

internal fun nombreAmbito(tipoArea: String): String = when (tipoArea) {
    "animo" -> "Ánimo"
    "dbt" -> "DBT"
    "neurodesarrollo" -> "Neurodesarrollo"
    "adicciones" -> "Adicciones"
    else -> tipoArea
}

internal fun capitalizarPrimera(texto: String): String =
    texto.replaceFirstChar { it.uppercase() }

private fun siNo(valor: Boolean?): String = when (valor) {
    true -> "Sí"
    false -> "No"
    null -> ""
}

// Solo lleva comillas si el campo contiene el separador, una coma, comillas o un salto de línea
internal fun escaparCampoCsv(valor: String): String {
    val necesitaComillas = valor.any { it == ';' || it == ',' || it == '"' || it == '\n' || it == '\r' }
    return if (necesitaComillas) "\"${valor.replace("\"", "\"\"")}\"" else valor
}