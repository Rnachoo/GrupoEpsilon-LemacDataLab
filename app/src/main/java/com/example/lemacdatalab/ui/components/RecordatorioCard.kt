package com.example.lemacdatalab.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.lemacdatalab.domain.ConfigRecordatorio
import com.example.lemacdatalab.domain.formatearHora
import com.example.lemacdatalab.ui.theme.LemacBorderSoft
import com.example.lemacdatalab.ui.theme.SuperficieBlanca
import com.example.lemacdatalab.ui.theme.TextoPrincipal
import com.example.lemacdatalab.ui.theme.TextoSecundario
import com.example.lemacdatalab.ui.theme.VerdePrincipal
import com.example.lemacdatalab.ui.theme.WarmHighAccent

// interruptor y hora del recordatorio
@Composable
fun RecordatorioCard(
    config: ConfigRecordatorio,
    permisoDenegado: Boolean,
    onActivoChange: (Boolean) -> Unit,
    onCambiarHora: () -> Unit
) {
    val hora = formatearHora(config.hora, config.minuto)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SuperficieBlanca),
        border = BorderStroke(1.dp, LemacBorderSoft),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.NotificationsActive,
                    contentDescription = null,
                    tint = VerdePrincipal,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Recordatorio diario",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextoPrincipal
                    )
                    Text(
                        text = if (config.activo) "Activo todos los días a las $hora" else "Desactivado",
                        fontSize = 14.sp,
                        color = TextoSecundario
                    )
                }
                Switch(
                    checked = config.activo,
                    onCheckedChange = onActivoChange,
                    colors = SwitchDefaults.colors(checkedTrackColor = VerdePrincipal),
                    modifier = Modifier.semantics {
                        contentDescription = "Recordatorio diario ${if (config.activo) "activado" else "desactivado"}"
                    }
                )
            }

            if (config.activo) {
                OutlinedButton(
                    onClick = onCambiarHora,
                    modifier = Modifier.padding(top = 12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Schedule,
                        contentDescription = null,
                        tint = VerdePrincipal,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Cambiar hora ($hora)", color = VerdePrincipal)
                }
            }

            if (permisoDenegado) {
                Text(
                    text = "Activa las notificaciones de la app en Ajustes para recibir el recordatorio.",
                    fontSize = 13.sp,
                    color = WarmHighAccent,
                    modifier = Modifier.padding(top = 12.dp)
                )
            }

            Text(
                text = "El aviso es genérico y no muestra tus datos.",
                fontSize = 12.sp,
                color = TextoSecundario,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}

// selector de hora 24h
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SelectorHoraDialog(
    hora: Int,
    minuto: Int,
    onConfirmar: (Int, Int) -> Unit,
    onCerrar: () -> Unit
) {
    val estado = rememberTimePickerState(initialHour = hora, initialMinute = minuto, is24Hour = true)

    AlertDialog(
        onDismissRequest = onCerrar,
        containerColor = SuperficieBlanca,
        title = { Text("Hora del recordatorio", fontWeight = FontWeight.Bold, color = TextoPrincipal) },
        text = { TimePicker(state = estado) },
        confirmButton = {
            TextButton(onClick = { onConfirmar(estado.hour, estado.minute) }) {
                Text("Guardar", color = VerdePrincipal, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onCerrar) {
                Text("Cancelar", color = TextoSecundario)
            }
        }
    )
}
