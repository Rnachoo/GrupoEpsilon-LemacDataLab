package com.example.lemacdatalab.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.lemacdatalab.ui.components.ContenidoDiarioCard
import com.example.lemacdatalab.ui.components.GraficoEvolucionAmbitoCard
import com.example.lemacdatalab.ui.components.LecturaModalDialog
import com.example.lemacdatalab.ui.components.TarjetaLineaEmergencia
import com.example.lemacdatalab.data.SesionUsuario
import com.example.lemacdatalab.domain.RegistroHistorial
import com.example.lemacdatalab.native.LINEAS_AYUDA
import com.example.lemacdatalab.native.NotificacionHelper
import com.example.lemacdatalab.native.compartirLecturaDiaria
import com.example.lemacdatalab.native.marcarNumeroEmergencia
import com.example.lemacdatalab.ui.theme.*
import com.example.lemacdatalab.viewmodel.ContenidoViewModel
import com.example.lemacdatalab.viewmodel.FiltroTipoRegistro
import com.example.lemacdatalab.viewmodel.HistorialViewModel
import com.example.lemacdatalab.viewmodel.MenuViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.launch

private val AmbarCalido = Color(0xFFFBBF24)

// Pantalla inicial: «Mi evolución» + acceso a «Registro de hoy», los 4 módulos y «Mi espacio»
@Composable
fun MenuScreen(
    idUsuario: String = SesionUsuario.usuarioActual?.identificadorSintetico ?: "AX-7B99",
    alNavegarNeurodesarrollo: () -> Unit = {},
    alNavegarDBT: () -> Unit = {},
    alNavegarAnimo: () -> Unit = {},
    alNavegarAdicciones: () -> Unit = {},
    alNavegarRegistroHoy: () -> Unit = {},
    alNavegarHistorial: () -> Unit = {},
    alNavegarMisDatos: () -> Unit = {},
    alEditarRegistro: (RegistroHistorial) -> Unit = {},
    alCerrarSesion: () -> Unit = {},
    contenidoViewModel: ContenidoViewModel = viewModel(factory = ContenidoViewModel.Factory),
    menuViewModel: MenuViewModel = viewModel(),
    historialViewModel: HistorialViewModel = viewModel()
) {
    val contenidos by contenidoViewModel.contenidos.collectAsStateWithLifecycle()
    val state by menuViewModel.uiState.collectAsStateWithLifecycle()
    val registrosEvolucion by historialViewModel.registros.collectAsStateWithLifecycle()
    val filtroActual by historialViewModel.filtroActual.collectAsStateWithLifecycle()
    val conteos by historialViewModel.conteos.collectAsStateWithLifecycle()
    val seriesPorAmbito by historialViewModel.seriesPorAmbito.collectAsStateWithLifecycle()
    val diasCarta by historialViewModel.diasCarta.collectAsStateWithLifecycle()
    val estadoSync by historialViewModel.estadoSyncUi.collectAsStateWithLifecycle()
    val pendientesSync by historialViewModel.pendientesSync.collectAsStateWithLifecycle()

    val lecturaDiaria = contenidos.firstOrNull()
    var lecturaAbierta by remember { mutableStateOf(false) }
    var guiaAbierta by remember { mutableStateOf(false) }
    var ayudaAbierta by remember { mutableStateOf(false) }
    var bandejaAbierta by remember { mutableStateOf(false) }
    var registroAEliminar by remember { mutableStateOf<RegistroHistorial?>(null) }
    var permisoSolicitado by rememberSaveable { mutableStateOf(false) }
    val context = LocalContext.current
    // Tres pestañas con «Mi evolución» como vista inicial
    val pagerState = rememberPagerState(pageCount = { 3 })
    val scope = rememberCoroutineScope()

    val permisoNotificaciones = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    LaunchedEffect(state.onboardingVisto, guiaAbierta) {
        if (state.onboardingVisto && !guiaAbierta && !permisoSolicitado &&
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            permisoSolicitado = true
            permisoNotificaciones.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    registroAEliminar?.let { registro ->
        DialogoConfirmarEliminar(
            registro = registro,
            onConfirmar = {
                historialViewModel.eliminar(registro.idRegistro)
                registroAEliminar = null
            },
            onCancelar = { registroAEliminar = null }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FondoClaro)
    ) {
        EncabezadoMenu(
            idUsuario = idUsuario,
            racha = state.racha,
            animarAyuda = !state.onboardingVisto,
            hayRegistroHoy = state.hayRegistroHoy,
            alAbrirGuia = {
                guiaAbierta = true
                menuViewModel.marcarOnboardingVisto()
            },
            alAbrirAyuda = { ayudaAbierta = true },
            alAbrirBandeja = { bandejaAbierta = true },
            alVerHistorial = alNavegarHistorial,
            alCerrarSesion = alCerrarSesion
        )

        Spacer(modifier = Modifier.height(12.dp))

        PestanasMenu(
            titulos = listOf("Mi evolución", "Módulos", "Mi espacio"),
            seleccionada = pagerState.currentPage,
            alSeleccionar = { scope.launch { pagerState.animateScrollToPage(it) } }
        )

        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) { pagina ->
            when (pagina) {
                0 -> {
                    // Pantalla inicial «Mi evolución»
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item(key = "registro_hoy_cta") {
                            TarjetaRegistroHoy(alHacerClic = alNavegarRegistroHoy)
                        }

                        item(key = "accesos_modulos") {
                            AccesosRapidosModulos(
                                alNavegarAnimo = alNavegarAnimo,
                                alNavegarDBT = alNavegarDBT,
                                alNavegarNeurodesarrollo = alNavegarNeurodesarrollo,
                                alNavegarAdicciones = alNavegarAdicciones
                            )
                        }

                        item(key = "estado_sync_menu") {
                            TarjetaEstadoSincronizacion(
                                estadoSync = estadoSync,
                                pendientes = pendientesSync,
                                onSincronizar = { historialViewModel.sincronizar() }
                            )
                        }

                        item(key = "titulo_evolucion") {
                            EncabezadoSeccion(
                                titulo = "Mi evolución",
                                subtitulo = "Gráficos por ámbito (7 y 30 días) y registros por fecha."
                            )
                        }

                        item(key = "selector_periodo_menu") {
                            SelectorPeriodoEvolucion(
                                diasSeleccionados = diasCarta,
                                onCambiarDias = { historialViewModel.setDiasCarta(it) }
                            )
                        }

                        item(key = "filtros_ambito_menu") {
                            BarraFiltrosAmbito(
                                filtroActual = filtroActual,
                                conteos = conteos,
                                onSeleccionar = { historialViewModel.setFiltro(it) },
                                modifier = Modifier.padding(horizontal = 0.dp)
                            )
                        }

                        val areasVisibles = areasParaFiltro(filtroActual)
                        items(areasVisibles, key = { "evolucion_grafico_$it" }) { area ->
                            seriesPorAmbito[area]?.let { serie ->
                                GraficoEvolucionAmbitoCard(
                                    serie = serie,
                                    mostrarSelectorDias = false
                                )
                            }
                        }

                        item(key = "titulo_listado") {
                            Text(
                                text = "Registros por fecha",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextoPrincipal,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }

                        when (val lista = registrosEvolucion) {
                            null -> item(key = "cargando_evolucion") {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(24.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator()
                                }
                            }

                            else -> if (lista.isEmpty()) {
                                item(key = "vacio_evolucion") {
                                    EstadoVacioHistorial(
                                        filtroActual = filtroActual,
                                        onLimpiarFiltro = { historialViewModel.setFiltro(FiltroTipoRegistro.TODOS) }
                                    )
                                }
                            } else {
                                items(lista, key = { "registro_menu_${it.idRegistro}" }) { registro ->
                                    TarjetaRegistro(
                                        registro = registro,
                                        onEditar = { alEditarRegistro(registro) },
                                        onEliminar = { registroAEliminar = registro }
                                    )
                                }
                            }
                        }
                    }
                }

                1 -> {
                    // Sección Módulos: Registro de hoy + los cuatro módulos individuales
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 24.dp, end = 24.dp, top = 16.dp, bottom = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            EncabezadoSeccion(
                                titulo = "Módulos de Autorregistro",
                                subtitulo = "Usa «Registro de hoy» o selecciona un área específica."
                            )
                        }
                        item {
                            TarjetaRegistroHoy(alHacerClic = alNavegarRegistroHoy)
                        }
                        item {
                            TarjetaModulo(
                                titulo = "Neurodesarrollo",
                                subtitulo = "Rutinas y autorregulación",
                                icono = Icons.Default.Face,
                                alHacerClic = alNavegarNeurodesarrollo
                            )
                        }
                        item {
                            TarjetaModulo(
                                titulo = "Diario DBT",
                                subtitulo = "Habilidades y emociones",
                                icono = Icons.AutoMirrored.Filled.MenuBook,
                                alHacerClic = alNavegarDBT
                            )
                        }
                        item {
                            TarjetaModulo(
                                titulo = "Estado de Ánimo",
                                subtitulo = "Escala y contexto",
                                icono = Icons.Default.CloudQueue,
                                alHacerClic = alNavegarAnimo
                            )
                        }
                        item {
                            TarjetaModulo(
                                titulo = "Adicciones",
                                subtitulo = "Impulsos y metas",
                                icono = Icons.Default.LocalFireDepartment,
                                alHacerClic = alNavegarAdicciones
                            )
                        }
                    }
                }

                else -> {
                    // Sección Mi espacio: lectura del día, ayuda y control de los datos
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 24.dp, end = 24.dp, top = 16.dp, bottom = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            EncabezadoSeccion(
                                titulo = "Mi espacio",
                                subtitulo = "Tu lectura del día, la ayuda y el control de tus datos."
                            )
                        }
                        if (lecturaDiaria != null) {
                            item {
                                ContenidoDiarioCard(
                                    contenido = lecturaDiaria,
                                    onClick = { lecturaAbierta = true }
                                )
                            }
                        }
                        item {
                            TarjetaModulo(
                                titulo = "Ayuda y Emergencias",
                                subtitulo = "Línea *4141 · Salud Responde · SAMU",
                                icono = Icons.Default.PhoneInTalk,
                                alHacerClic = { ayudaAbierta = true }
                            )
                        }
                        item {
                            TarjetaModulo(
                                titulo = "Mis datos",
                                subtitulo = "Exportar o eliminar mis registros",
                                icono = Icons.Default.Lock,
                                alHacerClic = alNavegarMisDatos
                            )
                        }
                    }
                }
            }
        }
    }

    if (lecturaAbierta && lecturaDiaria != null) {
        LecturaModalDialog(
            contenido = lecturaDiaria,
            onCerrar = { lecturaAbierta = false },
            onCompartir = { compartirLecturaDiaria(context, lecturaDiaria) }
        )
    }

    if (guiaAbierta) {
        GuiaBienvenidaDialog(onCerrar = { guiaAbierta = false })
    }

    if (ayudaAbierta) {
        AyudaEmergenciaDialog(onCerrar = { ayudaAbierta = false })
    }

    if (bandejaAbierta) {
        BandejaAlertasDialog(
            eventos = state.ultimosEventos,
            racha = state.racha,
            notificacionesActivas = NotificacionHelper.notificacionesActivas(context),
            onCerrar = { bandejaAbierta = false }
        )
    }
}

