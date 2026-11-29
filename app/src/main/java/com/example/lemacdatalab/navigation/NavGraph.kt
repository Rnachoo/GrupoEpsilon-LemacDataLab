package com.example.lemacdatalab.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.runtime.Composable
import androidx.lifecycle.Lifecycle
import com.example.lemacdatalab.screens.MisDatosScreen
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.lemacdatalab.data.SesionUsuario
import com.example.lemacdatalab.model.RolUsuario
import com.example.lemacdatalab.screens.AdiccionScreen
import com.example.lemacdatalab.screens.AdminScreen
import com.example.lemacdatalab.screens.DbtScreen
import com.example.lemacdatalab.screens.EditorScreen
import com.example.lemacdatalab.screens.HistorialScreen
import com.example.lemacdatalab.screens.LoginScreen
import com.example.lemacdatalab.screens.MenuScreen
import com.example.lemacdatalab.screens.MoodScreen
import com.example.lemacdatalab.screens.NeuroScreen
import com.example.lemacdatalab.screens.ProximamenteScreen
import com.example.lemacdatalab.screens.SplashScreen

private fun NavHostController.volverSeguro() {
    val actual = currentBackStackEntry ?: return
    if (actual.lifecycle.currentState == Lifecycle.State.RESUMED &&
        previousBackStackEntry != null
    ) {
        popBackStack()
    }
}

// Definición de las rutas y conexión de pantallas
@Composable
fun NavGraph(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = "splash"
    ) {
        composable("splash") {
            SplashScreen(
                onFinalizar = {
                    navController.navigate("login") {
                        popUpTo("splash") { inclusive = true }
                    }
                }
            )
        }

        composable("login") {
            LoginScreen(
                onIngresoExitoso = { rol ->
                    val destino = when (rol) {
                        RolUsuario.ADMIN -> "admin"
                        RolUsuario.EDITOR -> "editor"
                        RolUsuario.USUARIO -> "menu"
                    }
                    navController.navigate(destino) {
                        popUpTo("login") { inclusive = true }
                    }
                }
            )
        }

        composable("admin") {
            AdminScreen(
                onCerrarSesion = {
                    SesionUsuario.cerrar()
                    navController.navigate("login") {
                        popUpTo("admin") { inclusive = true }
                    }
                }
            )
        }

        composable("menu") {
            MenuScreen(
                alNavegarNeurodesarrollo = { navController.navigate("neurodesarrollo") },
                alNavegarDBT = { navController.navigate("dbt") },
                alNavegarAnimo = { navController.navigate("animo") },
                alNavegarAdicciones = { navController.navigate("adicciones") },
                alNavegarRegistroHoy = { navController.navigate("registro_hoy") },
                alNavegarHistorial = { navController.navigate("historial") },
                alNavegarMisDatos = { navController.navigate("misdatos") },
                alEditarRegistro = { registro ->
                    when (registro.tipoArea) {
                        "animo" -> navController.navigate("animo?idRegistro=${registro.idRegistro}")
                        "dbt" -> navController.navigate("dbt?idRegistro=${registro.idRegistro}")
                        "neurodesarrollo" -> navController.navigate("neurodesarrollo?idRegistro=${registro.idRegistro}")
                        "adicciones" -> navController.navigate("adicciones?idRegistro=${registro.idRegistro}")
                    }
                },
                alCerrarSesion = {
                    SesionUsuario.cerrar()
                    navController.navigate("login") {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = "animo?idRegistro={idRegistro}",
            arguments = listOf(navArgument("idRegistro") {
                type = NavType.IntType
                defaultValue = -1
            })
        ) { entrada ->
            val id = entrada.arguments?.getInt("idRegistro") ?: -1
            MoodScreen(
                onBack = { navController.volverSeguro() },
                idRegistro = id.takeIf { it != -1 }
            )
        }

        composable(
            route = "dbt?idRegistro={idRegistro}",
            arguments = listOf(navArgument("idRegistro") {
                type = NavType.IntType
                defaultValue = -1
            })
        ) { entrada ->
            val id = entrada.arguments?.getInt("idRegistro") ?: -1
            DbtScreen(
                onBack = { navController.volverSeguro() },
                idRegistro = id.takeIf { it != -1 }
            )
        }

        composable(
            route = "neurodesarrollo?idRegistro={idRegistro}",
            arguments = listOf(navArgument("idRegistro") {
                type = NavType.IntType
                defaultValue = -1
            })
        ) { entrada ->
            val id = entrada.arguments?.getInt("idRegistro") ?: -1
            NeuroScreen(
                onBack = { navController.volverSeguro() },
                idRegistro = id.takeIf { it != -1 }
            )
        }

        composable("historial") {
            HistorialScreen(
                onBack = { navController.volverSeguro() },
                onEditar = { registro ->
                    when (registro.tipoArea) {
                        "animo" -> navController.navigate("animo?idRegistro=${registro.idRegistro}")
                        "dbt" -> navController.navigate("dbt?idRegistro=${registro.idRegistro}")
                        "neurodesarrollo" -> navController.navigate("neurodesarrollo?idRegistro=${registro.idRegistro}")
                        "adicciones" -> navController.navigate("adicciones?idRegistro=${registro.idRegistro}")
                    }
                }
            )
        }

        composable("misdatos") {
            MisDatosScreen(
                onBack = { navController.volverSeguro() }
            )
        }

        // Panel de Editor de Contenidos
        composable("editor") {
            EditorScreen(
                onCerrarSesion = {
                    SesionUsuario.cerrar()
                    navController.navigate("login") {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = "adicciones?idRegistro={idRegistro}",
            arguments = listOf(navArgument("idRegistro") {
                type = NavType.IntType
                defaultValue = -1
            })
        ) { entrada ->
            val id = entrada.arguments?.getInt("idRegistro") ?: -1
            AdiccionScreen(
                onBack = { navController.volverSeguro() },
                idRegistro = id.takeIf { it != -1 }
            )
        }

        // Flujo unificado pendiente de integración (Paquete E)
        composable("registro_hoy") {
            ProximamenteScreen(
                titulo = "Registro de hoy",
                subtitulo = "Los 4 ámbitos en un solo flujo",
                icono = Icons.Default.DateRange,
                onBack = { navController.volverSeguro() }
            )
        }
    }
}