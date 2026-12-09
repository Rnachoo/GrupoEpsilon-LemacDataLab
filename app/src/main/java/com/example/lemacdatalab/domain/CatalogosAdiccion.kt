package com.example.lemacdatalab.domain

enum class DesencadenanteAdiccion(val etiqueta: String) {
    ESTRES("Estrés o sobrecarga"),
    SOCIAL("Contexto social"),
    AISLAMIENTO("Aislamiento"),
    CANSANCIO("Insomnio o cansancio"),
    CONFLICTO("Conflicto interpersonal"),
    NINGUNO("Ninguno"),
    OTRO("Otro (especificar)")
}

enum class AccionProtectora(val etiqueta: String) {
    RED_APOYO("Contactar red de apoyo"),
    CAMINAR("Salir a caminar o ejercicio"),
    RESPIRACION("Técnica de respiración"),
    AMBIENTE("Cambiar de ambiente"),
    POSPONER("Posponer 15 minutos"),
    NINGUNA("Ninguna"),
    OTRO("Otro (especificar)")
}

enum class EstadoObjetivo(val etiqueta: String) {
    CUMPLIDO("Cumplido"),
    PARCIAL("Parcialmente cumplido"),
    NO_CUMPLIDO("No cumplido")
}

data class DatosAdiccion(
    val craving: Int, // escala 0 a 4
    val desencadenante: String,
    val accionProtectora: String,
    val estadoObjetivo: String
)
