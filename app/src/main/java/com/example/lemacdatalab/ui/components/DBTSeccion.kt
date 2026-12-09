package com.example.lemacdatalab.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Balance
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Handshake
import androidx.compose.material.icons.outlined.RemoveCircleOutline
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusEvent
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.lemacdatalab.domain.HabilidadDbt
import com.example.lemacdatalab.domain.MAX_OTRO
import com.example.lemacdatalab.ui.theme.LemacBorderSoft
import com.example.lemacdatalab.ui.theme.LemacGreenDark
import com.example.lemacdatalab.ui.theme.LemacNoteBg
import com.example.lemacdatalab.ui.theme.WarmLowAccent
import com.example.lemacdatalab.viewmodel.DbtUiState
import com.example.lemacdatalab.viewmodel.DbtViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// Sección de DBT sin estado propio: recibe el estado y devuelve los cambios por callbacks.
// La usan DbtScreen y «Registro de hoy».
@Composable
fun DbtSeccion(
    state: DbtUiState,
    onIntensidadChange: (Int) -> Unit,
    onHabilidadChange: (HabilidadDbt) -> Unit,
    onHabilidadOtroChange: (String) -> Unit,
    onNotasChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val scope = rememberCoroutineScope()
    val bringIntoViewRequester = remember { BringIntoViewRequester() }

    val alTerminarTeclado = KeyboardActions(
        onDone = {
            focusManager.clearFocus()
            keyboardController?.hide()
        }
    )

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "Intensidad emocional",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = LemacGreenDark
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "Respira un segundo. ¿Qué tan intensa fue la emoción que sentiste?",
            style = MaterialTheme.typography.bodyMedium,
            color = LemacGreenDark.copy(alpha = 0.78f)
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Escala común 0 a 4 con número y etiqueta
        SelectorEscala(
            valor = state.intensidadEmocional,
            onValorChange = onIntensidadChange,
            titulo = "Intensidad emocional"
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "¿Qué habilidad pusiste en práctica?",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = LemacGreenDark
        )

        Spacer(modifier = Modifier.height(12.dp))

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            HabilidadDbt.entries.chunked(2).forEach { fila ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    fila.forEach { habilidad ->
                        ContextoChip(
                            texto = habilidad.etiqueta,
                            seleccionado = state.habilidad == habilidad,
                            icono = iconoParaHabilidadDbt(habilidad),
                            onClick = { onHabilidadChange(habilidad) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (fila.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        if (state.habilidad == HabilidadDbt.OTRO) {
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = state.habilidadOtro,
                onValueChange = onHabilidadOtroChange,
                label = { Text("Especifica la habilidad") },
                singleLine = true,
                isError = state.habilidadOtroError != null,
                supportingText = {
                    Text(state.habilidadOtroError ?: "${state.habilidadOtro.length}/$MAX_OTRO")
                },
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = alTerminarTeclado,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = coloresCampoDbt()
            )
        }

        // la habilidad es obligatoria
        state.habilidadError?.let { error ->
            Text(
                text = error,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = state.notas,
            onValueChange = onNotasChange,
            label = {
                Text("¿Cómo te ayudó esta habilidad o qué aprendiste del momento?")
            },
            isError = state.notasError != null,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences,
                imeAction = ImeAction.Done
            ),
            keyboardActions = alTerminarTeclado,
            modifier = Modifier
                .fillMaxWidth()
                .height(135.dp)
                .bringIntoViewRequester(bringIntoViewRequester)
                .onFocusEvent { focus ->
                    if (focus.isFocused) {
                        scope.launch {
                            delay(300) // espera a que el teclado termine de abrirse
                            bringIntoViewRequester.bringIntoView()
                        }
                    }
                },
            shape = RoundedCornerShape(16.dp),
            colors = coloresCampoDbt(),
            maxLines = 5
        )

        // Contador, o el mensaje de error
        Text(
            text = state.notasError ?: "${state.notas.length}/${DbtViewModel.MAX_NOTAS}",
            style = MaterialTheme.typography.labelSmall,
            color = if (state.notasError != null) MaterialTheme.colorScheme.error
            else LemacGreenDark.copy(alpha = 0.65f),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp, end = 4.dp),
            textAlign = TextAlign.End
        )
    }
}

@Composable
private fun coloresCampoDbt() = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = LemacNoteBg,
    unfocusedContainerColor = LemacNoteBg,
    errorContainerColor = LemacNoteBg,
    focusedBorderColor = WarmLowAccent,
    unfocusedBorderColor = LemacBorderSoft,
    focusedLabelColor = LemacGreenDark,
    unfocusedLabelColor = LemacGreenDark.copy(alpha = 0.7f),
    cursorColor = WarmLowAccent
)

private fun iconoParaHabilidadDbt(habilidad: HabilidadDbt): ImageVector {
    return when (habilidad) {
        HabilidadDbt.ACEPTACION -> Icons.Outlined.Spa
        HabilidadDbt.MINDFULNESS -> Icons.Outlined.SelfImprovement
        HabilidadDbt.TOLERANCIA -> Icons.Outlined.Shield
        HabilidadDbt.REGULACION -> Icons.Outlined.Balance
        HabilidadDbt.EFECTIVIDAD -> Icons.Outlined.Handshake
        HabilidadDbt.OTRO -> Icons.Outlined.Edit
        HabilidadDbt.NINGUNA -> Icons.Outlined.RemoveCircleOutline
    }
}