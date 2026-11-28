package com.example.lemacdatalab.model

import com.example.lemacdatalab.data.remote.CatalogosDto
import org.junit.Assert.assertEquals
import org.junit.Test

class CatalogosAdiccionTest {

    private val catalogosApi = CatalogosDto()

    // ---------- Coinciden con la API ----------

    @Test
    fun desencadenantes_coincidenConLaApi() {
        assertEquals(catalogosApi.desencadenantesAdiccion, DesencadenanteAdiccion.entries.map { it.etiqueta })
    }

    @Test
    fun accionesProtectoras_coincidenConLaApi() {
        assertEquals(catalogosApi.accionesProtectorasAdiccion, AccionProtectora.entries.map { it.etiqueta })
    }

    @Test
    fun estadosObjetivo_coincidenConLaApi() {
        assertEquals(catalogosApi.estadosObjetivoAdiccion, EstadoObjetivo.entries.map { it.etiqueta })
    }

    // ---------- «Otro (especificar)» ----------

    @Test
    fun desencadenanteYAccion_incluyenOtro() {
        assertEquals("Otro (especificar)", DesencadenanteAdiccion.OTRO.etiqueta)
        assertEquals("Otro (especificar)", AccionProtectora.OTRO.etiqueta)
    }
}
