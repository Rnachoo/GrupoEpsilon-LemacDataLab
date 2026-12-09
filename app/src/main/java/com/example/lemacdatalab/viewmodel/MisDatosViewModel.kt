package com.example.lemacdatalab.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.lemacdatalab.data.AppDatabase
import com.example.lemacdatalab.data.SesionUsuario
import com.example.lemacdatalab.data.remote.RetrofitClient
import com.example.lemacdatalab.data.repository.AuthRepository
import com.example.lemacdatalab.data.repository.ConsentimientoRepository
import com.example.lemacdatalab.data.repository.RegistroRepository
import com.example.lemacdatalab.data.repository.RoomRegistroRepository
import com.example.lemacdatalab.data.repository.UsuarioRepository
import com.example.lemacdatalab.domain.ConfigRecordatorio
import com.example.lemacdatalab.domain.registrosACsv
import com.example.lemacdatalab.native.RecordatorioDiario
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

data class PerfilUi(
    val identificador: String,
    val objetivo: String?,
    val consentimiento: String?
)

class MisDatosViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val api = RetrofitClient.obtenerApiService(application)

    private val repository: RegistroRepository = RoomRegistroRepository(db.registroDetalleDao())
    private val authRepository = AuthRepository(api, db.usuarioDao())
    private val consentimientoRepository = ConsentimientoRepository(api)

    private val idUsuario: Int
        get() = SesionUsuario.idUsuario ?: UsuarioRepository.USUARIO_PRUEBA.idUsuario

    val totalRegistros: StateFlow<Int> = repository.observarHistorial(idUsuario)
        .map { it.size }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    val consentimientoLocal: String? = SesionUsuario.consentimiento(application)

    private val _perfil = MutableStateFlow<EstadoUi<PerfilUi>>(EstadoUi.Cargando)
    val perfil: StateFlow<EstadoUi<PerfilUi>> = _perfil.asStateFlow()

    private val _recordatorio = MutableStateFlow(RecordatorioDiario.leer(application))
    val recordatorio: StateFlow<ConfigRecordatorio> = _recordatorio.asStateFlow()

    init {
        cargarPerfil()
    }

    fun cambiarRecordatorio(config: ConfigRecordatorio) {
        RecordatorioDiario.guardar(getApplication(), config)
        _recordatorio.value = RecordatorioDiario.leer(getApplication())
    }

    // perfil y consentimiento remotos
    fun cargarPerfil() {
        _perfil.value = EstadoUi.Cargando
        viewModelScope.launch {
            _perfil.value = try {
                val usuario = authRepository.obtenerPerfil(idUsuario)
                val consentimiento = consentimientoRepository.obtener(usuario.identificadorSintetico)
                val fecha = consentimiento.fechaAceptacionUtc
                if (consentimiento.aceptado && fecha != null) {
                    SesionUsuario.registrarConsentimiento(getApplication(), consentimiento.version, fecha)
                }
                EstadoUi.Datos(
                    PerfilUi(
                        identificador = usuario.identificadorSintetico,
                        objetivo = usuario.objetivoPrueba,
                        consentimiento = SesionUsuario.consentimiento(getApplication())
                    )
                )
            } catch (_: IOException) {
                EstadoUi.Error("Sin conexión con el servidor")
            } catch (e: HttpException) {
                EstadoUi.Error("El servidor no respondió (error ${e.code()})")
            }
        }
    }


    fun exportar(alListo: (String) -> Unit) {
        viewModelScope.launch {
            alListo(registrosACsv(repository.observarHistorial(idUsuario).first()))
        }
    }

    fun eliminarTodo() {
        viewModelScope.launch {
            repository.eliminarTodos(idUsuario)
        }
    }
}