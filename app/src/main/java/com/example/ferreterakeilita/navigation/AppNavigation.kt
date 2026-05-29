package com.example.ferreterakeilita.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ferreterakeilita.data.SessionManager
import com.example.ferreterakeilita.ui.screens.clientes.ClientesScreen
import com.example.ferreterakeilita.ui.screens.configuracion.ConfiguracionScreen
import com.example.ferreterakeilita.ui.screens.splash.SplashScreen
import com.example.ferreterakeilita.ui.screens.usuarios.UsuariosScreen
import com.example.ferreterakeilita.ui.screens.cuentas.CuentasScreen
import com.example.ferreterakeilita.ui.screens.dashboard.DashboardScreen
import com.example.ferreterakeilita.ui.screens.gastos.GastosScreen
import com.example.ferreterakeilita.ui.screens.gastos.NuevoGastoScreen
import com.example.ferreterakeilita.ui.screens.inventario.EntradaStockScreen
import com.example.ferreterakeilita.ui.screens.inventario.InventarioScreen
import com.example.ferreterakeilita.ui.screens.inventario.ProductoFormScreen
import com.example.ferreterakeilita.ui.screens.inventario.MovimientosScreen
import com.example.ferreterakeilita.ui.screens.inventario.SalidaStockScreen
import com.example.ferreterakeilita.ui.screens.login.LoginScreen
import com.example.ferreterakeilita.ui.screens.reportes.ReportesScreen
import com.example.ferreterakeilita.ui.screens.ventas.NuevaVentaScreen
import com.example.ferreterakeilita.ui.screens.ventas.VentasScreen

data class BottomNavItem(
    val screen: Screen,
    val label: String,
    val icon: ImageVector,
)

val bottomNavItems = listOf(
    BottomNavItem(Screen.Dashboard,  "Inicio",      Icons.Default.Home),
    BottomNavItem(Screen.Inventario, "Inventario",  Icons.Default.Inventory),
    BottomNavItem(Screen.Ventas,     "Ventas",      Icons.AutoMirrored.Filled.List),
    BottomNavItem(Screen.Gastos,     "Gastos",      Icons.Default.Payments),
    BottomNavItem(Screen.Cuentas,    "Cuentas",     Icons.Default.AccountBalance),
)

