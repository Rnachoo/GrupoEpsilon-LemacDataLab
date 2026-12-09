package com.example.lemacdatalab.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.lemacdatalab.ui.components.DeslindeCard
import com.example.lemacdatalab.ui.components.ErrorConexionCard
import com.example.lemacdatalab.ui.components.IdSinteticoCard
import com.example.lemacdatalab.domain.RolUsuario
import com.example.lemacdatalab.ui.theme.FondoClaro
import com.example.lemacdatalab.ui.theme.SuperficieBlanca
import com.example.lemacdatalab.ui.theme.TextoPrincipal
import com.example.lemacdatalab.ui.theme.TextoSecundario
import com.example.lemacdatalab.ui.theme.VerdePrincipal
import com.example.lemacdatalab.viewmodel.LoginViewModel

private val BotonDeshabilitado = Color(0xFFE4E4E0)

@Composable
fun LoginScreen(
    onIngresoExitoso: (RolUsuario) -> Unit,
    viewModel: LoginViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    // al autenticar guarda el rol, limpia el formulario y avanza segun el rol
    LaunchedEffect(state.ingresado) {
        if (state.ingresado) {
            val rol = state.rol
            viewModel.onIngresoConsumido()
            onIngresoExitoso(rol)
        }
    }

    Scaffold(containerColor = FondoClaro) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(Modifier.height(40.dp))

            Icon(
                imageVector = Icons.Outlined.Shield,
                contentDescription = null,
                tint = SuperficieBlanca,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(VerdePrincipal)
                    .padding(12.dp)
            )

            Text(
                text = "Portal de\nAutorregistro",
                fontFamily = FontFamily.Serif,
                fontSize = 30.sp,
                lineHeight = 36.sp,
                color = TextoPrincipal,
                textAlign = TextAlign.Center
            )

            Text(
                text = "Plataforma de auto-registro estructurado.\nPrivacidad desde el diseño.",
                fontSize = 14.sp,
                lineHeight = 20.sp,
                color = TextoSecundario,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(8.dp))

            IdSinteticoCard(
                valor = state.idSintetico,
                error = state.idError,
                onValorChange = viewModel::onIdChange,
                onConfirmar = viewModel::ingresar
            )

            DeslindeCard(
                aceptado = state.deslindeAceptado,
                onAceptadoChange = viewModel::onDeslindeChange
            )

            // boton justo abajo para que quede al alcance en cualquier pantalla
            Button(
                onClick = { viewModel.ingresar() },
                enabled = state.deslindeAceptado,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = VerdePrincipal,
                    contentColor = SuperficieBlanca,
                    disabledContainerColor = BotonDeshabilitado,
                    disabledContentColor = SuperficieBlanca
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                if (state.cargando) {
                    CircularProgressIndicator(
                        color = SuperficieBlanca,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Text("Conectando...", fontWeight = FontWeight.Bold)
                } else {
                    Text("Ingresar al Portal", fontWeight = FontWeight.Bold)
                    Spacer(Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Filled.ChevronRight,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            state.errorConexion?.let { mensaje ->
                ErrorConexionCard(
                    mensaje = mensaje,
                    onReintentar = viewModel::ingresar,
                    textoSecundario = if (state.puedeEntrarSinConexion) "Entrar sin conexión" else null,
                    onSecundario = viewModel::entrarSinConexion
                )
            }

            // Acceso rápido (modo demo)
            Text(
                text = "Acceso rápido (modo demo)",
                fontSize = 12.sp,
                color = TextoSecundario
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                RolUsuario.entries.forEach { rol ->
                    AssistChip(
                        onClick = { viewModel.onIdChange(rol.idDemo) },
                        label = { Text(etiquetaChip(rol)) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(Modifier.height(8.dp))
        }
    }
}

private fun etiquetaChip(rol: RolUsuario): String = when (rol) {
    RolUsuario.USUARIO -> "Usuario"
    RolUsuario.ADMIN -> "Admin"
    RolUsuario.EDITOR -> "Editor"
}