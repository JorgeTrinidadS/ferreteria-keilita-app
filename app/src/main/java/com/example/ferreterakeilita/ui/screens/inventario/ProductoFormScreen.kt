package com.example.ferreterakeilita.ui.screens.inventario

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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductoFormScreen(
    productoId: Int?,
    vm: ProductoFormViewModel = viewModel(),
    onBack: () -> Unit,
) {
    val state by vm.state.collectAsState()

    LaunchedEffect(Unit) { vm.init(productoId) }
    LaunchedEffect(state.success) { if (state.success) onBack() }

    var nombre       by remember { mutableStateOf("") }
    var codigo       by remember { mutableStateOf("") }
    var descripcion  by remember { mutableStateOf("") }
    var categoriaId  by remember { mutableStateOf<Int?>(null) }
    var precioCompra by remember { mutableStateOf("0") }
    var precioVenta  by remember { mutableStateOf("") }
    var stockActual  by remember { mutableStateOf("0") }
    var stockMinimo  by remember { mutableStateOf("0") }
    var unidad       by remember { mutableStateOf("unidad") }
    var showCatMenu  by remember { mutableStateOf(false) }

    LaunchedEffect(state.producto) {
        state.producto?.let { p ->
            nombre      = p.nombre
            codigo      = p.codigo ?: ""
            descripcion = p.descripcion ?: ""
            categoriaId = p.categoriaId
            precioCompra = p.precioCompra.toString()
            precioVenta  = p.precioVenta.toString()
            stockActual  = p.stockActual.toString()
            stockMinimo  = p.stockMinimo.toString()
            unidad       = p.unidadMedida
        }
    }

    Scaffold(
        topBar = {
            FkTopBar(
                title  = if (productoId == null) "Nuevo producto" else "Editar producto",
                onBack = onBack,
            )
        }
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
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer), shape = RoundedCornerShape(8.dp)) {
                    Text(it, Modifier.padding(12.dp), color = MaterialTheme.colorScheme.onErrorContainer)
                }
            }

            val precioVentaVal = precioVenta.toDoubleOrNull()
            val precioError = when {
                precioVenta.isNotBlank() && precioVentaVal == null -> "Ingrese un número válido"
                precioVentaVal != null && precioVentaVal <= 0 -> "El precio debe ser mayor que 0"
                else -> null
            }
            val canSave = nombre.isNotBlank() && precioError == null && precioVentaVal != null && precioVentaVal > 0

            SectionTitle("Información básica")

            FkField(
                label         = "Nombre del producto *",
                value         = nombre,
                onValueChange = { nombre = it },
                singleLine    = true,
                isError       = nombre.isEmpty() && precioVenta.isNotBlank(),
                supportingText = if (nombre.isEmpty() && precioVenta.isNotBlank()) ({ Text("El nombre es requerido") }) else null,
            )
            FkField("Código / Código de barras", codigo, { codigo = it }, singleLine = true)
            FkField("Descripción", descripcion, { descripcion = it }, singleLine = false, minLines = 2)

            ExposedDropdownMenuBox(expanded = showCatMenu, onExpandedChange = { showCatMenu = it }) {
                OutlinedTextField(
                    value         = state.categorias.find { it.id == categoriaId }?.nombre ?: "Sin categoría",
                    onValueChange = {},
                    readOnly      = true,
                    label         = { Text("Categoría") },
                    trailingIcon  = { ExposedDropdownMenuDefaults.TrailingIcon(showCatMenu) },
                    modifier      = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth(),
                    shape         = RoundedCornerShape(12.dp),
                )
                ExposedDropdownMenu(expanded = showCatMenu, onDismissRequest = { showCatMenu = false }) {
                    DropdownMenuItem(text = { Text("Sin categoría") }, onClick = { categoriaId = null; showCatMenu = false })
                    state.categorias.forEach { cat ->
                        DropdownMenuItem(text = { Text(cat.nombre) }, onClick = { categoriaId = cat.id; showCatMenu = false })
                    }
                }
            }

            HorizontalDivider()
            SectionTitle("Precios")

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                FkField("Precio compra", precioCompra, { precioCompra = it }, Modifier.weight(1f), keyboard = KeyboardType.Decimal)
                FkField(
                    label         = "Precio venta *",
                    value         = precioVenta,
                    onValueChange = { precioVenta = it },
                    modifier      = Modifier.weight(1f),
                    keyboard      = KeyboardType.Decimal,
                    isError       = precioError != null,
                    supportingText = precioError?.let { { Text(it) } },
                )
            }

            HorizontalDivider()
            SectionTitle("Inventario")

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                if (productoId == null) {
                    FkField("Stock inicial", stockActual, { stockActual = it }, Modifier.weight(1f), keyboard = KeyboardType.Decimal)
                }
                FkField("Stock mínimo", stockMinimo, { stockMinimo = it }, Modifier.weight(1f), keyboard = KeyboardType.Decimal)
            }

            var showUnitMenu by remember { mutableStateOf(false) }
            val unidades = listOf("unidad", "metro", "litro", "kg", "libra", "caja", "bolsa", "rollo", "par")
            ExposedDropdownMenuBox(expanded = showUnitMenu, onExpandedChange = { showUnitMenu = it }) {
                OutlinedTextField(
                    value         = unidad,
                    onValueChange = {},
                    readOnly      = true,
                    label         = { Text("Unidad de medida") },
                    trailingIcon  = { ExposedDropdownMenuDefaults.TrailingIcon(showUnitMenu) },
                    modifier      = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth(),
                    shape         = RoundedCornerShape(12.dp),
                )
                ExposedDropdownMenu(expanded = showUnitMenu, onDismissRequest = { showUnitMenu = false }) {
                    unidades.forEach { u ->
                        DropdownMenuItem(text = { Text(u) }, onClick = { unidad = u; showUnitMenu = false })
                    }
                }
            }

            if (state.isSaving) {
                LinearProgressIndicator(Modifier.fillMaxWidth())
            }

            Button(
                onClick  = {
                    vm.save(nombre, codigo, descripcion, categoriaId,
                        precioCompra.toDoubleOrNull() ?: 0.0,
                        precioVentaVal ?: 0.0,
                        stockActual.toDoubleOrNull() ?: 0.0,
                        stockMinimo.toDoubleOrNull() ?: 0.0,
                        unidad, productoId)
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape    = RoundedCornerShape(12.dp),
                enabled  = !state.isSaving && canSave,
            ) {
                Text(if (productoId == null) "Crear producto" else "Guardar cambios")
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(text, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
}

@Composable
fun FkField(
    label: String, value: String, onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier.fillMaxWidth(),
    singleLine: Boolean = true,
    minLines: Int = 1,
    keyboard: KeyboardType = KeyboardType.Text,
    isError: Boolean = false,
    supportingText: (@Composable () -> Unit)? = null,
) {
    OutlinedTextField(
        value          = value,
        onValueChange  = onValueChange,
        label          = { Text(label) },
        singleLine     = singleLine,
        minLines       = minLines,
        modifier       = modifier,
        shape          = RoundedCornerShape(12.dp),
        keyboardOptions = KeyboardOptions(keyboardType = keyboard),
        isError        = isError,
        supportingText = supportingText,
    )
}
