package com.example.lemacdatalab.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.DirectionsWalk
import androidx.compose.material.icons.outlined.Air
import androidx.compose.material.icons.outlined.Bedtime
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Handshake
import androidx.compose.material.icons.outlined.Park
import androidx.compose.material.icons.outlined.PersonOff
import androidx.compose.material.icons.outlined.RemoveCircleOutline
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusEvent
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.lemacdatalab.domain.AccionProtectora
import com.example.lemacdatalab.domain.DesencadenanteAdiccion
import com.example.lemacdatalab.domain.EstadoObjetivo
import com.example.lemacdatalab.domain.MAX_OTRO
import com.example.lemacdatalab.ui.theme.LemacBorderSoft
import com.example.lemacdatalab.ui.theme.LemacGreenDark
import com.example.lemacdatalab.ui.theme.LemacNoteBg
import com.example.lemacdatalab.ui.theme.WarmLowAccent
import com.example.lemacdatalab.ui.theme.WarmLowBg
import com.example.lemacdatalab.viewmodel.AdiccionUiState
import com.example.lemacdatalab.viewmodel.AdiccionViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// seccion sin estado de adicciones
@Composable
fun AdiccionSeccion(
    state: AdiccionUiState,
    onCravingChange: (Int) -> Unit,
    onDesencadenanteChange: (DesencadenanteAdiccion) -> Unit,
    onDesencadenanteOtroChange: (String) -> Unit,
    onAccionChange: (AccionProtectora) -> Unit,
    onAccionOtroChange: (String) -> Unit,
    onEstadoObjetivoChange: (EstadoObjetivo) -> Unit,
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
            text = "Impulsos y metas",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = LemacGreenDark
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "Registra cómo estuvo el impulso hoy y qué hiciste para cuidarte.",
            style = MaterialTheme.typography.bodyMedium,
            color = LemacGreenDark.copy(alpha = 0.88f)
        )

        Spacer(modifier = Modifier.height(16.dp))

        ObjetivoCard(state.objetivo)

        Spacer(modifier = Modifier.height(24.dp))

        SelectorEscala(
            valor = state.craving,
            onValorChange = onCravingChange,
            titulo = "Craving"
        )

        Spacer(modifier = Modifier.height(24.dp))

        TituloGrupo("¿Qué lo desencadenó?")

        GrillaChips(
            descripcion = "Selector de desencadenante: ${state.desencadenante?.etiqueta ?: "sin seleccionar"}",
            opciones = DesencadenanteAdiccion.entries,
            seleccionada = state.desencadenante,
            etiqueta = { it.etiqueta },
            icono = ::iconoParaDesencadenante,
            onClick = onDesencadenanteChange
        )

        if (state.desencadenante == DesencadenanteAdiccion.OTRO) {
            CampoOtro(
                valor = state.desencadenanteOtro,
                onCambio = onDesencadenanteOtroChange,
                etiqueta = "Especifica el desencadenante",
                error = state.desencadenanteOtroError,
                acciones = alTerminarTeclado
            )
        }
        TextoError(state.desencadenanteError)

        Spacer(modifier = Modifier.height(24.dp))

        TituloGrupo("¿Qué acción protectora usaste?")

        GrillaChips(
            descripcion = "Selector de acción protectora: ${state.accion?.etiqueta ?: "sin seleccionar"}",
            opciones = AccionProtectora.entries,
            seleccionada = state.accion,
            etiqueta = { it.etiqueta },
            icono = ::iconoParaAccion,
            onClick = onAccionChange
        )

        if (state.accion == AccionProtectora.OTRO) {
            CampoOtro(
                valor = state.accionOtro,
                onCambio = onAccionOtroChange,
                etiqueta = "Especifica la acción",
                error = state.accionOtroError,
                acciones = alTerminarTeclado
            )
        }
        TextoError(state.accionError)

        Spacer(modifier = Modifier.height(24.dp))

        TituloGrupo("¿Cómo vas con tu objetivo hoy?")

        Column(
            modifier = Modifier.semantics {
                contentDescription = "Selector de estado del objetivo: ${state.estadoObjetivo?.etiqueta ?: "sin seleccionar"}"
            },
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            EstadoObjetivo.entries.forEach { estado ->
                ContextoChip(
                    texto = estado.etiqueta,
                    seleccionado = state.estadoObjetivo == estado,
                    onClick = { onEstadoObjetivoChange(estado) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
        TextoError(state.estadoObjetivoError)

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = state.notas,
            onValueChange = onNotasChange,
            label = { Text("Notas (opcional)") },
            isError = state.notasError != null,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences,
                imeAction = ImeAction.Done
            ),
            keyboardActions = alTerminarTeclado,
            modifier = Modifier
                .fillMaxWidth()
                .height(135.dp)
                .semantics {
                    contentDescription = "Campo de notas opcionales, ${state.notas.length} de ${AdiccionViewModel.MAX_NOTAS} caracteres"
                }
                .bringIntoViewRequester(bringIntoViewRequester)
                .onFocusEvent { focus ->
                    if (focus.isFocused) {
                        scope.launch {
                            delay(300)
                            bringIntoViewRequester.bringIntoView()
                        }
                    }
                },
            shape = RoundedCornerShape(16.dp),
            colors = coloresCampoAdiccion(),
            maxLines = 5
        )

        Text(
            text = state.notasError ?: "${state.notas.length}/${AdiccionViewModel.MAX_NOTAS}",
            style = MaterialTheme.typography.labelSmall,
            color = if (state.notasError != null) MaterialTheme.colorScheme.error
            else LemacGreenDark.copy(alpha = 0.85f),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp, end = 4.dp),
            textAlign = TextAlign.End
        )
    }
}

