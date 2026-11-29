package com.example.lemacdatalab.data.repository

import com.example.lemacdatalab.data.dao.CatalogoDao
import com.example.lemacdatalab.data.dao.UsuarioDao
import com.example.lemacdatalab.data.remote.ApiService
import com.example.lemacdatalab.data.remote.CatalogosDto
import com.example.lemacdatalab.data.remote.LoginResponseDto
import com.example.lemacdatalab.model.CatalogoCache
import com.example.lemacdatalab.model.Usuario
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.mockito.kotlin.times
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

class ClienteApiRepositoryTest {

    private val usuarioLocal = Usuario(1, "AX-7B99", "2026-10-12")

    // ---------- Login ----------

    @Test
    fun loginExitoso_guardaUsuarioEnCacheYDevuelveToken() = runTest {
        val api: ApiService = mock()
        val dao = FakeUsuarioDao()
        whenever(api.login(any())).thenReturn(
            LoginResponseDto("tok-1", 1, "AX-7B99", "USUARIO", "2026-10-12", "Mantener abstinencia")
        )

        val resultado = AuthRepository(api, dao).login("AX-7B99")

        assertTrue(resultado is ResultadoLogin.Exito)
        assertEquals("tok-1", (resultado as ResultadoLogin.Exito).token)
        assertEquals("Mantener abstinencia", dao.buscarPorIdentificador("AX-7B99")?.objetivoPrueba)
        verify(api, times(1)).login(any())
    }

    @Test
    fun loginConIdDesconocido_devuelveNoRegistrado() = runTest {
        val api: ApiService = mock()
        whenever(api.login(any())).thenAnswer { throw httpError(401) }

        val resultado = AuthRepository(api, FakeUsuarioDao()).login("ZZ-0000")

        assertTrue(resultado is ResultadoLogin.NoRegistrado)
    }

    @Test
    fun loginSinRed_devuelveSinConexionConUsuarioLocal() = runTest {
        val api: ApiService = mock()
        val dao = FakeUsuarioDao().apply { insertar(usuarioLocal) }
        whenever(api.login(any())).thenAnswer { throw IOException("sin red") }

        val resultado = AuthRepository(api, dao).login("AX-7B99")

        assertTrue(resultado is ResultadoLogin.SinConexion)
        assertEquals(usuarioLocal, (resultado as ResultadoLogin.SinConexion).usuarioLocal)
    }

    // ---------- Catálogos ----------

    @Test
    fun catalogosConRed_seGuardanEnCache() = runTest {
        val api: ApiService = mock()
        val dao = FakeCatalogoDao()
        whenever(api.obtenerCatalogos()).thenReturn(CatalogosDto())

        CatalogosRepository(api, dao).obtener()

        assertNotNull(dao.obtener(CatalogosRepository.CLAVE))
    }

    @Test
    fun catalogosSinRed_usanLaCache() = runTest {
        val api: ApiService = mock()
        val dao = FakeCatalogoDao()
        val repository = CatalogosRepository(api, dao)
        whenever(api.obtenerCatalogos()).thenReturn(CatalogosDto())
        repository.obtener()
        whenever(api.obtenerCatalogos()).thenAnswer { throw IOException("sin red") }

        val catalogos = repository.obtener()

        assertEquals(CatalogosDto().desencadenantesAdiccion, catalogos.desencadenantesAdiccion)
    }

    @Test(expected = IOException::class)
    fun catalogosSinRedNiCache_propaganElError() = runTest {
        val api: ApiService = mock()
        whenever(api.obtenerCatalogos()).thenAnswer { throw IOException("sin red") }

        CatalogosRepository(api, FakeCatalogoDao()).obtener()
    }

    private fun httpError(codigo: Int) =
        HttpException(Response.error<Any>(codigo, "{}".toResponseBody()))
}

private class FakeUsuarioDao : UsuarioDao {
    private val usuarios = mutableMapOf<Int, Usuario>()

    override suspend fun insertar(usuario: Usuario) {
        usuarios.putIfAbsent(usuario.idUsuario, usuario)
    }

    override suspend fun guardar(usuario: Usuario) {
        usuarios[usuario.idUsuario] = usuario
    }

    override suspend fun completarObjetivo(idUsuario: Int, objetivo: String) {
        usuarios[idUsuario]?.takeIf { it.objetivoPrueba == null }?.let {
            usuarios[idUsuario] = it.copy(objetivoPrueba = objetivo)
        }
    }

    override suspend fun buscarPorIdentificador(identificador: String): Usuario? =
        usuarios.values.firstOrNull { it.identificadorSintetico == identificador }
}

private class FakeCatalogoDao : CatalogoDao {
    private val filas = mutableMapOf<String, CatalogoCache>()

    override suspend fun guardar(cache: CatalogoCache) {
        filas[cache.clave] = cache
    }

    override suspend fun obtener(clave: String): CatalogoCache? = filas[clave]
}