@Composable
private fun TarjetaRegistroHoy(alHacerClic: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {
                contentDescription = "Registro de hoy: Completa los 4 ámbitos del día, puedes omitir cualquiera"
            }
            .clickable { alHacerClic() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = VerdePrincipal),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(18.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Default.DateRange,
                    contentDescription = "Registro de hoy",
                    tint = VerdePrincipal,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(SuperficieBlanca)
                        .padding(10.dp)
                )
                Spacer(modifier = Modifier.width(14.dp))
                Column {
                    Text(
                        text = "Registro de hoy",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = SuperficieBlanca
                    )
                    Text(
                        text = "Completa los 4 ámbitos del día (puedes omitir cualquiera)",
                        fontSize = 12.sp,
                        color = SuperficieBlanca.copy(alpha = 0.95f)
                    )
                }
            }
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = "Ir a Registro de hoy",
                tint = SuperficieBlanca
            )
        }
    }
}

@Composable
private fun AccesosRapidosModulos(
    alNavegarAnimo: () -> Unit,
    alNavegarDBT: () -> Unit,
    alNavegarNeurodesarrollo: () -> Unit,
    alNavegarAdicciones: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        AccesoModuloCompacto(
            titulo = "Ánimo",
            icono = Icons.Default.CloudQueue,
            onClick = alNavegarAnimo,
            modifier = Modifier.weight(1f)
        )
        AccesoModuloCompacto(
            titulo = "DBT",
            icono = Icons.AutoMirrored.Filled.MenuBook,
            onClick = alNavegarDBT,
            modifier = Modifier.weight(1f)
        )
        AccesoModuloCompacto(
            titulo = "Neuro",
            icono = Icons.Default.Face,
            onClick = alNavegarNeurodesarrollo,
            modifier = Modifier.weight(1f)
        )
        AccesoModuloCompacto(
            titulo = "Adicciones",
            icono = Icons.Default.LocalFireDepartment,
            onClick = alNavegarAdicciones,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun AccesoModuloCompacto(
    titulo: String,
    icono: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .semantics(mergeDescendants = true) {
                contentDescription = "Abrir módulo $titulo"
            }
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = SuperficieBlanca),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icono,
                contentDescription = titulo,
                tint = VerdePrincipal,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = titulo,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextoPrincipal,
                maxLines = 1
            )
        }
    }
}

