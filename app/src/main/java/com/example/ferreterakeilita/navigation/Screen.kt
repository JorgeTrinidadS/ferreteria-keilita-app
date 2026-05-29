package com.example.ferreterakeilita.navigation

sealed class Screen(val route: String) {
    object Splash        : Screen("splash")
    object Login         : Screen("login")
    object Dashboard     : Screen("dashboard")
    object Inventario    : Screen("inventario")
    object ProductoForm  : Screen("producto_form?id={id}") {
        fun route(id: Int? = null) = if (id != null) "producto_form?id=$id" else "producto_form"
    }
    object EntradaStock  : Screen("entrada_stock/{id}") {
        fun route(id: Int) = "entrada_stock/$id"
    }
    object SalidaStock   : Screen("salida_stock/{id}") {
        fun route(id: Int) = "salida_stock/$id"
    }
    object Movimientos   : Screen("movimientos/{id}") {
        fun route(id: Int) = "movimientos/$id"
    }
    object Ventas        : Screen("ventas")
    object NuevaVenta    : Screen("nueva_venta")
    object Gastos        : Screen("gastos")
    object NuevoGasto    : Screen("nuevo_gasto")
    object Cuentas       : Screen("cuentas")
    object Reportes      : Screen("reportes")
    object Configuracion : Screen("configuracion")
    object Usuarios      : Screen("usuarios")
    object Clientes      : Screen("clientes")
}

val bottomNavScreens = listOf(
    Screen.Dashboard,
    Screen.Inventario,
    Screen.Ventas,
    Screen.Gastos,
    Screen.Cuentas,
)
