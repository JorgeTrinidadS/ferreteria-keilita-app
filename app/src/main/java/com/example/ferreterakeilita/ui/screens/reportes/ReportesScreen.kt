package com.example.ferreterakeilita.ui.screens.reportes

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ferreterakeilita.ui.components.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportesScreen(
    vm: ReportesViewModel = viewModel(),
    onBack: () -> Unit,
) {
    val state by vm.state.collectAsState()

    Scaffold(
        topBar = {
            FkTopBar(
                title   = "Reportes",
                onBack  = onBack,
                actions = { IconButton(onClick = { vm.load() }) { Icon(Icons.Default.Refresh, "Actualizar") } },
            )
        }
    ) { padding ->
        when {
            state.isLoading -> LoadingBox(Modifier.padding(padding))
            state.error != null -> Column(Modifier.padding(padding).padding(16.dp)) {
                ErrorCard(state.error!!, onRetry = { vm.load() })
            }
            else -> LazyColumn(
                modifier            = Modifier.padding(padding),
                contentPadding      = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                state.resumen?.let { r ->
                    item {
                        Text(
                            "Resumen del mes",
                            style      = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            StatCard(
                                label          = "Ventas",
                                value          = r.totalVentas.formatMoney(),
                                icon           = Icons.Default.ShoppingCart,
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor   = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier       = Modifier.weight(1f),
                            )
                            StatCard(
                                label          = "Gastos",
                                value          = r.totalGastos.formatMoney(),
                                icon           = Icons.Default.Payments,
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor   = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier       = Modifier.weight(1f),
                            )
                        }
                    }
                    item {
                        StatCard(
                            label          = "Ganancia neta",
                            value          = r.gananciaNeta.formatMoney(),
                            icon           = Icons.Default.TrendingUp,
                            containerColor = if (r.gananciaNeta >= 0)
                                MaterialTheme.colorScheme.tertiaryContainer
                            else
                                MaterialTheme.colorScheme.errorContainer,
                            contentColor   = if (r.gananciaNeta >= 0)
                                MaterialTheme.colorScheme.onTertiaryContainer
                            else
                                MaterialTheme.colorScheme.onErrorContainer,
                            modifier       = Modifier.fillMaxWidth(),
                        )
                    }
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            InfoTile("Num. ventas", "${r.cantidadVentas}", Modifier.weight(1f))
                            InfoTile("Por cobrar", r.cuentasPendientes.formatMoney(), Modifier.weight(1f))
                        }
                    }
                }

                state.inventario?.let { inv ->
                    item { HorizontalDivider() }
                    item {
                        Text("Inventario", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            InfoTile("Productos activos", "${inv.totalProductosActivos}", Modifier.weight(1f))
                            InfoTile("Stock bajo", "${inv.productosStockBajo}", Modifier.weight(1f))
                        }
                    }
                    item {
                        StatCard(
                            label          = "Valor del inventario",
                            value          = inv.valorInventario.formatMoney(),
                            icon           = Icons.Default.Inventory,
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            contentColor   = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier       = Modifier.fillMaxWidth(),
                        )
                    }
                }

                if (state.topProductos.isNotEmpty()) {
                    item { HorizontalDivider() }
                    item {
                        Text(
                            "Productos más vendidos",
                            style      = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    items(state.topProductos) { p ->
                        Card(
                            modifier  = Modifier.fillMaxWidth(),
                            shape     = RoundedCornerShape(12.dp),
                            elevation = CardDefaults.cardElevation(1.dp),
                        ) {
                            Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(p.nombre, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                    Text(
                                        "Vendido: ${p.totalVendido.toBigDecimal().stripTrailingZeros().toPlainString()} ${p.unidadMedida}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                Text(
                                    p.totalIngresos.formatMoney(),
                                    style      = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color      = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }
                    }
                }

                if (state.gastosCat.isNotEmpty()) {
                    item { HorizontalDivider() }
                    item {
                        Text(
                            "Gastos por categoría",
                            style      = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    val maxGasto = state.gastosCat.maxOfOrNull { it.total } ?: 1.0
                    items(state.gastosCat) { g ->
                        Card(
                            modifier  = Modifier.fillMaxWidth(),
                            shape     = RoundedCornerShape(12.dp),
                            elevation = CardDefaults.cardElevation(1.dp),
                        ) {
                            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier              = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(g.categoria, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Medium)
                                    Text(
                                        g.total.formatMoney(),
                                        style      = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        color      = MaterialTheme.colorScheme.secondary,
                                    )
                                }
                                LinearProgressIndicator(
                                    progress   = { (g.total / maxGasto).toFloat() },
                                    modifier   = Modifier.fillMaxWidth(),
                                    color      = MaterialTheme.colorScheme.secondary,
                                    trackColor = MaterialTheme.colorScheme.secondaryContainer,
                                )
                                Text(
                                    "${g.cantidad} gasto(s)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }

                item { Spacer(Modifier.height(16.dp)) }
            }
        }
    }
}

@Composable
private fun InfoTile(label: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape    = RoundedCornerShape(12.dp),
        colors   = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(
            modifier            = Modifier.padding(12.dp).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                value,
                style      = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color      = MaterialTheme.colorScheme.primary,
            )
            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
