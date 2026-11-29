package com.example.lemacdatalab.data.remote

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MapeoDtoTest {

    // ---------- Login y perfil ----------

    @Test
    fun loginResponse_aUsuario_conservaIdYObjetivo() {
        val dto = LoginResponseDto(
            token = "tok-1",
            idUsuario = 4,
            identificadorSintetico = "BZ-4M12",
            rol = "USUARIO",
            fechaCreacion = "2026-10-12",
            objetivoAdicciones = "Reducir consumo impulsivo"
        )

        val usuario = dto.aUsuario()

        assertEquals(4, usuario.idUsuario)
        assertEquals("BZ-4M12", usuario.identificadorSintetico)
        assertEquals("2026-10-12", usuario.fechaCreacion)
        assertEquals("Reducir consumo impulsivo", usuario.objetivoPrueba)
    }

    @Test
    fun perfilSinObjetivo_aUsuario_quedaNulo() {
        val dto = PerfilDto(
            idUsuario = 2,
            identificadorSintetico = "ADM-0001",
            rol = "ADMIN",
            fechaCreacion = "2026-10-12"
        )

        assertNull(dto.aUsuario().objetivoPrueba)
    }

    // ---------- Catálogos ----------

    @Test
    fun catalogosDto_aCatalogos_noPierdeListas() {
        val dto = CatalogosDto()

        val catalogos = dto.aCatalogos()

        assertEquals(dto.contextosAnimo, catalogos.contextosAnimo)
        assertEquals(dto.habilidadesDbt, catalogos.habilidadesDbt)
        assertEquals(dto.tiposEntradaNeuro, catalogos.tiposEntradaNeuro)
        assertEquals(dto.estrategiasNeuro, catalogos.estrategiasNeuro)
        assertEquals(dto.resultadosNeuro, catalogos.resultadosNeuro)
        assertEquals(dto.desencadenantesAdiccion, catalogos.desencadenantesAdiccion)
        assertEquals(dto.accionesProtectorasAdiccion, catalogos.accionesProtectorasAdiccion)
        assertEquals(dto.estadosObjetivoAdiccion, catalogos.estadosObjetivoAdiccion)
    }

    // ---------- Escala 0 a 4 ----------

    @Test
    fun registroAdiccionEnElBorde_conservaCraving4() {
        val dto = RegistroDto(
            idUsuario = 1,
            tipoArea = "adicciones",
            fechaHoraCreacion = "2026-11-20 10:00:00",
            modificadoEnUtc = 1L,
            craving = 4,
            desencadenante = "Aislamiento",
            accionProtectora = "Posponer 15 minutos",
            estadoObjetivo = "Parcialmente cumplido"
        )

        val detalle = dto.aAdiccionDetalle(idRegistroLocal = 9)

        assertEquals(9, detalle?.idRegistro)
        assertEquals(4, detalle?.craving)
        assertEquals("Parcialmente cumplido", detalle?.estadoObjetivo)
        assertEquals(4, dto.aRegistroHistorial().craving)
    }
}
