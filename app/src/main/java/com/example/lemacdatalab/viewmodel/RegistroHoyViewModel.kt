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
import com.example.lemacdatalab.domain.AmbitoRegistro
import com.example.lemacdatalab.domain.ContextoMood
import com.example.lemacdatalab.domain.CriteriosCriticos
import com.example.lemacdatalab.domain.DesencadenanteAdiccion
import com.example.lemacdatalab.domain.ESCALA_MAX
import com.example.lemacdatalab.domain.ESCALA_MIN
import com.example.lemacdatalab.domain.EstadoAmbito
import com.example.lemacdatalab.domain.EstadoObjetivo
import com.example.lemacdatalab.domain.EstrategiaNeuro
import com.example.lemacdatalab.domain.HabilidadDbt
import com.example.lemacdatalab.domain.MAX_OTRO
import com.example.lemacdatalab.domain.ResultadoNeuro
import com.example.lemacdatalab.domain.TipoEntradaNeuro
import com.example.lemacdatalab.domain.aEntrada
import com.example.lemacdatalab.domain.conErrores
import com.example.lemacdatalab.domain.hayValorCritico
import com.example.lemacdatalab.domain.sonNotasValidas
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class RegistroHoyViewModel(application: Application) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(estadoInicial())
    val uiState: StateFlow<RegistroHoyUiState> = _uiState.asStateFlow()

    private val repository: RegistroRepository = RoomRegistroRepository(
        AppDatabase.getDatabase(application).registroDetalleDao()
    )

    // Evita guardar dos veces si el usuario toca el botón repetidamente
    private var guardando = false

    private val idUsuario: Int
        get() = SesionUsuario.idUsuario ?: UsuarioRepository.USUARIO_PRUEBA.idUsuario

    private fun estadoInicial() = RegistroHoyUiState(
        // objetivo de solo lectura, tomado del perfil
        adiccion = AdiccionUiState(
            objetivo = SesionUsuario.usuarioActual?.objetivoPrueba?.takeIf { it.isNotBlank() }
        )
    )

    // Cualquier cambio en un formulario limpia el mensaje general de error
    private fun actualizar(cambio: (RegistroHoyUiState) -> RegistroHoyUiState) {
        _uiState.update { cambio(it).copy(mensajeError = null) }
    }

    // ---------- Omitir / retomar un ámbito ----------

    fun omitir(ambito: AmbitoRegistro) = actualizar { it.copy(omitidos = it.omitidos + ambito) }

    fun retomar(ambito: AmbitoRegistro) = actualizar { it.copy(omitidos = it.omitidos - ambito) }

    // ---------- Ánimo ----------

    fun onDepresionChange(valor: Int) = actualizar {
        it.copy(animo = it.animo.copy(depresion = valor.coerceIn(ESCALA_MIN, ESCALA_MAX)))
    }

    fun onElevacionChange(valor: Int) = actualizar {
        it.copy(animo = it.animo.copy(elevacion = valor.coerceIn(ESCALA_MIN, ESCALA_MAX)))
    }

    fun onHorasSuenoChange(texto: String) = actualizar {
        it.copy(animo = it.animo.copy(horasSueno = texto.filter(Char::isDigit).take(2), horasSuenoError = null))
    }

    fun onAltoRiesgoChange(valor: Boolean) = actualizar {
        it.copy(animo = it.animo.copy(altoRiesgo = valor))
    }

    fun onSintomasPsicoticosChange(valor: Boolean) = actualizar {
        it.copy(animo = it.animo.copy(sintomasPsicoticos = valor))
    }

    fun onContextoChange(contexto: ContextoMood) = actualizar {
        it.copy(animo = it.animo.copy(contexto = contexto, contextoError = null, contextoOtroError = null))
    }

    fun onContextoOtroChange(texto: String) = actualizar {
        it.copy(animo = it.animo.copy(contextoOtro = texto.take(MAX_OTRO), contextoOtroError = null))
    }

    fun onAnimoNotasChange(texto: String) = actualizar {
        it.copy(
            animo = it.animo.copy(
                notas = texto,
                notasError = if (!sonNotasValidas(texto, MoodViewModel.MAX_NOTAS))
                    "Máximo ${MoodViewModel.MAX_NOTAS} caracteres" else null
            )
        )
    }

    // ---------- DBT ----------

    fun onDbtIntensidadChange(valor: Int) = actualizar {
        it.copy(dbt = it.dbt.copy(intensidadEmocional = valor.coerceIn(ESCALA_MIN, ESCALA_MAX)))
    }

    fun onHabilidadChange(habilidad: HabilidadDbt) = actualizar {
        it.copy(dbt = it.dbt.copy(habilidad = habilidad, habilidadError = null, habilidadOtroError = null))
    }

    fun onHabilidadOtroChange(texto: String) = actualizar {
        it.copy(dbt = it.dbt.copy(habilidadOtro = texto.take(MAX_OTRO), habilidadOtroError = null))
    }

    fun onDbtNotasChange(texto: String) = actualizar {
        it.copy(
            dbt = it.dbt.copy(
                notas = texto,
                notasError = if (!sonNotasValidas(texto, DbtViewModel.MAX_NOTAS))
                    "Máximo ${DbtViewModel.MAX_NOTAS} caracteres" else null
            )
        )
    }

    // ---------- Neurodesarrollo ----------

    fun onTipoEntradaChange(tipo: TipoEntradaNeuro) = actualizar {
        it.copy(neuro = it.neuro.copy(tipoEntrada = tipo, tipoEntradaError = null))
    }

    fun onNeuroIntensidadChange(valor: Int) = actualizar {
        it.copy(neuro = it.neuro.copy(intensidad = valor.coerceIn(ESCALA_MIN, ESCALA_MAX)))
    }

    fun onEstrategiaChange(estrategia: EstrategiaNeuro) = actualizar {
        it.copy(neuro = it.neuro.copy(estrategia = estrategia, estrategiaError = null, estrategiaOtroError = null))
    }

    fun onEstrategiaOtroChange(texto: String) = actualizar {
        it.copy(neuro = it.neuro.copy(estrategiaOtro = texto.take(MAX_OTRO), estrategiaOtroError = null))
    }

    fun onResultadoChange(resultado: ResultadoNeuro) = actualizar {
        it.copy(neuro = it.neuro.copy(resultado = resultado, resultadoError = null))
    }

    fun onNeuroNotasChange(texto: String) = actualizar {
        it.copy(
            neuro = it.neuro.copy(
                notas = texto,
                notasError = if (!sonNotasValidas(texto, NeuroViewModel.MAX_NOTAS))
                    "Máximo ${NeuroViewModel.MAX_NOTAS} caracteres" else null
            )
        )
    }

    // ---------- Adicciones ----------

    fun onCravingChange(valor: Int) = actualizar {
        it.copy(adiccion = it.adiccion.copy(craving = valor.coerceIn(ESCALA_MIN, ESCALA_MAX)))
    }

    fun onDesencadenanteChange(desencadenante: DesencadenanteAdiccion) = actualizar {
        it.copy(
            adiccion = it.adiccion.copy(
                desencadenante = desencadenante,
                desencadenanteError = null,
                desencadenanteOtroError = null
            )
        )
    }

    fun onDesencadenanteOtroChange(texto: String) = actualizar {
        it.copy(adiccion = it.adiccion.copy(desencadenanteOtro = texto.take(MAX_OTRO), desencadenanteOtroError = null))
    }

    fun onAccionChange(accion: AccionProtectora) = actualizar {
        it.copy(adiccion = it.adiccion.copy(accion = accion, accionError = null, accionOtroError = null))
    }

    fun onAccionOtroChange(texto: String) = actualizar {
        it.copy(adiccion = it.adiccion.copy(accionOtro = texto.take(MAX_OTRO), accionOtroError = null))
    }

    fun onEstadoObjetivoChange(estado: EstadoObjetivo) = actualizar {
        it.copy(adiccion = it.adiccion.copy(estadoObjetivo = estado, estadoObjetivoError = null))
    }

    fun onAdiccionNotasChange(texto: String) = actualizar {
        it.copy(
            adiccion = it.adiccion.copy(
                notas = texto,
                notasError = if (!sonNotasValidas(texto, AdiccionViewModel.MAX_NOTAS))
                    "Máximo ${AdiccionViewModel.MAX_NOTAS} caracteres" else null
            )
        )
    }

    // ---------- Guardar ----------

    fun guardar() {
        if (guardando) return
        val s = _uiState.value

        if (!s.puedeGuardar) {
            // Marca los errores solo en los ámbitos que quedaron pendientes
            _uiState.update { actual ->
                val estados = actual.estados
                val hayPendientes = estados.values.any { it == EstadoAmbito.PENDIENTE }
                actual.copy(
                    animo = if (estados[AmbitoRegistro.ANIMO] == EstadoAmbito.PENDIENTE) actual.animo.conErrores() else actual.animo,
                    dbt = if (estados[AmbitoRegistro.DBT] == EstadoAmbito.PENDIENTE) actual.dbt.conErrores() else actual.dbt,
                    neuro = if (estados[AmbitoRegistro.NEURO] == EstadoAmbito.PENDIENTE) actual.neuro.conErrores() else actual.neuro,
                    adiccion = if (estados[AmbitoRegistro.ADICCION] == EstadoAmbito.PENDIENTE) actual.adiccion.conErrores() else actual.adiccion,
                    mensajeError = if (hayPendientes) "Completa u omite los ámbitos pendientes"
                    else "Completa al menos un ámbito para guardar"
                )
            }
            return
        }

        val estados = s.estados
        val animoListo = estados[AmbitoRegistro.ANIMO] == EstadoAmbito.COMPLETADO
        val dbtListo = estados[AmbitoRegistro.DBT] == EstadoAmbito.COMPLETADO
        val neuroListo = estados[AmbitoRegistro.NEURO] == EstadoAmbito.COMPLETADO
        val adiccionListo = estados[AmbitoRegistro.ADICCION] == EstadoAmbito.COMPLETADO

        val entradas = listOfNotNull(
            if (animoListo) s.animo.aEntrada() else null,
            if (dbtListo) s.dbt.aEntrada() else null,
            if (neuroListo) s.neuro.aEntrada() else null,
            if (adiccionListo) s.adiccion.aEntrada() else null
        )

        // Los críticos se evalúan una vez, solo con los ámbitos que se guardan
        val esCritico = hayValorCritico(
            CriteriosCriticos(
                craving = if (adiccionListo) s.adiccion.craving else null,
                intensidadEmocional = if (dbtListo) s.dbt.intensidadEmocional else null,
                altoRiesgo = animoListo && s.animo.altoRiesgo,
                sintomasPsicoticos = animoListo && s.animo.sintomasPsicoticos,
                horasSueno = if (animoListo) s.animo.horasSueno.toIntOrNull() else null
            )
        )

        guardando = true
        viewModelScope.launch {
            try {
                repository.guardarRegistroHoy(idUsuario, entradas)
                _uiState.update { it.copy(guardado = true, alertaCritica = esCritico) }
            } finally {
                guardando = false
            }
        }
    }

    fun onGuardadoConsumido() {
        _uiState.value = estadoInicial()
    }
}