package com.example.lemacdatalab.viewmodel

sealed interface EstadoUi<out T> {
    data object Cargando : EstadoUi<Nothing>
    data class Datos<T>(val valor: T) : EstadoUi<T>
    data class Error(val mensaje: String) : EstadoUi<Nothing>
}