// dibuja la parte superior curva con los datos del usuario
@Composable
fun EncabezadoMenu(
    idUsuario: String,
    racha: Int,
    animarAyuda: Boolean,
    hayRegistroHoy: Boolean,
    alAbrirGuia: () -> Unit = {},
    alAbrirAyuda: () -> Unit = {},
    alAbrirBandeja: () -> Unit = {},
    alVerHistorial: () -> Unit = {},
    alCerrarSesion: () -> Unit = {}
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
            .background(VerdePrincipal)
            .padding(horizontal = 24.dp, vertical = 28.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Usuario",
                        tint = SuperficieBlanca,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(SuperficieBlanca.copy(alpha = 0.2f))
                            .padding(8.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(text = "USUARIO", color = SuperficieBlanca, fontSize = 12.sp)
                        Text(
                            text = "ID: $idUsuario",
                            color = SuperficieBlanca,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Text(
                            text = "Cerrar sesión",
                            color = SuperficieBlanca.copy(alpha = 0.8f),
                            fontSize = 12.sp,
                            modifier = Modifier
                                .padding(top = 2.dp)
                                .clickable { alCerrarSesion() }
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    BotonGuia(animado = animarAyuda, alHacerClic = alAbrirGuia)
                    Spacer(modifier = Modifier.width(8.dp))
                    BotonAccesoAyuda(alHacerClic = alAbrirAyuda)
                    Spacer(modifier = Modifier.width(8.dp))
                    BadgedBox(
                        badge = {
                            if (hayRegistroHoy) Badge(containerColor = AmbarCalido)
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = "Notificaciones",
                            tint = SuperficieBlanca,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(SuperficieBlanca.copy(alpha = 0.2f))
                                .clickable { alAbrirBandeja() }
                                .padding(8.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = SuperficieBlanca.copy(alpha = 0.15f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .padding(16.dp)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.FavoriteBorder,
                            contentDescription = "Racha",
                            tint = SuperficieBlanca
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(text = "Cumplimiento actual", color = SuperficieBlanca, fontWeight = FontWeight.Bold)
                            Text(
                                text = if (racha == 1) "1 día de registro continuo" else "$racha días de registro continuo",
                                color = SuperficieBlanca.copy(alpha = 0.8f),
                                fontSize = 12.sp
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = SuperficieBlanca.copy(alpha = 0.25f),
                        modifier = Modifier.clickable { alVerHistorial() }
                    ) {
                        Text(
                            text = "Ver Historial",
                            color = SuperficieBlanca,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EncabezadoSeccion(titulo: String, subtitulo: String) {
    Column {
        Text(
            text = titulo,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = TextoPrincipal
        )
        Text(
            text = subtitulo,
            fontSize = 13.sp,
            color = TextoSecundario,
            modifier = Modifier.padding(top = 2.dp)
        )
    }
}

@Composable
private fun PestanasMenu(
    titulos: List<String>,
    seleccionada: Int,
    alSeleccionar: (Int) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
            titulos.forEachIndexed { indice, titulo ->
                val activa = indice == seleccionada
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .selectable(
                            selected = activa,
                            onClick = { alSeleccionar(indice) },
                            role = Role.Tab
                        ),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = titulo,
                        fontSize = 14.sp,
                        fontWeight = if (activa) FontWeight.Bold else FontWeight.Medium,
                        color = if (activa) VerdePrincipal else TextoSecundario,
                        modifier = Modifier.padding(vertical = 12.dp)
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(3.dp)
                            .clip(RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp))
                            .background(if (activa) VerdePrincipal else Color.Transparent)
                    )
                }
            }
        }
        HorizontalDivider(color = TextoSecundario.copy(alpha = 0.15f))
    }
}

@Composable
fun TarjetaModulo(
    titulo: String,
    subtitulo: String,
    icono: ImageVector,
    alHacerClic: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { alHacerClic() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SuperficieBlanca),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(20.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icono,
                    contentDescription = titulo,
                    tint = VerdePrincipal,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(FondoClaro)
                        .padding(12.dp)
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(text = titulo, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextoPrincipal)
                    Text(text = subtitulo, fontSize = 14.sp, color = TextoSecundario)
                }
            }
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = "Ir",
                tint = TextoSecundario
            )
        }
    }
}

@Composable
private fun BotonGuia(animado: Boolean, alHacerClic: () -> Unit) {
    var desplazamiento = 0f
    var escalaHalo = 1f
    var opacidadHalo = 0f
    if (animado) {
        val transicion = rememberInfiniteTransition(label = "botonGuia")
        desplazamiento = transicion.animateFloat(
            initialValue = 0f,
            targetValue = -5f,
            animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
            label = "saltito"
        ).value
        escalaHalo = transicion.animateFloat(
            initialValue = 1f,
            targetValue = 1.35f,
            animationSpec = infiniteRepeatable(tween(900)),
            label = "escalaHalo"
        ).value
        opacidadHalo = transicion.animateFloat(
            initialValue = 0.6f,
            targetValue = 0f,
            animationSpec = infiniteRepeatable(tween(900)),
            label = "opacidadHalo"
        ).value
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.offset(y = desplazamiento.dp)
    ) {
        if (animado) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .graphicsLayer {
                        scaleX = escalaHalo
                        scaleY = escalaHalo
                        alpha = opacidadHalo
                    }
                    .clip(CircleShape)
                    .background(AmbarCalido)
            )
        }
        Icon(
            imageVector = Icons.Default.QuestionMark,
            contentDescription = "Guía de uso",
            tint = SuperficieBlanca,
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(SuperficieBlanca.copy(alpha = 0.2f))
                .clickable { alHacerClic() }
                .padding(8.dp)
        )
    }
}

