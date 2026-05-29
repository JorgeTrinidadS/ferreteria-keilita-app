package com.example.ferreterakeilita.ui.screens.dashboard

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ferreterakeilita.ui.components.*
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    vm: DashboardViewModel = viewModel(),
    onNavigateInventario:    () -> Unit,
    onNavigateVentas:        () -> Unit,
    onNavigateReportes:      () -> Unit,
    onNavigateClientes:      () -> Unit = {},
    onNavigateConfiguracion: () -> Unit = {},
    onLogout:                () -> Unit,
) {
    val state by vm.state.collectAsState()
    var showLogoutDialog by remember { mutableStateOf(false) }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) vm.load()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title  = { Text("Cerrar sesión") },
            text   = { Text("¿Desea cerrar la sesión actual?") },
            confirmButton = {
                TextButton(onClick = { showLogoutDialog = false; vm.logout(); onLogout() }) { Text("Salir") }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) { Text("Cancelar") }
            },
        )
    }

    Scaffold(
        topBar = {
            FkTopBar(
                title   = "Ferretería Keilita",
                actions = {
                    IconButton(onClick = { vm.load() }) { Icon(Icons.Default.Refresh, "Actualizar") }
                    IconButton(onClick = onNavigateConfiguracion) { Icon(Icons.Default.Settings, "Configuración") }
                    IconButton(onClick = { showLogoutDialog = true }) { Icon(Icons.Default.ExitToApp, "Salir") }
                },
            )
        }
    ) { padding ->
        when {
            state.isLoading -> LoadingBox(Modifier.padding(padding))
            state.error != null -> Column(Modifier.padding(padding)) {
                ErrorCard(state.error!!, onRetry = { vm.load() })
            }
            else -> {
                LazyColumn(
                    modifier = Modifier.padding(padding).fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    item {
                        val hour = java.time.LocalTime.now().hour
                        val greeting = when {
                            hour < 12 -> "Buenos días"
                            hour < 18 -> "Buenas tardes"
                            else      -> "Buenas noches"
                        }
                        val today = LocalDate.now()
                            .format(DateTimeFormatter.ofPattern("EEEE d 'de' MMMM", Locale("es")))
                            .replaceFirstChar { it.uppercase() }
                        Column {
                            Text("$greeting, ${state.userName.ifEmpty { "Usuario" }}", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                            Text(today, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }

                    state.resumen?.let { r ->
                        item {
                            Text("Este mes", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        }
                        item {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                item {
                                    StatCard(
                                        label = "Ventas",
                                        value = r.totalVentas.formatMoney(),
                                        icon  = Icons.Default.ShoppingCart,
                                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                                        contentColor   = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.width(160.dp),
                                        onClick  = onNavigateVentas,
                                    )
                                }
                                item {
                                    StatCard(
                                        label = "Gastos",
                                        value = r.totalGastos.formatMoney(),
                                        icon  = Icons.Default.Payments,
                                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                        contentColor   = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.width(160.dp),
                                    )
                                }
                                item {
                                    StatCard(
                                        label = "Ganancia",
                                        value = r.gananciaNeta.formatMoney(),
                                        icon  = Icons.Default.TrendingUp,
                                        containerColor = if (r.gananciaNeta >= 0)
                                            MaterialTheme.colorScheme.tertiaryContainer
                                        else
                                            MaterialTheme.colorScheme.errorContainer,
                                        contentColor = if (r.gananciaNeta >= 0)
                                            MaterialTheme.colorScheme.onTertiaryContainer
                                        else
                                            MaterialTheme.colorScheme.onErrorContainer,
                                        modifier = Modifier.width(160.dp),
                                        onClick  = onNavigateReportes,
                                    )
                                }
                                item {
                                    StatCard(
                                        label = "Por cobrar",
                                        value = r.cuentasPendientes.formatMoney(),
                                        icon  = Icons.Default.AccountBalance,
                                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                        contentColor   = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.width(160.dp),
                                    )
                                }
                            }
                        }
                    }

                    if (state.alertasStock.isNotEmpty()) {
                        item {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Warning, null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    "Stock bajo (${state.alertasStock.size} productos)",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.error,
                                )
                            }
                        }
                        items(state.alertasStock.take(5)) { alerta ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape    = RoundedCornerShape(12.dp),
                                colors   = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.4f)),
                                onClick  = onNavigateInventario,
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(Icons.Default.Inventory, null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(20.dp))
                                    Spacer(Modifier.width(12.dp))
                                    Column(Modifier.weight(1f)) {
                                        Text(alerta.nombre, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                                        Text(
                                            "Stock: ${alerta.stockActual} / Mín: ${alerta.stockMinimo} ${alerta.unidadMedida}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    StatusChip("Stock bajo", MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                        if (state.alertasStock.size > 5) {
                            item {
                                TextButton(onClick = onNavigateInventario, modifier = Modifier.fillMaxWidth()) {
                                    Text("Ver todos (${state.alertasStock.size - 5} más)")
                                }
                            }
                        }
                    }

                    item {
                        Text("Acciones rápidas", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    }
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(
                                modifier              = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                QuickActionButton(
                                    label   = "Nueva venta",
                                    icon    = Icons.Default.AddShoppingCart,
                                    onClick = onNavigateVentas,
                                    modifier = Modifier.weight(1f),
                                )
                                QuickActionButton(
                                    label   = "Inventario",
                                    icon    = Icons.Default.Inventory,
                                    onClick = onNavigateInventario,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            Row(
                                modifier              = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                QuickActionButton(
                                    label   = "Clientes",
                                    icon    = Icons.Default.Group,
                                    onClick = onNavigateClientes,
                                    modifier = Modifier.weight(1f),
                                )
                                QuickActionButton(
                                    label   = "Reportes",
                                    icon    = Icons.Default.BarChart,
                                    onClick = onNavigateReportes,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }

                    item { Spacer(Modifier.height(8.dp)) }
                }
            }
        }
    }
}

@Composable
private fun QuickActionButton(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape    = RoundedCornerShape(16.dp),
        colors   = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        onClick  = onClick,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(28.dp))
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
