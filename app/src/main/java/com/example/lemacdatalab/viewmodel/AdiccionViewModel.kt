package com.example.lemacdatalab.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.lemacdatalab.data.AppDatabase
import com.example.lemacdatalab.data.SesionUsuario
import com.example.lemacdatalab.data.repository.RegistroRepository
import com.example.lemacdatalab.data.repository.RoomRegistroRepository
import com.example.lemacdatalab.data.repository.UsuarioRepository
import com.example.lemacdatalab.domain.AccionProtectora
import com.example.lemacdatalab.domain.DatosAdiccion
import com.example.lemacdatalab.domain.DesencadenanteAdiccion
import com.example.lemacdatalab.domain.ESCALA_MAX
import com.example.lemacdatalab.domain.ESCALA_MIN
import com.example.lemacdatalab.domain.EstadoObjetivo
import com.example.lemacdatalab.domain.MAX_OTRO
import com.example.lemacdatalab.domain.esCravingCritico
import com.example.lemacdatalab.domain.esOtroValido
import com.example.lemacdatalab.domain.sonNotasValidas
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AdiccionViewModel(application: Application) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(AdiccionUiState(objetivo = objetivoPerfil()))
    val uiState: StateFlow<AdiccionUiState> = _uiState.asStateFlow()

    private val repository: RegistroRepository = RoomRegistroRepository(
        AppDatabase.getDatabase(application).registroDetalleDao()
    )

    private var guardando = false

    private val idUsuario: Int
        get() = SesionUsuario.idUsuario ?: UsuarioRepository.USUARIO_PRUEBA.idUsuario

    fun cargarParaEditar(idRegistro: Int) {
        if (_uiState.value.idRegistro == idRegistro) return
        viewModelScope.launch {
            val registro = repository.obtenerRegistro(idUsuario, idRegistro) ?: return@launch
            val desencadenante = registro.desencadenante.orEmpty()
            val accion = registro.accionProtectora.orEmpty()
            val desencadenanteCatalogo = DesencadenanteAdiccion.entries.firstOrNull { d ->
                d != DesencadenanteAdiccion.OTRO && d.etiqueta == desencadenante
            }
            val accionCatalogo = AccionProtectora.entries.firstOrNull { a ->
                a != AccionProtectora.OTRO && a.etiqueta == accion
            }
            _uiState.update {
                it.copy(
                    idRegistro = registro.idRegistro,
                    craving = registro.craving ?: it.craving,
                    desencadenante = desencadenanteCatalogo
                        ?: if (desencadenante.isNotBlank()) DesencadenanteAdiccion.OTRO else null,
                    desencadenanteOtro = if (desencadenanteCatalogo == null) desencadenante else "",
                    accion = accionCatalogo ?: if (accion.isNotBlank()) AccionProtectora.OTRO else null,
                    accionOtro = if (accionCatalogo == null) accion else "",
                    estadoObjetivo = EstadoObjetivo.entries.firstOrNull { e -> e.etiqueta == registro.estadoObjetivo },
                    notas = registro.notasOpcionales.orEmpty()
                )
            }
        }
    }

    fun onCravingChange(valor: Int) {
        _uiState.update { it.copy(craving = valor.coerceIn(ESCALA_MIN, ESCALA_MAX)) }
    }

    fun onDesencadenanteChange(desencadenante: DesencadenanteAdiccion) {
        _uiState.update {
            it.copy(desencadenante = desencadenante, desencadenanteError = null, desencadenanteOtroError = null)
        }
    }

    fun onDesencadenanteOtroChange(texto: String) {
        _uiState.update { it.copy(desencadenanteOtro = texto.take(MAX_OTRO), desencadenanteOtroError = null) }
    }

    fun onAccionChange(accion: AccionProtectora) {
        _uiState.update { it.copy(accion = accion, accionError = null, accionOtroError = null) }
    }

    fun onAccionOtroChange(texto: String) {
        _uiState.update { it.copy(accionOtro = texto.take(MAX_OTRO), accionOtroError = null) }
    }

    fun onEstadoObjetivoChange(estado: EstadoObjetivo) {
        _uiState.update { it.copy(estadoObjetivo = estado, estadoObjetivoError = null) }
    }

    fun onNotasChange(texto: String) {
        _uiState.update {
            it.copy(
                notas = texto,
                notasError = if (!sonNotasValidas(texto, MAX_NOTAS)) "Máximo $MAX_NOTAS caracteres" else null
            )
        }
    }

    fun guardar() {
        if (guardando) return
        val s = _uiState.value

        if (!s.esValido) {
            val desencadenanteOtroInvalido =
                !esOtroValido(s.desencadenante == DesencadenanteAdiccion.OTRO, s.desencadenanteOtro)
            val accionOtroInvalida = !esOtroValido(s.accion == AccionProtectora.OTRO, s.accionOtro)
            _uiState.update {
                it.copy(
                    desencadenanteError = if (s.desencadenante == null) "Selecciona un desencadenante" else null,
                    desencadenanteOtroError = if (desencadenanteOtroInvalido) "Escribe qué lo desencadenó" else null,
                    accionError = if (s.accion == null) "Selecciona una acción protectora" else null,
                    accionOtroError = if (accionOtroInvalida) "Escribe qué acción usaste" else null,
                    estadoObjetivoError = if (s.estadoObjetivo == null) "Selecciona cómo vas con tu objetivo" else null,
                    notasError = if (!sonNotasValidas(s.notas, MAX_NOTAS)) "Máximo $MAX_NOTAS caracteres" else null
                )
            }
            return
        }

        val desencadenante = s.desencadenante ?: return
        val accion = s.accion ?: return
        val estado = s.estadoObjetivo ?: return

        val datos = DatosAdiccion(
            craving = s.craving,
            desencadenante = if (desencadenante == DesencadenanteAdiccion.OTRO) s.desencadenanteOtro.trim()
            else desencadenante.etiqueta,
            accionProtectora = if (accion == AccionProtectora.OTRO) s.accionOtro.trim() else accion.etiqueta,
            estadoObjetivo = estado.etiqueta
        )

        guardando = true
        viewModelScope.launch {
            try {
                val idEdicion = s.idRegistro
                if (idEdicion != null) {
                    repository.actualizarAdiccion(idEdicion, datos, s.notas.ifBlank { null })
                } else {
                    repository.guardarAdiccion(idUsuario, datos, s.notas.ifBlank { null })
                }
                _uiState.update {
                    it.copy(guardado = true, alertaCritica = esCravingCritico(s.craving))
                }
            } finally {
                guardando = false
            }
        }
    }

    fun onGuardadoConsumido() {
        _uiState.value = AdiccionUiState(objetivo = objetivoPerfil())
    }

    // objetivo de solo lectura
    private fun objetivoPerfil(): String? =
        SesionUsuario.usuarioActual?.objetivoPrueba?.takeIf { it.isNotBlank() }

    companion object {
        const val MAX_NOTAS = 200
    }
}
