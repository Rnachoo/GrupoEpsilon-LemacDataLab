package com.example.lemacdatalab.viewmodel

import com.example.lemacdatalab.domain.RolUsuario

data class LoginUiState(
    val idSintetico: String = "",
    val deslindeAceptado: Boolean = false,
    val idError: String? = null,
    val cargando: Boolean = false,
    val errorConexion: String? = null,
    val puedeEntrarSinConexion: Boolean = false,
    val ingresado: Boolean = false,
    val rol: RolUsuario = RolUsuario.USUARIO
)