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
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ferreterakeilita.data.api.models.Producto
import com.example.ferreterakeilita.ui.components.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InventarioScreen(
    vm: InventarioViewModel = viewModel(),
    onAddProducto:    () -> Unit,
    onEditProducto:   (Int) -> Unit,
    onEntradaStock:   (Int) -> Unit,
    onSalidaStock:    (Int) -> Unit,
    onVerMovimientos: (Int) -> Unit,
) {
    val state by vm.state.collectAsState()

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) vm.load()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Scaffold(
        topBar = {
            FkTopBar(
                title   = "Inventario",
                actions = { IconButton(onClick = { vm.load() }) { Icon(Icons.Default.Refresh, "Actualizar") } },
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick           = onAddProducto,
                icon              = { Icon(Icons.Default.Add, null) },
                text              = { Text("Nuevo producto") },
            )
        },
    ) { padding ->
        Column(Modifier.padding(padding)) {
            OutlinedTextField(
                value         = state.query,
                onValueChange = vm::search,
                placeholder   = { Text("Buscar por nombre o código...") },
                leadingIcon   = { Icon(Icons.Default.Search, null) },
                trailingIcon  = {
                    if (state.query.isNotBlank())
                        IconButton(onClick = { vm.search("") }) { Icon(Icons.Default.Clear, null) }
                },
                modifier  = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                shape     = RoundedCornerShape(12.dp),
                singleLine = true,
            )

            Row(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
                FilterChip(
                    selected = state.soloStockBajo,
                    onClick  = { vm.toggleStockBajo(); vm.load() },
                    label    = { Text("Stock bajo") },
                    leadingIcon = { Icon(Icons.Default.Warning, null, Modifier.size(16.dp)) },
                )
            }

            when {
                state.isLoading -> LoadingBox()
                state.error != null -> ErrorCard(state.error!!, onRetry = { vm.load() })
                vm.productosFiltrados.isEmpty() -> EmptyState(
                    icon     = Icons.Default.Inventory,
                    title    = "Sin productos",
                    subtitle = if (state.query.isNotBlank()) "No hay resultados para \"${state.query}\"" else "Agrega tu primer producto",
                    modifier = Modifier.fillMaxSize(),
                )
                else -> LazyColumn(
                    contentPadding      = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    item {
                        Text(
                            "${vm.productosFiltrados.size} productos",
                            style    = MaterialTheme.typography.labelMedium,
                            color    = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 4.dp),
                        )
                    }
                    items(vm.productosFiltrados, key = { it.id }) { producto ->
                        ProductoCard(
                            producto         = producto,
                            onEdit           = { onEditProducto(producto.id) },
                            onEntradaStock   = { onEntradaStock(producto.id) },
                            onSalidaStock    = { onSalidaStock(producto.id) },
                            onVerMovimientos = { onVerMovimientos(producto.id) },
                        )
                    }
                    item { Spacer(Modifier.height(80.dp)) }
                }
            }
        }
    }
}

@Composable
private fun ProductoCard(
    producto:         Producto,
    onEdit:           () -> Unit,
    onEntradaStock:   () -> Unit,
    onSalidaStock:    () -> Unit,
    onVerMovimientos: () -> Unit,
) {
    val stockBajo = producto.stockMinimo > 0 && producto.stockActual <= producto.stockMinimo
    val stockColor = when {
        stockBajo                     -> MaterialTheme.colorScheme.error
        producto.stockActual <= producto.stockMinimo * 1.5 -> MaterialTheme.colorScheme.secondary
        else                          -> MaterialTheme.colorScheme.tertiary
    }

    Card(
        modifier  = Modifier.fillMaxWidth(),
        shape     = RoundedCornerShape(14.dp),
        elevation = CardDefaults.cardElevation(2.dp),
        onClick   = onEdit,
    ) {
        Row(
            modifier          = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                modifier = Modifier.size(44.dp),
                shape    = RoundedCornerShape(12.dp),
                color    = stockColor.copy(alpha = 0.12f),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Inventory, null, tint = stockColor, modifier = Modifier.size(24.dp))
                }
            }

            Spacer(Modifier.width(12.dp))

            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(producto.nombre, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                    if (stockBajo) StatusChip("Stock bajo", MaterialTheme.colorScheme.error)
                }
                Spacer(Modifier.height(2.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Precio: ${producto.precioVenta.formatMoney()}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Medium)
                    Text("Stock: ${producto.stockActual} ${producto.unidadMedida}", style = MaterialTheme.typography.bodySmall, color = stockColor)
                }
                if (producto.codigo != null) {
                    Text("Código: ${producto.codigo}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                IconButton(onClick = onEntradaStock, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Default.AddCircle, "Entrada stock", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                }
                IconButton(onClick = onSalidaStock, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Default.RemoveCircle, "Salida stock", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(20.dp))
                }
                IconButton(onClick = onVerMovimientos, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Default.History, "Historial", tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(20.dp))
                }
            }
        }
    }
}
