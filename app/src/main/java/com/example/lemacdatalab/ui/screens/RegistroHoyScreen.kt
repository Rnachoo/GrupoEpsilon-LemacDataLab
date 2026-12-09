package com.example.lemacdatalab.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CloudQueue
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.lemacdatalab.ui.components.AdiccionSeccion
import com.example.lemacdatalab.ui.components.AlertaValorCriticoDialog
import com.example.lemacdatalab.ui.components.AnimoSeccion
import com.example.lemacdatalab.ui.components.DbtSeccion
import com.example.lemacdatalab.ui.components.NeuroSeccion
import com.example.lemacdatalab.domain.AmbitoRegistro
import com.example.lemacdatalab.domain.EstadoAmbito
import com.example.lemacdatalab.native.vibrarAlGuardar
import com.example.lemacdatalab.ui.theme.LemacBorderSoft
import com.example.lemacdatalab.ui.theme.LemacGreenDark
import com.example.lemacdatalab.ui.theme.LemacSurfaceWarm
import com.example.lemacdatalab.viewmodel.RegistroHoyViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegistroHoyScreen(
    onBack: () -> Unit,
    viewModel: RegistroHoyViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    // Ámbito desplegado (solo uno a la vez); null = todos cerrados
    var abierto by rememberSaveable { mutableStateOf<String?>(AmbitoRegistro.ANIMO.name) }

    // Al guardar: vibra y, si no hubo valor crítico, vuelve atrás
    LaunchedEffect(state.guardado) {
        if (state.guardado) {
            vibrarAlGuardar(context, esError = false)
            if (!state.alertaCritica) {
                viewModel.onGuardadoConsumido()
                onBack()
            }
        }
    }

    // Un único diálogo para todos los ámbitos guardados
    if (state.guardado && state.alertaCritica) {
        AlertaValorCriticoDialog(
            onCerrar = {
                viewModel.onGuardadoConsumido()
                onBack()
            }
        )
    }

    Scaffold(
        containerColor = LemacSurfaceWarm,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Registro de hoy",
                        fontWeight = FontWeight.Bold,
                        color = LemacGreenDark
                    )
                },
                navigationIcon = {
                    Surface(
                        modifier = Modifier
                            .padding(start = 12.dp)
                            .size(40.dp),
                        shape = CircleShape,
                        color = Color(0xFFE4EAE6)
                    ) {
                        IconButton(onClick = onBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Volver",
                                tint = LemacGreenDark
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = LemacSurfaceWarm
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .imePadding() // sube el contenido junto con el teclado
                .background(LemacSurfaceWarm)
                // Tocar fuera del campo cierra el teclado
                .pointerInput(Unit) {
                    detectTapGestures(onTap = {
                        focusManager.clearFocus()
                        keyboardController?.hide()
                    })
                }
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Tu día en un solo flujo",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = LemacGreenDark
            )

            Text(
                text = "Completa los ámbitos que quieras y omite el resto. " +
                        "Cada ámbito se guarda una sola vez al día: si repites, se actualiza.",
                style = MaterialTheme.typography.bodyMedium,
                color = LemacGreenDark.copy(alpha = 0.78f)
            )

            Text(
                text = "${state.totalCompletados} listos · ${state.totalOmitidos} omitidos · " +
                        "${state.totalPendientes} pendientes",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = LemacGreenDark
            )

            AmbitoRegistro.entries.forEach { ambito ->
                TarjetaAmbito(
                    ambito = ambito,
                    estado = state.estadoDe(ambito),
                    abierto = abierto == ambito.name,
                    onAlternar = { abierto = if (abierto == ambito.name) null else ambito.name },
                    onOmitir = {
                        viewModel.omitir(ambito)
                        abierto = null
                    },
                    onRetomar = {
                        viewModel.retomar(ambito)
                        abierto = ambito.name
                    }
                ) {
                    when (ambito) {
                        AmbitoRegistro.ANIMO -> AnimoSeccion(
                            state = state.animo,
                            onDepresionChange = viewModel::onDepresionChange,
                            onElevacionChange = viewModel::onElevacionChange,
                            onHorasSuenoChange = viewModel::onHorasSuenoChange,
                            onAltoRiesgoChange = viewModel::onAltoRiesgoChange,
                            onSintomasPsicoticosChange = viewModel::onSintomasPsicoticosChange,
                            onContextoChange = viewModel::onContextoChange,
                            onContextoOtroChange = viewModel::onContextoOtroChange,
                            onNotasChange = viewModel::onAnimoNotasChange
                        )

                        AmbitoRegistro.DBT -> DbtSeccion(
                            state = state.dbt,
                            onIntensidadChange = viewModel::onDbtIntensidadChange,
                            onHabilidadChange = viewModel::onHabilidadChange,
                            onHabilidadOtroChange = viewModel::onHabilidadOtroChange,
                            onNotasChange = viewModel::onDbtNotasChange
                        )

                        AmbitoRegistro.NEURO -> NeuroSeccion(
                            state = state.neuro,
                            onTipoEntradaChange = viewModel::onTipoEntradaChange,
                            onIntensidadChange = viewModel::onNeuroIntensidadChange,
                            onEstrategiaChange = viewModel::onEstrategiaChange,
                            onEstrategiaOtroChange = viewModel::onEstrategiaOtroChange,
                            onResultadoChange = viewModel::onResultadoChange,
                            onNotasChange = viewModel::onNeuroNotasChange
                        )

                        AmbitoRegistro.ADICCION -> AdiccionSeccion(
                            state = state.adiccion,
                            onCravingChange = viewModel::onCravingChange,
                            onDesencadenanteChange = viewModel::onDesencadenanteChange,
                            onDesencadenanteOtroChange = viewModel::onDesencadenanteOtroChange,
                            onAccionChange = viewModel::onAccionChange,
                            onAccionOtroChange = viewModel::onAccionOtroChange,
                            onEstadoObjetivoChange = viewModel::onEstadoObjetivoChange,
                            onNotasChange = viewModel::onAdiccionNotasChange
                        )
                    }
                }
            }

            state.mensajeError?.let { mensaje ->
                Text(
                    text = mensaje,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }

            // Siempre habilitado: guardar() valida y marca lo que falta
            Button(
                onClick = {
                    // Abre el primer ámbito pendiente para que se vean sus errores
                    val primerPendiente = AmbitoRegistro.entries
                        .firstOrNull { state.estadoDe(it) == EstadoAmbito.PENDIENTE }
                    if (primerPendiente != null) abierto = primerPendiente.name
                    if (!state.puedeGuardar) vibrarAlGuardar(context, esError = true)
                    viewModel.guardar()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = LemacGreenDark,
                    contentColor = Color.White
                )
            ) {
                Text(
                    text = "Guardar registro de hoy",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun TarjetaAmbito(
    ambito: AmbitoRegistro,
    estado: EstadoAmbito,
    abierto: Boolean,
    onAlternar: () -> Unit,
    onOmitir: () -> Unit,
    onRetomar: () -> Unit,
    contenido: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, LemacBorderSoft),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column {
            // Cabecera: ícono, nombre, estado y flecha
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(
                        onClickLabel = if (abierto) "Contraer ${ambito.etiqueta}" else "Expandir ${ambito.etiqueta}",
                        onClick = onAlternar
                    )
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = iconoAmbito(ambito),
                    contentDescription = null,
                    tint = LemacGreenDark
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = ambito.etiqueta,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = LemacGreenDark,
                    modifier = Modifier.weight(1f)
                )
                InsigniaEstado(estado)
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = if (abierto) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = null,
                    tint = LemacGreenDark
                )
            }

            if (abierto) {
                if (estado == EstadoAmbito.OMITIDO) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 8.dp, bottom = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "No registrarás este ámbito hoy.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = LemacGreenDark.copy(alpha = 0.75f),
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = onRetomar) { Text("Retomar") }
                    }
                } else {
                    Column(modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 8.dp)) {
                        contenido()
                        TextButton(
                            onClick = onOmitir,
                            modifier = Modifier.align(Alignment.End)
                        ) {
                            Text("Omitir este ámbito")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InsigniaEstado(estado: EstadoAmbito) {
    val (texto, fondo, color) = when (estado) {
        EstadoAmbito.PENDIENTE -> Triple("Pendiente", Color(0xFFFDF6EC), Color(0xFFD9822B))
        EstadoAmbito.COMPLETADO -> Triple("Listo", Color(0xFFE4EFE8), LemacGreenDark)
        EstadoAmbito.OMITIDO -> Triple("Omitido", Color(0xFFEDEDED), Color(0xFF6B6B6B))
    }
    Surface(shape = CircleShape, color = fondo) {
        Text(
            text = texto,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = color,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

private fun iconoAmbito(ambito: AmbitoRegistro): ImageVector = when (ambito) {
    AmbitoRegistro.ANIMO -> Icons.Default.CloudQueue
    AmbitoRegistro.DBT -> Icons.Default.MenuBook
    AmbitoRegistro.NEURO -> Icons.Default.Face
    AmbitoRegistro.ADICCION -> Icons.Default.LocalFireDepartment
}