@Composable
private fun BotonAccesoAyuda(alHacerClic: () -> Unit) {
    Icon(
        imageVector = Icons.Default.PhoneInTalk,
        contentDescription = "Líneas de ayuda y emergencia",
        tint = SuperficieBlanca,
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(SuperficieBlanca.copy(alpha = 0.2f))
            .clickable { alHacerClic() }
            .padding(8.dp)
    )
}

@Composable
private fun GuiaBienvenidaDialog(onCerrar: () -> Unit) {
    AlertDialog(
        onDismissRequest = onCerrar,
        containerColor = SuperficieBlanca,
        icon = { Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = null, tint = AmbarCalido) },
        title = {
            Text(text = "¿Cómo usar LemacDataLab?", fontWeight = FontWeight.Bold, color = TextoPrincipal)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                PasoGuia(numero = 1, titulo = "Elige un módulo o «Registro de hoy»", detalle = "Registra tus 4 ámbitos del día.")
                PasoGuia(numero = 2, titulo = "Evalúa sin juicios", detalle = "Usa la escala común de 0 a 4.")
                PasoGuia(numero = 3, titulo = "Mira tu evolución", detalle = "Filtra gráficos y registros por los 4 ámbitos.")
                PasoGuia(numero = 4, titulo = "Desliza el menú", detalle = "En «Mi espacio» están la lectura del día, la ayuda y tus datos.")
            }
        },
        confirmButton = {
            TextButton(onClick = onCerrar) {
                Text(text = "¡Entendido, empezar!", fontWeight = FontWeight.Bold, color = VerdePrincipal)
            }
        }
    )
}