// objetivo del perfil
@Composable
private fun ObjetivoCard(objetivo: String?) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {},
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = WarmLowBg),
        border = BorderStroke(1.dp, LemacBorderSoft)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = Icons.Outlined.Flag,
                contentDescription = null,
                tint = WarmLowAccent,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "Tu objetivo",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = WarmLowAccent
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = objetivo ?: "Aún no tienes un objetivo definido en tu perfil.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = LemacGreenDark
                )
            }
        }
    }
}

@Composable
private fun <T> GrillaChips(
    descripcion: String,
    opciones: List<T>,
    seleccionada: T?,
    etiqueta: (T) -> String,
    icono: (T) -> ImageVector,
    onClick: (T) -> Unit
) {
    Column(
        modifier = Modifier.semantics { contentDescription = descripcion },
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        opciones.chunked(2).forEach { fila ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                fila.forEach { opcion ->
                    ContextoChip(
                        texto = etiqueta(opcion),
                        seleccionado = seleccionada == opcion,
                        icono = icono(opcion),
                        onClick = { onClick(opcion) },
                        modifier = Modifier.weight(1f)
                    )
                }
                if (fila.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun CampoOtro(
    valor: String,
    onCambio: (String) -> Unit,
    etiqueta: String,
    error: String?,
    acciones: KeyboardActions
) {
    Spacer(modifier = Modifier.height(12.dp))
    OutlinedTextField(
        value = valor,
        onValueChange = onCambio,
        label = { Text(etiqueta) },
        singleLine = true,
        isError = error != null,
        supportingText = { Text(error ?: "${valor.length}/$MAX_OTRO") },
        keyboardOptions = KeyboardOptions(
            capitalization = KeyboardCapitalization.Sentences,
            imeAction = ImeAction.Done
        ),
        keyboardActions = acciones,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = coloresCampoAdiccion()
    )
}

@Composable
private fun TituloGrupo(texto: String) {
    Text(
        text = texto,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = LemacGreenDark
    )
    Spacer(modifier = Modifier.height(12.dp))
}

@Composable
private fun TextoError(mensaje: String?) {
    mensaje?.let {
        Text(
            text = it,
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(top = 8.dp)
        )
    }
}

@Composable
private fun coloresCampoAdiccion() = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = LemacNoteBg,
    unfocusedContainerColor = LemacNoteBg,
    errorContainerColor = LemacNoteBg,
    focusedBorderColor = WarmLowAccent,
    unfocusedBorderColor = LemacBorderSoft,
    focusedLabelColor = LemacGreenDark,
    unfocusedLabelColor = LemacGreenDark.copy(alpha = 0.85f),
    cursorColor = WarmLowAccent
)

private fun iconoParaDesencadenante(d: DesencadenanteAdiccion): ImageVector = when (d) {
    DesencadenanteAdiccion.ESTRES -> Icons.Outlined.Bolt
    DesencadenanteAdiccion.SOCIAL -> Icons.Outlined.Groups
    DesencadenanteAdiccion.AISLAMIENTO -> Icons.Outlined.PersonOff
    DesencadenanteAdiccion.CANSANCIO -> Icons.Outlined.Bedtime
    DesencadenanteAdiccion.CONFLICTO -> Icons.Outlined.Forum
    DesencadenanteAdiccion.NINGUNO -> Icons.Outlined.RemoveCircleOutline
    DesencadenanteAdiccion.OTRO -> Icons.Outlined.Edit
}

private fun iconoParaAccion(a: AccionProtectora): ImageVector = when (a) {
    AccionProtectora.RED_APOYO -> Icons.Outlined.Handshake
    AccionProtectora.CAMINAR -> Icons.AutoMirrored.Outlined.DirectionsWalk
    AccionProtectora.RESPIRACION -> Icons.Outlined.Air
    AccionProtectora.AMBIENTE -> Icons.Outlined.Park
    AccionProtectora.POSPONER -> Icons.Outlined.Timer
    AccionProtectora.NINGUNA -> Icons.Outlined.RemoveCircleOutline
    AccionProtectora.OTRO -> Icons.Outlined.Edit
}
