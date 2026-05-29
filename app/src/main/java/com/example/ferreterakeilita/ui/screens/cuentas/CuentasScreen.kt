package com.example.ferreterakeilita.ui.screens.cuentas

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
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ferreterakeilita.data.api.models.CuentaCobrar
import com.example.ferreterakeilita.ui.components.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CuentasScreen(vm: CuentasViewModel = viewModel()) {
    val state by vm.state.collectAsState()
    var pagoTarget by remember { mutableStateOf<CuentaCobrar?>(null) }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) vm.load()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    pagoTarget?.let { cuenta ->
        PagoDialog(
            cuenta    = cuenta,
            isSaving  = state.pagoEnCurso,
            onDismiss = { pagoTarget = null },
            onConfirm = { monto, metodo, notas ->
                vm.registrarPago(cuenta.id, monto, metodo, notas)
                pagoTarget = null
            },
        )
    }

    Scaffold(
        topBar = {
            FkTopBar(
                title   = "Cuentas por cobrar",
                actions = { IconButton(onClick = { vm.load() }) { Icon(Icons.Default.Refresh, "Actualizar") } },
            )
        }
    ) { padding ->
        Column(Modifier.padding(padding)) {
            val filtros = listOf(
                "pendiente" to "Pendiente",
                "parcial"   to "Parcial",
                "pagado"    to "Pagado",
                null        to "Todas",
            )
            val tabIndex = filtros.indexOfFirst { it.first == state.filtroEstado }.takeIf { it >= 0 } ?: 0

            ScrollableTabRow(selectedTabIndex = tabIndex, edgePadding = 16.dp) {
                filtros.forEach { (valor, label) ->
                    Tab(
                        selected = state.filtroEstado == valor,
                        onClick  = { vm.setFiltro(valor) },
                        text     = { Text(label) },
                    )
                }
            }

            val totalPendiente = state.cuentas.sumOf { it.saldoPendiente }
            if (totalPendiente > 0) {
                Surface(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                    shape    = RoundedCornerShape(12.dp),
                    color    = MaterialTheme.colorScheme.tertiaryContainer,
                ) {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.AccountBalance, null, tint = MaterialTheme.colorScheme.tertiary)
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text("Saldo pendiente total", style = MaterialTheme.typography.labelMedium)
                            Text(
                                totalPendiente.formatMoney(),
                                style      = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color      = MaterialTheme.colorScheme.tertiary,
                            )
                        }
                    }
                }
            }

            when {
                state.isLoading -> LoadingBox()
                state.error != null -> ErrorCard(state.error!!, onRetry = { vm.load() })
                state.cuentas.isEmpty() -> EmptyState(
                    icon     = Icons.Default.CheckCircle,
                    title    = "Sin cuentas",
                    subtitle = "No hay cuentas en este estado",
                    modifier = Modifier.fillMaxSize(),
                )
                else -> LazyColumn(
                    contentPadding      = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(state.cuentas, key = { it.id }) { cuenta ->
                        CuentaCard(cuenta = cuenta, onPagar = { pagoTarget = cuenta })
                    }
                    item { Spacer(Modifier.height(16.dp)) }
                }
            }
        }
    }
}

