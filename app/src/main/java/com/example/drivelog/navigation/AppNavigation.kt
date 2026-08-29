package com.example.drivelog.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.drivelog.ui.screens.GastoScreen
import com.example.drivelog.ui.screens.HomeScreen
import com.example.drivelog.ui.screens.VehiculoFormScreen
import com.example.drivelog.ui.screens.VehiculosListScreen
import com.example.drivelog.viewmodel.GastoViewModel
import com.example.drivelog.viewmodel.VehiculoViewModel

object Rutas {
    const val HOME = "home"
    const val LISTA_VEHICULOS = "lista_vehiculos"
    const val FORMULARIO_VEHICULO = "formulario_vehiculo"
    const val GASTOS = "gastos"

    // Función auxiliar para construir la ruta con el ID del vehículo de forma segura
    fun crearRutaGastos(vehiculoId: Int) = "$GASTOS/$vehiculoId"
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val vehiculoViewModel: VehiculoViewModel = viewModel()
    val gastoViewModel: GastoViewModel = viewModel() // ViewModel para los gastos

    NavHost(navController = navController, startDestination = Rutas.HOME) {
        composable(Rutas.HOME) {
            HomeScreen(
                onNavigateToLista = { navController.navigate(Rutas.LISTA_VEHICULOS) },
                onNavigateToFormulario = { navController.navigate(Rutas.FORMULARIO_VEHICULO) }
            )
        }

        composable(Rutas.LISTA_VEHICULOS) {
            VehiculosListScreen(
                viewModel = vehiculoViewModel,
                gastoViewModel = gastoViewModel, // <-- Inyectado para calcular el gasto anual en la tarjeta
                onNavigateToFormulario = { navController.navigate(Rutas.FORMULARIO_VEHICULO) },
                onBackClick = { navController.popBackStack() },
                onNavigateToGastos = { vehiculoId ->
                    navController.navigate(Rutas.crearRutaGastos(vehiculoId))
                }
            )
        }

        composable(Rutas.FORMULARIO_VEHICULO) {
            VehiculoFormScreen(
                viewModel = vehiculoViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // Ruta para la gestión de gastos con el argumento vehiculoId
        composable(
            route = "${Rutas.GASTOS}/{vehiculoId}",
            arguments = listOf(navArgument("vehiculoId") { type = NavType.IntType })
        ) { backStackEntry ->
            val vehiculoId = backStackEntry.arguments?.getInt("vehiculoId") ?: 0
            GastoScreen(
                vehiculoId = vehiculoId,
                viewModel = gastoViewModel,
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}