@Composable
private fun AyudaEmergenciaDialog(onCerrar: () -> Unit) {
    val context = LocalContext.current
    AlertDialog(
        onDismissRequest = onCerrar,
        containerColor = SuperficieBlanca,
        icon = {
            Icon(
                imageVector = Icons.Default.PhoneInTalk,
                contentDescription = null,
                tint = VerdePrincipal,
                modifier = Modifier.size(32.dp)
            )
        },
        title = {
            Text(
                text = "Líneas de Ayuda y Emergencia",
                fontWeight = FontWeight.Bold,
                color = TextoPrincipal,
                fontSize = 18.sp,
                textAlign = TextAlign.Center
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "LemacDataLab es una app de autoayuda no monitoreada. Si necesitas orientación o estás atravesando una crisis, comunícate gratuitamente con estas líneas oficiales:",
                    fontSize = 13.sp,
                    color = TextoSecundario,
                    lineHeight = 18.sp
                )

                LINEAS_AYUDA.forEach { linea ->
                    TarjetaLineaEmergencia(
                        titulo = linea.titulo,
                        numero = linea.numero,
                        descripcion = linea.descripcion,
                        alLlamar = { marcarNumeroEmergencia(context, linea.numero) }
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onCerrar) {
                Text(text = "Cerrar", fontWeight = FontWeight.Bold, color = VerdePrincipal)
            }
        }
    )
}

@Composable
private fun PasoGuia(numero: Int, titulo: String, detalle: String) {
    Row(verticalAlignment = Alignment.Top) {
        Text(
            text = "$numero",
            color = SuperficieBlanca,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            modifier = Modifier
                .clip(CircleShape)
                .background(VerdePrincipal)
                .padding(horizontal = 8.dp, vertical = 2.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(text = titulo, fontWeight = FontWeight.Bold, color = TextoPrincipal)
            Text(text = detalle, fontSize = 14.sp, color = TextoSecundario)
        }
    }
}

@Composable
private fun BandejaAlertasDialog(
    eventos: List<RegistroHistorial>,
    racha: Int,
    notificacionesActivas: Boolean,
    onCerrar: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onCerrar,
        containerColor = SuperficieBlanca,
        title = {
            Text(text = "Actividad reciente", fontWeight = FontWeight.Bold, color = TextoPrincipal)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (eventos.isEmpty()) {
                    Text(
                        text = "Aún no tienes registros. Cuando completes un formulario aparecerá aquí.",
                        color = TextoSecundario
                    )
                } else {
                    eventos.forEach { evento ->
                        Text(
                            text = "${formatearEvento(evento.fechaHoraCreacion)} — Completaste ${tituloArea(evento.tipoArea)}",
                            fontSize = 14.sp,
                            color = TextoPrincipal
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.LocalFireDepartment,
                        contentDescription = null,
                        tint = WarmHighAccent
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = when (racha) {
                            0 -> "Cada pequeño registro cuenta. Hoy es un buen día para empezar."
                            1 -> "Racha actual: 1 día continuo. ¡Sigue así!"
                            else -> "Racha actual: $racha días continuos. ¡Sigue así!"
                        },
                        fontSize = 14.sp,
                        color = TextoPrincipal
                    )
                }
                if (!notificacionesActivas) {
                    Text(
                        text = "Las notificaciones del sistema están desactivadas. Tus avisos quedan guardados en esta bandeja.",
                        fontSize = 12.sp,
                        color = TextoSecundario
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onCerrar) {
                Text(text = "Cerrar", color = VerdePrincipal)
            }
        }
    )
}

private fun formatearEvento(fechaHora: String): String {
    val hoy = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    val fecha = fechaHora.take(10)
    val hora = fechaHora.drop(11).take(5)
    val dia = if (fecha == hoy) "Hoy" else "${fecha.drop(8)}/${fecha.drop(5).take(2)}"
    return "$dia $hora"
}