@Composable
private fun CuentaCard(cuenta: CuentaCobrar, onPagar: () -> Unit) {
    val isPagada = cuenta.estado == "pagado"
    val progress = if (cuenta.montoTotal > 0) (cuenta.montoPagado / cuenta.montoTotal).toFloat().coerceIn(0f, 1f) else 0f
    val estadoColor = when (cuenta.estado) {
        "pagado"  -> MaterialTheme.colorScheme.tertiary
        "parcial" -> MaterialTheme.colorScheme.secondary
        else      -> MaterialTheme.colorScheme.error
    }

    Card(
        modifier  = Modifier.fillMaxWidth(),
        shape     = RoundedCornerShape(14.dp),
        elevation = CardDefaults.cardElevation(2.dp),
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(cuenta.descripcion, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    Text(
                        "Vence: ${cuenta.fechaVencimiento?.toDisplayDate() ?: "Sin fecha"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                StatusChip(cuenta.estado.replaceFirstChar { it.uppercase() }, estadoColor)
            }

            LinearProgressIndicator(
                progress   = { progress },
                modifier   = Modifier.fillMaxWidth(),
                color      = estadoColor,
                trackColor = estadoColor.copy(alpha = 0.12f),
            )

            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment     = Alignment.CenterVertically,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        "Total: ${cuenta.montoTotal.formatMoney()}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        "Pagado: ${cuenta.montoPagado.formatMoney()}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.tertiary,
                    )
                    Text(
                        "Pendiente: ${cuenta.saldoPendiente.formatMoney()}",
                        style      = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color      = if (isPagada) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.error,
                    )
                }
                if (!isPagada) {
                    Button(onClick = onPagar, shape = RoundedCornerShape(8.dp)) {
                        Icon(Icons.Default.Payment, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Pagar")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PagoDialog(
    cuenta: CuentaCobrar,
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (Double, String, String) -> Unit,
) {
    var monto      by remember { mutableStateOf(cuenta.saldoPendiente.toBigDecimal().stripTrailingZeros().toPlainString()) }
    var metodoPago by remember { mutableStateOf("efectivo") }
    var notas      by remember { mutableStateOf("") }
    var showMenu   by remember { mutableStateOf(false) }
    val metodos    = listOf("efectivo", "tarjeta", "transferencia")

    val montoVal = monto.toDoubleOrNull()
    val montoError = when {
        monto.isNotBlank() && montoVal == null -> "Ingrese un número válido"
        montoVal != null && montoVal <= 0 -> "El monto debe ser mayor que 0"
        montoVal != null && montoVal > cuenta.saldoPendiente -> "Excede el saldo pendiente (${cuenta.saldoPendiente.formatMoney()})"
        else -> null
    }
    val canConfirm = !isSaving && montoError == null && montoVal != null && montoVal > 0

    AlertDialog(
        onDismissRequest = onDismiss,
        title  = { Text("Registrar pago") },
        text   = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    "Saldo pendiente: ${cuenta.saldoPendiente.formatMoney()}",
                    style = MaterialTheme.typography.bodyMedium,
                )
                OutlinedTextField(
                    value           = monto,
                    onValueChange   = { monto = it },
                    label           = { Text("Monto *") },
                    modifier        = Modifier.fillMaxWidth(),
                    singleLine      = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape           = RoundedCornerShape(8.dp),
                    isError         = montoError != null,
                    supportingText  = montoError?.let { { Text(it) } },
                )
                ExposedDropdownMenuBox(expanded = showMenu, onExpandedChange = { showMenu = it }) {
                    OutlinedTextField(
                        value         = metodoPago.replaceFirstChar { it.uppercase() },
                        onValueChange = {},
                        readOnly      = true,
                        label         = { Text("Método de pago") },
                        trailingIcon  = { ExposedDropdownMenuDefaults.TrailingIcon(showMenu) },
                        modifier      = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth(),
                        shape         = RoundedCornerShape(8.dp),
                    )
                    ExposedDropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                        metodos.forEach { m ->
                            DropdownMenuItem(
                                text    = { Text(m.replaceFirstChar { it.uppercase() }) },
                                onClick = { metodoPago = m; showMenu = false },
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value         = notas,
                    onValueChange = { notas = it },
                    label         = { Text("Notas (opcional)") },
                    modifier      = Modifier.fillMaxWidth(),
                    shape         = RoundedCornerShape(8.dp),
                )
            }
        },
        confirmButton = {
            Button(
                onClick  = { if (canConfirm) onConfirm(montoVal!!, metodoPago, notas) },
                enabled  = canConfirm,
            ) { Text("Registrar") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        },
    )
}
