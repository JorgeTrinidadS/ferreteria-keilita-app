package com.example.ferreterakeilita.ui.screens.inventario

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.RemoveCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ferreterakeilita.ui.components.FkTopBar
import com.example.ferreterakeilita.ui.components.LoadingBox
import com.example.ferreterakeilita.ui.components.formatMoney

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SalidaStockScreen(
    productoId: Int,
    vm: SalidaStockViewModel = viewModel(),
    onBack: () -> Unit,
) {
    val state by vm.state.collectAsState()
    LaunchedEffect(Unit) { vm.init(productoId) }
    LaunchedEffect(state.success) { if (state.success) onBack() }

    var cantidad  by remember { mutableStateOf("") }
    var motivo    by remember { mutableStateOf("merma") }
    var notas     by remember { mutableStateOf("") }
    var showMenu  by remember { mutableStateOf(false) }

    val motivos = listOf(
        "merma"               to "Merma / vencimiento",
        "daño"                to "Producto dañado",
        "robo"                to "Robo / pérdida",
        "devolucion_proveedor" to "Devolución a proveedor",
        "ajuste_manual"       to "Ajuste manual",
        "venta_manual"        to "Venta manual",
    )

    Scaffold(
        topBar = { FkTopBar(title = "Salida de stock", onBack = onBack) }
    ) { padding ->
        if (state.isLoading) { LoadingBox(Modifier.padding(padding)); return@Scaffold }

        Column(
            modifier            = Modifier.padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            state.producto?.let { p ->
                Card(
                    shape  = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                ) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.RemoveCircle, null,
                            tint     = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(36.dp),
                        )
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(p.nombre, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(
                                "Stock actual: ${p.stockActual} ${p.unidadMedida}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                            )
                            Text(
                                "Precio venta: ${p.precioVenta.formatMoney()}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                            )
                        }
                    }
                }
            }

            state.error?.let {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                    shape  = RoundedCornerShape(8.dp),
                ) {
                    Text(it, Modifier.padding(12.dp), color = MaterialTheme.colorScheme.onErrorContainer)
                }
            }

            val stockActual = state.producto?.stockActual ?: 0.0
            val cantidadVal = cantidad.toDoubleOrNull()
            val cantidadError = when {
                cantidad.isNotBlank() && cantidadVal == null -> "Ingrese un número válido"
                cantidadVal != null && cantidadVal <= 0      -> "La cantidad debe ser mayor que 0"
                cantidadVal != null && cantidadVal > stockActual ->
                    "Excede el stock disponible (${stockActual} ${state.producto?.unidadMedida ?: ""})"
                else -> null
            }

            OutlinedTextField(
                value           = cantidad,
                onValueChange   = { cantidad = it },
                label           = { Text("Cantidad a retirar *") },
                modifier        = Modifier.fillMaxWidth(),
                shape           = RoundedCornerShape(12.dp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine      = true,
                isError         = cantidadError != null,
                supportingText  = cantidadError?.let { { Text(it) } },
            )

            ExposedDropdownMenuBox(expanded = showMenu, onExpandedChange = { showMenu = it }) {
                OutlinedTextField(
                    value         = motivos.find { it.first == motivo }?.second ?: motivo,
                    onValueChange = {},
                    readOnly      = true,
                    label         = { Text("Motivo de salida") },
                    trailingIcon  = { ExposedDropdownMenuDefaults.TrailingIcon(showMenu) },
                    modifier      = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth(),
                    shape         = RoundedCornerShape(12.dp),
                )
                ExposedDropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                    motivos.forEach { (valor, label) ->
                        DropdownMenuItem(
                            text    = { Text(label) },
                            onClick = { motivo = valor; showMenu = false },
                        )
                    }
                }
            }

            OutlinedTextField(
                value         = notas,
                onValueChange = { notas = it },
                label         = { Text("Notas (opcional)") },
                modifier      = Modifier.fillMaxWidth(),
                shape         = RoundedCornerShape(12.dp),
                minLines      = 2,
            )

            if (state.isSaving) LinearProgressIndicator(Modifier.fillMaxWidth())

            Button(
                onClick  = { vm.registrar(productoId, cantidadVal ?: 0.0, motivo, notas) },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape    = RoundedCornerShape(12.dp),
                enabled  = !state.isSaving && cantidadVal != null && cantidadVal > 0 && cantidadError == null,
                colors   = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
            ) {
                Text("Registrar salida")
            }
        }
    }
}
