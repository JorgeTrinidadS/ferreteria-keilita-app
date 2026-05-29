package com.example.ferreterakeilita.ui.screens.ventas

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
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ferreterakeilita.data.api.models.Venta
import com.example.ferreterakeilita.ui.components.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VentasScreen(
    vm: VentasViewModel = viewModel(),
    onNuevaVenta: () -> Unit,
) {
    val state by vm.state.collectAsState()
    var showAnularDialog by remember { mutableStateOf<Int?>(null) }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) vm.load()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    showAnularDialog?.let { ventaId ->
        AlertDialog(
            onDismissRequest = { showAnularDialog = null },
            title  = { Text("Anular venta") },
            text   = { Text("¿Está seguro de que desea anular esta venta? El stock será restaurado.") },
            confirmButton = {
                TextButton(onClick = { vm.anular(ventaId); showAnularDialog = null }) {
                    Text("Anular", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAnularDialog = null }) { Text("Cancelar") }
            },
        )
    }

    Scaffold(
        topBar = {
            FkTopBar(
                title   = "Ventas",
                actions = { IconButton(onClick = { vm.load() }) { Icon(Icons.Default.Refresh, "Actualizar") } },
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onNuevaVenta,
                icon    = { Icon(Icons.Default.Add, null) },
                text    = { Text("Nueva venta") },
            )
        },
    ) { padding ->
        Column(Modifier.padding(padding)) {
            if (state.ventas.isNotEmpty()) {
                val totalPeriodo = state.ventas.filter { it.estado == "completada" }.sumOf { it.total }
                Surface(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                    shape    = RoundedCornerShape(12.dp),
                    color    = MaterialTheme.colorScheme.primaryContainer,
                ) {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.ShoppingCart, null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(8.dp))
                        Column(Modifier.weight(1f)) {
                            Text("Total del período", style = MaterialTheme.typography.labelMedium)
                            Text(
                                totalPeriodo.formatMoney(),
                                style      = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color      = MaterialTheme.colorScheme.primary,
                            )
                        }
                        Text(
                            "${state.ventas.count { it.estado == "completada" }} ventas",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }
                }
            }

            when {
                state.isLoading  -> LoadingBox()
                state.error != null -> ErrorCard(state.error!!, onRetry = { vm.load() })
                state.ventas.isEmpty() -> EmptyState(
                    icon     = Icons.Default.ReceiptLong,
                    title    = "Sin ventas",
                    subtitle = "Las ventas del período aparecerán aquí",
                    modifier = Modifier.fillMaxSize(),
                )
                else -> LazyColumn(
                    contentPadding      = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(state.ventas.sortedByDescending { it.fecha }, key = { it.id }) { venta ->
                        VentaCard(
                            venta    = venta,
                            onAnular = { if (venta.estado == "completada") showAnularDialog = venta.id },
                        )
                    }
                    item { Spacer(Modifier.height(80.dp)) }
                }
            }
        }
    }
}

@Composable
private fun VentaCard(venta: Venta, onAnular: () -> Unit) {
    val isAnulada = venta.estado == "anulada"

    Card(
        modifier  = Modifier.fillMaxWidth(),
        shape     = RoundedCornerShape(14.dp),
        elevation = CardDefaults.cardElevation(2.dp),
        colors    = CardDefaults.cardColors(
            containerColor = if (isAnulada)
                MaterialTheme.colorScheme.surfaceVariant
            else
                MaterialTheme.colorScheme.surface,
        ),
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(
                modifier = Modifier.size(44.dp),
                shape    = RoundedCornerShape(12.dp),
                color    = if (isAnulada)
                    MaterialTheme.colorScheme.errorContainer
                else
                    MaterialTheme.colorScheme.primaryContainer,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        if (isAnulada) Icons.Default.Cancel else Icons.Default.ReceiptLong,
                        null,
                        tint     = if (isAnulada) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp),
                    )
                }
            }

            Spacer(Modifier.width(12.dp))

            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "Venta #${venta.id}",
                        style      = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        modifier   = Modifier.weight(1f),
                    )
                    StatusChip(
                        label = venta.estado.replaceFirstChar { it.uppercase() },
                        color = if (isAnulada) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                    )
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    venta.total.formatMoney(),
                    style      = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold,
                    color      = if (isAnulada)
                        MaterialTheme.colorScheme.outline
                    else
                        MaterialTheme.colorScheme.onSurface,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(venta.fecha.toDisplayDate(), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("•", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(venta.metodoPago.replaceFirstChar { it.uppercase() }, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("•", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("${venta.items.size} ítem(s)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            if (!isAnulada) {
                IconButton(onClick = onAnular, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.Default.Cancel, "Anular", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(20.dp))
                }
            }
        }
    }
}
