package com.example.lemacdatalab.data.repository

import com.example.lemacdatalab.data.SesionUsuario
import com.example.lemacdatalab.data.remote.AceptacionConsentimientoRequestDto
import com.example.lemacdatalab.data.remote.ApiService
import com.example.lemacdatalab.data.remote.ConsentimientoDto

class ConsentimientoRepository(private val api: ApiService) {

    suspend fun obtener(identificador: String): ConsentimientoDto =
        api.obtenerConsentimiento(identificador)

    suspend fun aceptar(
        identificador: String,
        version: String = SesionUsuario.VERSION_DESLINDE,
        fechaUtc: Long = System.currentTimeMillis()
    ): ConsentimientoDto = api.aceptarConsentimiento(
        AceptacionConsentimientoRequestDto(
            identificadorSintetico = identificador,
            version = version,
            fechaAceptacionUtc = fechaUtc
        )
    )
}
