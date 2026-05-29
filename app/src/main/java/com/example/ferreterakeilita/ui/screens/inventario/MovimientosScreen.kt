package com.example.ferreterakeilita.ui.screens.inventario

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
import com.example.ferreterakeilita.data.api.models.MovimientoInventario
import com.example.ferreterakeilita.ui.components.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MovimientosScreen(
    productoId: Int,
    vm: MovimientosViewModel = viewModel(),
    onBack: () -> Unit,
) {
    val state by vm.state.collectAsState()
    LaunchedEffect(Unit) { vm.init(productoId) }

    Scaffold(
        topBar = {
            FkTopBar(
                title   = state.producto?.nombre ?: "Historial",
                onBack  = onBack,
                actions = {
                    IconButton(onClick = { vm.reload(productoId) }) {
                        Icon(Icons.Default.Refresh, "Actualizar")
                    }
                },
            )
        }
    ) { padding ->
        when {
            state.isLoading -> LoadingBox(Modifier.padding(padding))
            state.error != null -> ErrorCard(state.error!!, onRetry = { vm.reload(productoId) }, modifier = Modifier.padding(padding))
            else -> Column(Modifier.padding(padding)) {

                state.producto?.let { p ->
                    Surface(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                        shape    = RoundedCornerShape(12.dp),
                        color    = MaterialTheme.colorScheme.primaryContainer,
                    ) {
                        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Inventory, null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(8.dp))
                            Column(Modifier.weight(1f)) {
                                Text("Stock actual", style = MaterialTheme.typography.labelMedium)
                                Text(
                                    "${p.stockActual} ${p.unidadMedida}",
                                    style      = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color      = MaterialTheme.colorScheme.primary,
                                )
                            }
                            Text(
                                "${state.movimientos.size} movimiento(s)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                        }
                    }
                }

                if (state.movimientos.isEmpty()) {
                    EmptyState(
                        icon     = Icons.Default.History,
                        title    = "Sin movimientos",
                        subtitle = "No hay movimientos registrados para este producto",
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    LazyColumn(
                        contentPadding      = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(state.movimientos, key = { it.id }) { mov ->
                            MovimientoCard(mov = mov, unidad = state.producto?.unidadMedida ?: "")
                        }
                        item { Spacer(Modifier.height(16.dp)) }
                    }
                }
            }
        }
    }
}

@Composable
private fun MovimientoCard(mov: MovimientoInventario, unidad: String) {
    val (icon, containerColor, contentColor, tipoLabel) = when (mov.tipo) {
        "entrada" -> Quadruple(
            Icons.Default.AddCircle,
            MaterialTheme.colorScheme.tertiaryContainer,
            MaterialTheme.colorScheme.tertiary,
            "Entrada",
        )
        "salida"  -> Quadruple(
            Icons.Default.RemoveCircle,
            MaterialTheme.colorScheme.errorContainer,
            MaterialTheme.colorScheme.error,
            "Salida",
        )
        else      -> Quadruple(
            Icons.Default.SwapVert,
            MaterialTheme.colorScheme.secondaryContainer,
            MaterialTheme.colorScheme.secondary,
            "Ajuste",
        )
    }

    Card(
        modifier  = Modifier.fillMaxWidth(),
        shape     = RoundedCornerShape(14.dp),
        elevation = CardDefaults.cardElevation(1.dp),
    ) {
        Row(
            modifier          = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                modifier = Modifier.size(44.dp),
                shape    = RoundedCornerShape(12.dp),
                color    = containerColor,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, null, tint = contentColor, modifier = Modifier.size(24.dp))
                }
            }

            Spacer(Modifier.width(12.dp))

            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(
                    modifier              = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment     = Alignment.CenterVertically,
                ) {
                    StatusChip(tipoLabel, contentColor)
                    Text(
                        mov.fecha.toDisplayDate(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                Spacer(Modifier.height(4.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                    val signo = when {
                        mov.tipo == "entrada"          -> "+"
                        mov.tipo == "salida"           -> "-"
                        mov.stockDespues >= mov.stockAntes -> "+"
                        else                           -> "-"
                    }
                    Text(
                        "$signo${mov.cantidad}",
                        style      = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color      = contentColor,
                    )
                    Text(
                        unidad,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment     = Alignment.CenterVertically,
                ) {
                    Text(
                        "${mov.stockAntes}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Icon(Icons.Default.ArrowForward, null, modifier = Modifier.size(12.dp), tint = MaterialTheme.colorScheme.outline)
                    Text(
                        "${mov.stockDespues}",
                        style      = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color      = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        "• ${mov.motivo.replace('_', ' ')}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                mov.notas?.let {
                    Text(
                        it,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

private data class Quadruple<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
