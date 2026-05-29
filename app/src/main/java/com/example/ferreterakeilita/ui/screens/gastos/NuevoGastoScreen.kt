package com.example.ferreterakeilita.ui.screens.gastos

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ferreterakeilita.ui.components.FkTopBar
import com.example.ferreterakeilita.ui.components.LoadingBox
import com.example.ferreterakeilita.ui.screens.inventario.FkField

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NuevoGastoScreen(
    vm: NuevoGastoViewModel = viewModel(),
    onBack: () -> Unit,
    onSuccess: () -> Unit,
) {
    val state by vm.state.collectAsState()
    LaunchedEffect(state.success) { if (state.success) onSuccess() }

    var descripcion by remember { mutableStateOf("") }
    var categoriaId by remember { mutableStateOf<Int?>(null) }
    var monto       by remember { mutableStateOf("") }
    var metodoPago  by remember { mutableStateOf("efectivo") }
    var notas       by remember { mutableStateOf("") }
    var showCatMenu by remember { mutableStateOf(false) }
    var showMetMenu by remember { mutableStateOf(false) }
    val metodos = listOf("efectivo", "tarjeta", "transferencia", "cheque")

    Scaffold(
        topBar = { FkTopBar(title = "Nuevo gasto", onBack = onBack) }
    ) { padding ->
        if (state.isLoading) { LoadingBox(Modifier.padding(padding)); return@Scaffold }

        Column(
            modifier = Modifier
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            state.error?.let {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                    shape  = RoundedCornerShape(8.dp),
                ) {
                    Text(it, Modifier.padding(12.dp), color = MaterialTheme.colorScheme.onErrorContainer)
                }
            }

            val montoVal = monto.toDoubleOrNull()
            val montoError = when {
                monto.isNotBlank() && montoVal == null -> "Ingrese un número válido"
                montoVal != null && montoVal <= 0 -> "El monto debe ser mayor que 0"
                else -> null
            }
            val canSave = descripcion.isNotBlank() && categoriaId != null && montoVal != null && montoVal > 0

            FkField("Descripción *", descripcion, { descripcion = it }, singleLine = true)

            OutlinedTextField(
                value           = monto,
                onValueChange   = { monto = it },
                label           = { Text("Monto *") },
                modifier        = Modifier.fillMaxWidth(),
                singleLine      = true,
                shape           = RoundedCornerShape(12.dp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                isError         = montoError != null,
                supportingText  = montoError?.let { { Text(it) } },
            )

            ExposedDropdownMenuBox(expanded = showCatMenu, onExpandedChange = { showCatMenu = it }) {
                OutlinedTextField(
                    value         = state.categorias.find { it.id == categoriaId }?.nombre ?: "Seleccionar categoría",
                    onValueChange = {},
                    readOnly      = true,
                    label         = { Text("Categoría *") },
                    trailingIcon  = { ExposedDropdownMenuDefaults.TrailingIcon(showCatMenu) },
                    modifier      = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth(),
                    shape         = RoundedCornerShape(12.dp),
                )
                ExposedDropdownMenu(expanded = showCatMenu, onDismissRequest = { showCatMenu = false }) {
                    state.categorias.forEach { cat ->
                        DropdownMenuItem(
                            text    = { Text(cat.nombre) },
                            onClick = { categoriaId = cat.id; showCatMenu = false },
                        )
                    }
                }
            }

            ExposedDropdownMenuBox(expanded = showMetMenu, onExpandedChange = { showMetMenu = it }) {
                OutlinedTextField(
                    value         = metodoPago.replaceFirstChar { it.uppercase() },
                    onValueChange = {},
                    readOnly      = true,
                    label         = { Text("Método de pago") },
                    trailingIcon  = { ExposedDropdownMenuDefaults.TrailingIcon(showMetMenu) },
                    modifier      = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth(),
                    shape         = RoundedCornerShape(12.dp),
                )
                ExposedDropdownMenu(expanded = showMetMenu, onDismissRequest = { showMetMenu = false }) {
                    metodos.forEach { m ->
                        DropdownMenuItem(
                            text    = { Text(m.replaceFirstChar { it.uppercase() }) },
                            onClick = { metodoPago = m; showMetMenu = false },
                        )
                    }
                }
            }

            FkField("Notas (opcional)", notas, { notas = it }, singleLine = false, minLines = 2)

            if (state.isSaving) LinearProgressIndicator(Modifier.fillMaxWidth())

            Button(
                onClick  = { vm.save(descripcion, categoriaId, montoVal ?: 0.0, metodoPago, notas) },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape    = RoundedCornerShape(12.dp),
                enabled  = !state.isSaving && canSave,
            ) {
                Text("Registrar gasto")
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}
