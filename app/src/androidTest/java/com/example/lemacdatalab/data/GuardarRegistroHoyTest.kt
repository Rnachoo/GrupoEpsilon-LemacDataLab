package com.example.lemacdatalab.data

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.lemacdatalab.data.repository.RoomRegistroRepository
import com.example.lemacdatalab.domain.DatosAdiccion
import com.example.lemacdatalab.domain.DatosAnimo
import com.example.lemacdatalab.domain.DatosNeuro
import com.example.lemacdatalab.domain.EntradaAdiccion
import com.example.lemacdatalab.domain.EntradaAnimo
import com.example.lemacdatalab.domain.EntradaDbt
import com.example.lemacdatalab.domain.EntradaNeuro
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class GuardarRegistroHoyTest {

    private lateinit var db: AppDatabase
    private lateinit var repository: RoomRegistroRepository

    @Before
    fun crearDb() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
        repository = RoomRegistroRepository(db.registroDetalleDao())
    }

    @After
    fun cerrarDb() {
        db.close()
    }

    private fun animo(depresion: Int = 2) = EntradaAnimo(
        datos = DatosAnimo(
            depresion = depresion,
            elevacion = 0,
            horasSueno = null,
            altoRiesgo = false,
            sintomasPsicoticos = false,
            contexto = "Ámbito Laboral"
        ),
        notas = null
    )

    private fun dbt(intensidad: Int = 2) = EntradaDbt("Mindfulness", intensidad, null)

    private fun neuro(intensidad: Int = 2) = EntradaNeuro(
        datos = DatosNeuro(
            tipoEntrada = "Rutina",
            intensidad = intensidad,
            estrategia = "Pausa breve",
            resultadoPercibido = "Me ayudó"
        ),
        notas = null
    )

    private fun adiccion(craving: Int = 1) = EntradaAdiccion(
        datos = DatosAdiccion(
            craving = craving,
            desencadenante = "Estrés o sobrecarga",
            accionProtectora = "Técnica de respiración",
            estadoObjetivo = "Cumplido"
        ),
        notas = null
    )

    @Test
    fun guardaLosCuatroAmbitosEnUnSoloRegistroDeHoy() = runBlocking {
        repository.guardarRegistroHoy(1, listOf(animo(), dbt(), neuro(), adiccion()))

        val historial = repository.observarHistorial(1).first()
        assertEquals(4, historial.size)
        assertEquals(
            setOf("animo", "dbt", "neurodesarrollo", "adicciones"),
            historial.map { it.tipoArea }.toSet()
        )
    }

    @Test
    fun omitirUnoATresAmbitos_soloGuardaLosCompletados() = runBlocking {
        repository.guardarRegistroHoy(1, listOf(animo(), dbt(), neuro()))
        assertEquals(3, repository.observarHistorial(1).first().size)

        repository.guardarRegistroHoy(2, listOf(animo(), dbt()))
        assertEquals(2, repository.observarHistorial(2).first().size)

        repository.guardarRegistroHoy(3, listOf(adiccion()))
        val soloUno = repository.observarHistorial(3).first()
        assertEquals(1, soloUno.size)
        assertEquals("adicciones", soloUno[0].tipoArea)
    }

    @Test
    fun repetirElMismoDia_actualizaSinDuplicarYDejaLaVersionAnterior() = runBlocking {
        repository.guardarRegistroHoy(1, listOf(animo(2), dbt(2), neuro(2), adiccion(1)))
        repository.guardarRegistroHoy(1, listOf(animo(4), dbt(3), neuro(3), adiccion(2)))

        val historial = repository.observarHistorial(1).first()
        assertEquals(4, historial.size)
        assertEquals(4, historial.first { it.tipoArea == "animo" }.nivelIntensidad)
        assertEquals(3, historial.first { it.tipoArea == "dbt" }.nivelImpulso)

        historial.forEach { registro ->
            assertEquals(1, db.registroDetalleDao().contarVersiones(registro.idRegistro))
        }
    }
}