@Composable
fun AppNavigation(authDestination: String) {
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route

    LaunchedEffect(Unit) {
        SessionManager.unauthorized.collect {
            navController.navigate(Screen.Login.route) {
                popUpTo(0) { inclusive = true }
            }
        }
    }

    val showBottomBar = bottomNavItems.any { it.screen.route == currentRoute }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    bottomNavItems.forEach { item ->
                        val selected = backStack?.destination?.hierarchy
                            ?.any { it.route == item.screen.route } == true
                        NavigationBarItem(
                            selected = selected,
                            onClick  = {
                                navController.navigate(item.screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState    = true
                                }
                            },
                            icon  = { Icon(item.icon, contentDescription = item.label) },
                            label = { Text(item.label, style = MaterialTheme.typography.labelSmall) },
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController    = navController,
            startDestination = Screen.Splash.route,
            modifier         = Modifier.padding(innerPadding),
            enterTransition  = { slideInHorizontally { it / 3 } + fadeIn() },
            exitTransition   = { slideOutHorizontally { -it / 3 } + fadeOut() },
            popEnterTransition  = { slideInHorizontally { -it / 3 } + fadeIn() },
            popExitTransition   = { slideOutHorizontally { it / 3 } + fadeOut() },
        ) {
            composable(
                route           = Screen.Splash.route,
                enterTransition = { fadeIn(tween(0)) },
                exitTransition  = { fadeOut(tween(500)) },
            ) {
                SplashScreen(onFinished = {
                    navController.navigate(authDestination) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                })
            }

            composable(Screen.Login.route) {
                LoginScreen(
                    onLoginSuccess = {
                        navController.navigate(Screen.Dashboard.route) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    },
                    onConfigServer = { navController.navigate(Screen.Configuracion.route) },
                )
            }

            composable(Screen.Dashboard.route) {
                DashboardScreen(
                    onNavigateInventario   = { navController.navigate(Screen.Inventario.route) },
                    onNavigateVentas       = { navController.navigate(Screen.Ventas.route) },
                    onNavigateReportes     = { navController.navigate(Screen.Reportes.route) },
                    onNavigateClientes     = { navController.navigate(Screen.Clientes.route) },
                    onNavigateConfiguracion = { navController.navigate(Screen.Configuracion.route) },
                    onLogout = {
                        navController.navigate(Screen.Login.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    },
                )
            }

            composable(Screen.Inventario.route) {
                InventarioScreen(
                    onAddProducto      = { navController.navigate(Screen.ProductoForm.route()) },
                    onEditProducto     = { id -> navController.navigate(Screen.ProductoForm.route(id)) },
                    onEntradaStock     = { id -> navController.navigate(Screen.EntradaStock.route(id)) },
                    onSalidaStock      = { id -> navController.navigate(Screen.SalidaStock.route(id)) },
                    onVerMovimientos   = { id -> navController.navigate(Screen.Movimientos.route(id)) },
                )
            }

            composable(
                route     = Screen.ProductoForm.route,
                arguments = listOf(navArgument("id") { type = NavType.StringType; nullable = true; defaultValue = null }),
            ) { back ->
                val id = back.arguments?.getString("id")?.toIntOrNull()
                ProductoFormScreen(
                    productoId = id,
                    onBack     = { navController.popBackStack() },
                )
            }

            composable(
                route     = Screen.EntradaStock.route,
                arguments = listOf(navArgument("id") { type = NavType.IntType }),
            ) { back ->
                val id = back.arguments?.getInt("id") ?: return@composable
                EntradaStockScreen(
                    productoId = id,
                    onBack     = { navController.popBackStack() },
                )
            }

            composable(
                route     = Screen.SalidaStock.route,
                arguments = listOf(navArgument("id") { type = NavType.IntType }),
            ) { back ->
                val id = back.arguments?.getInt("id") ?: return@composable
                SalidaStockScreen(
                    productoId = id,
                    onBack     = { navController.popBackStack() },
                )
            }

            composable(
                route     = Screen.Movimientos.route,
                arguments = listOf(navArgument("id") { type = NavType.IntType }),
            ) { back ->
                val id = back.arguments?.getInt("id") ?: return@composable
                MovimientosScreen(
                    productoId = id,
                    onBack     = { navController.popBackStack() },
                )
            }

            composable(Screen.Ventas.route) {
                VentasScreen(
                    onNuevaVenta = { navController.navigate(Screen.NuevaVenta.route) },
                )
            }

            composable(Screen.NuevaVenta.route) {
                NuevaVentaScreen(
                    onBack    = { navController.popBackStack() },
                    onSuccess = { navController.popBackStack() },
                )
            }

            composable(Screen.Gastos.route) {
                GastosScreen(
                    onNuevoGasto = { navController.navigate(Screen.NuevoGasto.route) },
                )
            }

            composable(Screen.NuevoGasto.route) {
                NuevoGastoScreen(
                    onBack    = { navController.popBackStack() },
                    onSuccess = { navController.popBackStack() },
                )
            }

            composable(Screen.Cuentas.route) {
                CuentasScreen()
            }

            composable(Screen.Reportes.route) {
                ReportesScreen(onBack = { navController.popBackStack() })
            }

            composable(Screen.Configuracion.route) {
                ConfiguracionScreen(
                    onBack              = { navController.popBackStack() },
                    onGestionUsuarios   = { navController.navigate(Screen.Usuarios.route) },
                )
            }

            composable(Screen.Usuarios.route) {
                UsuariosScreen(onBack = { navController.popBackStack() })
            }

            composable(Screen.Clientes.route) {
                ClientesScreen(onBack = { navController.popBackStack() })
            }
        }
    }
}
