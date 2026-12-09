package com.example.lemacdatalab.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.lemacdatalab.data.AppDatabase
import com.example.lemacdatalab.data.SesionUsuario
import com.example.lemacdatalab.data.remote.RetrofitClient
import com.example.lemacdatalab.data.repository.AuthRepository
import com.example.lemacdatalab.data.repository.CatalogosRepository
import com.example.lemacdatalab.data.repository.ConsentimientoRepository
import com.example.lemacdatalab.data.repository.ResultadoLogin
import com.example.lemacdatalab.data.repository.UsuarioRepository
import com.example.lemacdatalab.domain.RolUsuario
import com.example.lemacdatalab.model.Usuario
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

class LoginViewModel(application: Application) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    private val db = AppDatabase.getDatabase(application)
    private val api = RetrofitClient.obtenerApiService(application)

    private val repository = UsuarioRepository(db.usuarioDao())
    private val authRepository = AuthRepository(api, db.usuarioDao())
    private val consentimientoRepository = ConsentimientoRepository(api)
    private val catalogosRepository = CatalogosRepository(api, db.catalogoDao())

    private var usuarioSinConexion: Usuario? = null

    // Asegura que las cuentas sintéticas existan antes de cualquier ingreso
    private val siembra = viewModelScope.launch {
        repository.sembrarUsuarioPrueba()
    }

    fun onIdChange(texto: String) {
        _uiState.update {
            it.copy(idSintetico = texto.uppercase().take(MAX_ID), idError = null)
        }
    }

    fun onDeslindeChange(aceptado: Boolean) {
        _uiState.update { it.copy(deslindeAceptado = aceptado) }
    }

    fun ingresar() {
        val s = _uiState.value
        if (!s.deslindeAceptado || s.cargando) return

        val id = s.idSintetico.trim()
        val error = when {
            id.isBlank() -> "El ID sintético es obligatorio"
            !FORMATO_ID.matches(id) -> "Formato inválido. Ejemplo: AX-7B99"
            else -> null
        }
        if (error != null) {
            _uiState.update { it.copy(idError = error) }
            return
        }

        _uiState.update { it.copy(cargando = true, errorConexion = null, puedeEntrarSinConexion = false) }
        viewModelScope.launch {
            siembra.join()
            when (val resultado = authRepository.login(id)) {
                is ResultadoLogin.Exito -> {
                    SesionUsuario.iniciar(resultado.usuario, resultado.token)
                    aceptarConsentimiento(resultado.usuario.identificadorSintetico)
                    precargarCatalogos()
                    completarIngreso(resultado.usuario)
                }
                is ResultadoLogin.NoRegistrado ->
                    _uiState.update { it.copy(cargando = false, idError = resultado.mensaje) }
                is ResultadoLogin.SinConexion -> {
                    usuarioSinConexion = resultado.usuarioLocal
                    _uiState.update {
                        it.copy(
                            cargando = false,
                            errorConexion = resultado.mensaje,
                            puedeEntrarSinConexion = resultado.usuarioLocal != null
                        )
                    }
                }
            }
        }
    }

    // ingreso con cuenta local
    fun entrarSinConexion() {
        val usuario = usuarioSinConexion ?: return
        SesionUsuario.iniciar(usuario)
        SesionUsuario.registrarConsentimiento(getApplication())
        completarIngreso(usuario)
    }

    // acepta deslinde en la api
    private suspend fun aceptarConsentimiento(identificador: String) {
        try {
            val consentimiento = consentimientoRepository.aceptar(identificador)
            SesionUsuario.registrarConsentimiento(
                getApplication(),
                consentimiento.version,
                consentimiento.fechaAceptacionUtc ?: System.currentTimeMillis()
            )
        } catch (_: IOException) {
            SesionUsuario.registrarConsentimiento(getApplication())
        } catch (_: HttpException) {
            SesionUsuario.registrarConsentimiento(getApplication())
        }
    }

    private suspend fun precargarCatalogos() {
        try {
            catalogosRepository.obtener()
        } catch (_: IOException) {
            // sin catalogos remotos
        } catch (_: HttpException) {
            // sin catalogos remotos
        }
    }

    private fun completarIngreso(usuario: Usuario) {
        val rol = RolUsuario.detectarRol(usuario.identificadorSintetico)
        _uiState.update { it.copy(cargando = false, ingresado = true, rol = rol) }
    }

    fun onIngresoConsumido() {
        _uiState.value = LoginUiState()
    }

    companion object {
        const val MAX_ID = 8 // "ADM-0001" tiene 8 caracteres
        private val FORMATO_ID = Regex("^[A-Z]{2,3}-[A-Z0-9]{4}$")
    }
}