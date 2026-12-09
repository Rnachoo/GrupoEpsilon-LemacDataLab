package com.example.lemacdatalab.data

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.lemacdatalab.data.repository.RoomRegistroRepository
import com.example.lemacdatalab.domain.DatosAdiccion
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class GuardarAdiccionTest {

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

    private fun datos(craving: Int, accion: String) = DatosAdiccion(
        craving = craving,
        desencadenante = "Estrés o sobrecarga",
        accionProtectora = accion,
        estadoObjetivo = "Cumplido"
    )

    @Test
    fun guardarAdiccion_apareceEnElHistorialConSusDatos() = runBlocking {
        repository.guardarAdiccion(1, datos(3, "Contactar red de apoyo"), "nota")

        val historial = repository.observarHistorial(1).first()
        assertEquals(1, historial.size)
        assertEquals("adicciones", historial[0].tipoArea)
        assertEquals(3, historial[0].craving)
        assertEquals("Estrés o sobrecarga", historial[0].desencadenante)
        assertEquals("Contactar red de apoyo", historial[0].accionProtectora)
        assertEquals("Cumplido", historial[0].estadoObjetivo)
    }

    @Test
    fun segundoGuardadoDelMismoDia_actualizaYDejaLaVersionAnterior() = runBlocking {
        repository.guardarAdiccion(1, datos(2, "Contactar red de apoyo"), null)
        repository.guardarAdiccion(1, datos(4, "Posponer 15 minutos"), null)

        val historial = repository.observarHistorial(1).first()
        assertEquals(1, historial.size)
        assertEquals(4, historial[0].craving)
        assertEquals(1, db.registroDetalleDao().contarVersiones(historial[0].idRegistro))
    }

    @Test
    fun actualizarAdiccion_cambiaLosDatosYDejaLaVersionAnterior() = runBlocking {
        repository.guardarAdiccion(1, datos(2, "Contactar red de apoyo"), null)
        val id = repository.observarHistorial(1).first()[0].idRegistro

        repository.actualizarAdiccion(id, datos(1, "Ver una serie"), "ajustado")

        val registro = repository.obtenerRegistro(1, id)
        assertEquals(1, registro?.craving)
        assertEquals("Ver una serie", registro?.accionProtectora)
        assertEquals("editado", registro?.estadoRegistro)
        val versiones = db.registroDetalleDao().obtenerVersiones(id)
        assertEquals(1, versiones.size)
        assertTrue(versiones[0].detalleAnterior.contains("craving=2"))
    }
}
