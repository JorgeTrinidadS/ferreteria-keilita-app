package com.example.ferreterakeilita.ui.screens.ventas

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ferreterakeilita.data.api.models.*
import com.example.ferreterakeilita.ui.components.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NuevaVentaScreen(
    vm: NuevaVentaViewModel = viewModel(),
    onBack: () -> Unit,
    onSuccess: () -> Unit,
) {
    val state by vm.state.collectAsState()
    LaunchedEffect(state.success) { if (state.success) onSuccess() }

    var selectedTab by remember { mutableIntStateOf(0) }
    LaunchedEffect(selectedTab) { vm.clearError() }

    Scaffold(
        topBar = { FkTopBar(title = "Nueva venta", onBack = onBack) }
    ) { padding ->
        if (state.isLoading) { LoadingBox(Modifier.padding(padding)); return@Scaffold }

        Column(Modifier.padding(padding)) {
            AnimatedVisibility(
                visible = state.error != null,
                enter   = expandVertically() + fadeIn(),
                exit    = shrinkVertically() + fadeOut(),
            ) {
                Card(
                    colors   = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                    shape    = RoundedCornerShape(0.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(state.error ?: "", Modifier.padding(12.dp), color = MaterialTheme.colorScheme.onErrorContainer)
                }
            }

            TabRow(selectedTabIndex = selectedTab) {
                Tab(
                    selected = selectedTab == 0,
                    onClick  = { selectedTab = 0 },
                    text     = { Text("Productos") },
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick  = { selectedTab = 1 },
                    text     = { Text("Carrito (${state.carrito.size})") },
                )
            }

            when (selectedTab) {
                0 -> ProductosTab(vm = vm, onProductoAdded = { selectedTab = 1 })
                1 -> CarritoTab(vm = vm, state = state)
            }
        }
    }
}

@Composable
private fun ProductosTab(vm: NuevaVentaViewModel, onProductoAdded: () -> Unit) {
    val state by vm.state.collectAsState()

    Column(Modifier.fillMaxSize()) {
        OutlinedTextField(
            value         = state.query,
            onValueChange = vm::search,
            placeholder   = { Text("Buscar producto...") },
            leadingIcon   = { Icon(Icons.Default.Search, null) },
            trailingIcon  = {
                if (state.query.isNotBlank())
                    IconButton(onClick = { vm.search("") }) { Icon(Icons.Default.Clear, null) }
            },
            modifier   = Modifier.fillMaxWidth().padding(16.dp),
            shape      = RoundedCornerShape(12.dp),
            singleLine = true,
        )

        val filtrados = vm.productosFiltrados
        if (filtrados.isEmpty()) {
            EmptyState(
                icon     = Icons.Default.Inventory,
                title    = "Sin resultados",
                subtitle = "No hay productos que coincidan",
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            LazyColumn(
                contentPadding      = PaddingValues(start = 16.dp, end = 16.dp, bottom = 80.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(filtrados, key = { it.id }) { producto ->
                    ProductoVentaCard(
                        producto  = producto,
                        enCarrito = state.carrito.any { it.producto.id == producto.id },
                        onAdd     = { vm.addToCarrito(producto); onProductoAdded() },
                    )
                }
            }
        }
    }
}

@Composable
private fun ProductoVentaCard(producto: Producto, enCarrito: Boolean, onAdd: () -> Unit) {
    val sinStock = producto.stockActual <= 0
    Card(
        modifier  = Modifier.fillMaxWidth(),
        shape     = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(1.dp),
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(producto.nombre, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(
                    producto.precioVenta.formatMoney(),
                    style      = MaterialTheme.typography.bodyMedium,
                    color      = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Medium,
                )
                Text(
                    "Stock: ${producto.stockActual} ${producto.unidadMedida}",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (sinStock) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Button(
                onClick  = onAdd,
                shape    = RoundedCornerShape(8.dp),
                enabled  = !sinStock,
            ) {
                Icon(Icons.Default.Add, null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(if (enCarrito) "Más" else "Añadir")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CarritoTab(vm: NuevaVentaViewModel, state: NuevaVentaState) {
    var showClienteMenu by remember { mutableStateOf(false) }
    var showMetodoMenu  by remember { mutableStateOf(false) }
    val metodos = listOf("efectivo", "tarjeta", "transferencia", "credito")

    if (state.carrito.isEmpty()) {
        EmptyState(
            icon     = Icons.Default.ShoppingCart,
            title    = "Carrito vacío",
            subtitle = "Agrega productos desde la pestaña Productos",
            modifier = Modifier.fillMaxSize(),
        )
        return
    }

    LazyColumn(
        contentPadding      = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(state.carrito, key = { it.producto.id }) { item ->
            CarritoItemCard(
                item       = item,
                onRemove   = { vm.removeFromCarrito(item.producto.id) },
                onCantidad = { vm.updateCantidad(item.producto.id, it) },
            )
        }

        item { HorizontalDivider() }

        item {
            ExposedDropdownMenuBox(expanded = showMetodoMenu, onExpandedChange = { showMetodoMenu = it }) {
                OutlinedTextField(
                    value         = state.metodoPago.replaceFirstChar { it.uppercase() },
                    onValueChange = {},
                    readOnly      = true,
                    label         = { Text("Método de pago") },
                    trailingIcon  = { ExposedDropdownMenuDefaults.TrailingIcon(showMetodoMenu) },
                    modifier      = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth(),
                    shape         = RoundedCornerShape(12.dp),
                )
                ExposedDropdownMenu(expanded = showMetodoMenu, onDismissRequest = { showMetodoMenu = false }) {
                    metodos.forEach { m ->
                        DropdownMenuItem(
                            text    = { Text(m.replaceFirstChar { it.uppercase() }) },
                            onClick = { vm.setMetodoPago(m); showMetodoMenu = false },
                        )
                    }
                }
            }
        }

        item {
            ExposedDropdownMenuBox(expanded = showClienteMenu, onExpandedChange = { showClienteMenu = it }) {
                OutlinedTextField(
                    value         = state.clientes.find { it.id == state.clienteId }?.nombre ?: "CF (Consumidor Final)",
                    onValueChange = {},
                    readOnly      = true,
                    label         = { Text(if (state.metodoPago == "credito") "Cliente *" else "Cliente") },
                    trailingIcon  = { ExposedDropdownMenuDefaults.TrailingIcon(showClienteMenu) },
                    modifier      = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth(),
                    shape         = RoundedCornerShape(12.dp),
                )
                ExposedDropdownMenu(expanded = showClienteMenu, onDismissRequest = { showClienteMenu = false }) {
                    DropdownMenuItem(text = { Text("CF (Consumidor Final)") }, onClick = { vm.setCliente(null); showClienteMenu = false })
                    state.clientes.forEach { c ->
                        DropdownMenuItem(text = { Text(c.nombre) }, onClick = { vm.setCliente(c.id); showClienteMenu = false })
                    }
                }
            }
        }

        item {
            Card(
                shape  = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Subtotal", style = MaterialTheme.typography.bodyMedium)
                        Text(state.carrito.sumOf { it.subtotal }.formatMoney(), style = MaterialTheme.typography.bodyMedium)
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("TOTAL", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            state.total.formatMoney(),
                            style      = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color      = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }
        }

        item {
            if (state.isSaving) LinearProgressIndicator(Modifier.fillMaxWidth().padding(bottom = 8.dp))
            Button(
                onClick  = { vm.submit() },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape    = RoundedCornerShape(12.dp),
                enabled  = !state.isSaving,
            ) {
                Icon(Icons.Default.CheckCircle, null)
                Spacer(Modifier.width(8.dp))
                Text("Registrar venta · ${state.total.formatMoney()}", style = MaterialTheme.typography.titleSmall)
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun CarritoItemCard(item: ItemCarrito, onRemove: () -> Unit, onCantidad: (Double) -> Unit) {
    var cantidadStr by remember(item.cantidad) { mutableStateOf(item.cantidad.toBigDecimal().stripTrailingZeros().toPlainString()) }

    Card(
        modifier  = Modifier.fillMaxWidth(),
        shape     = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(1.dp),
    ) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    item.producto.nombre,
                    style      = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    modifier   = Modifier.weight(1f),
                )
                IconButton(onClick = onRemove, modifier = Modifier.size(28.dp)) {
                    Icon(Icons.Default.Delete, "Eliminar", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IconButton(
                    onClick  = { onCantidad(item.cantidad - 1) },
                    modifier = Modifier.size(32.dp),
                ) { Icon(Icons.Default.Remove, null, modifier = Modifier.size(16.dp)) }

                OutlinedTextField(
                    value         = cantidadStr,
                    onValueChange = {
                        cantidadStr = it
                        it.toDoubleOrNull()?.let { v -> if (v > 0) onCantidad(v) }
                    },
                    modifier        = Modifier.width(80.dp),
                    singleLine      = true,
                    shape           = RoundedCornerShape(8.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                )

                IconButton(
                    onClick  = { onCantidad(item.cantidad + 1) },
                    modifier = Modifier.size(32.dp),
                ) { Icon(Icons.Default.Add, null, modifier = Modifier.size(16.dp)) }

                Spacer(Modifier.weight(1f))

                Text(
                    item.subtotal.formatMoney(),
                    style      = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color      = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}
