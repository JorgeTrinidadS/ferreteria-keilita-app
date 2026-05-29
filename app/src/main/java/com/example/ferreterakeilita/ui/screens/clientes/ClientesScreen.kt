package com.example.ferreterakeilita.ui.screens.clientes

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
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
import com.example.ferreterakeilita.data.api.models.Cliente
import com.example.ferreterakeilita.ui.components.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClientesScreen(
    vm: ClientesViewModel = viewModel(),
    onBack: () -> Unit,
) {
    val state      by vm.state.collectAsState()
    var showCrear  by remember { mutableStateOf(false) }
    var editTarget by remember { mutableStateOf<Cliente?>(null) }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) vm.load()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val clientesFiltrados = remember(state.clientes, state.query) {
        if (state.query.isBlank()) state.clientes
        else state.clientes.filter {
            it.nombre.contains(state.query, ignoreCase = true) ||
            it.telefono?.contains(state.query, ignoreCase = true) == true ||
            it.correo?.contains(state.query, ignoreCase = true) == true
        }
    }

    LaunchedEffect(state.successMessage) {
        if (state.successMessage != null) {
            kotlinx.coroutines.delay(2500)
            vm.clearMessages()
        }
    }

    if (showCrear) {
        CrearClienteDialog(
            isSaving  = state.isSaving,
            onDismiss = { showCrear = false; vm.clearMessages() },
            onConfirm = { nombre, tel, correo, dir ->
                vm.crear(nombre, tel, correo, dir) { showCrear = false }
            },
        )
    }

    editTarget?.let { cliente ->
        EditarClienteDialog(
            cliente   = cliente,
            isSaving  = state.isSaving,
            onDismiss = { editTarget = null; vm.clearMessages() },
            onConfirm = { nombre, tel, correo, dir, activo ->
                vm.actualizar(cliente.id, nombre, tel, correo, dir, activo) { editTarget = null }
            },
        )
    }

    Scaffold(
        topBar = {
            FkTopBar(
                title   = "Clientes",
                onBack  = onBack,
                actions = {
                    IconButton(onClick = { vm.load() }) { Icon(Icons.Default.Refresh, "Actualizar") }
                },
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { vm.clearMessages(); showCrear = true },
                icon    = { Icon(Icons.Default.PersonAdd, null) },
                text    = { Text("Nuevo cliente") },
            )
        },
    ) { padding ->
        Column(Modifier.padding(padding)) {

            state.successMessage?.let { msg ->
                Surface(modifier = Modifier.fillMaxWidth(), color = MaterialTheme.colorScheme.tertiaryContainer) {
                    Row(Modifier.padding(horizontal = 16.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CheckCircle, null, tint = MaterialTheme.colorScheme.tertiary)
                        Spacer(Modifier.width(8.dp))
                        Text(msg, color = MaterialTheme.colorScheme.onTertiaryContainer, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }

            state.error?.let { err ->
                Surface(modifier = Modifier.fillMaxWidth(), color = MaterialTheme.colorScheme.errorContainer) {
                    Row(Modifier.padding(horizontal = 16.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Error, null, tint = MaterialTheme.colorScheme.error)
                        Spacer(Modifier.width(8.dp))
                        Text(err, color = MaterialTheme.colorScheme.onErrorContainer, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }

            OutlinedTextField(
                value         = state.query,
                onValueChange = { vm.setQuery(it) },
                placeholder   = { Text("Buscar por nombre, teléfono o correo…") },
                leadingIcon   = { Icon(Icons.Default.Search, null) },
                trailingIcon  = if (state.query.isNotEmpty()) {
                    { IconButton(onClick = { vm.setQuery("") }) { Icon(Icons.Default.Clear, null) } }
                } else null,
                modifier   = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                singleLine = true,
                shape      = RoundedCornerShape(12.dp),
            )

            when {
                state.isLoading -> LoadingBox()
                state.clientes.isEmpty() -> EmptyState(
                    icon     = Icons.Default.Group,
                    title    = "Sin clientes",
                    subtitle = "Agrega el primer cliente",
                    modifier = Modifier.fillMaxSize(),
                )
                clientesFiltrados.isEmpty() -> EmptyState(
                    icon     = Icons.Default.Search,
                    title    = "Sin resultados",
                    subtitle = "No hay clientes que coincidan con \"${state.query}\"",
                    modifier = Modifier.fillMaxSize(),
                )
                else -> LazyColumn(
                    contentPadding      = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    item {
                        Text(
                            "${clientesFiltrados.size} cliente(s)",
                            style    = MaterialTheme.typography.labelMedium,
                            color    = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 4.dp),
                        )
                    }
                    items(clientesFiltrados, key = { it.id }) { cliente ->
                        ClienteCard(cliente = cliente, onEdit = { editTarget = cliente })
                    }
                    item { Spacer(Modifier.height(80.dp)) }
                }
            }
        }
    }
}

// ── Cliente card ──────────────────────────────────────────────────────────────

@Composable
private fun ClienteCard(cliente: Cliente, onEdit: () -> Unit) {
    Card(
        modifier  = Modifier.fillMaxWidth(),
        shape     = RoundedCornerShape(14.dp),
        elevation = CardDefaults.cardElevation(2.dp),
        colors    = CardDefaults.cardColors(
            containerColor = if (cliente.activo)
                MaterialTheme.colorScheme.surface
            else
                MaterialTheme.colorScheme.surfaceVariant,
        ),
    ) {
        Row(
            modifier          = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                modifier = Modifier.size(46.dp),
                shape    = CircleShape,
                color    = MaterialTheme.colorScheme.secondaryContainer,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Person, null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(26.dp))
                }
            }

            Spacer(Modifier.width(12.dp))

            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(cliente.nombre, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                    if (!cliente.activo) StatusChip("Inactivo", MaterialTheme.colorScheme.outline)
                }
                cliente.telefono?.let {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Default.Phone, null, modifier = Modifier.size(13.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                cliente.correo?.let {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Default.Email, null, modifier = Modifier.size(13.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                cliente.direccion?.let {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Default.LocationOn, null, modifier = Modifier.size(13.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            IconButton(onClick = onEdit) {
                Icon(Icons.Default.Edit, "Editar", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
            }
        }
    }
}

// ── Crear cliente dialog ──────────────────────────────────────────────────────

@Composable
private fun CrearClienteDialog(
    isSaving:  Boolean,
    onDismiss: () -> Unit,
    onConfirm: (nombre: String, telefono: String, correo: String, direccion: String) -> Unit,
) {
    var nombre    by remember { mutableStateOf("") }
    var telefono  by remember { mutableStateOf("") }
    var correo    by remember { mutableStateOf("") }
    var direccion by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.PersonAdd, null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(8.dp))
                Text("Nuevo cliente")
            }
        },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = nombre, onValueChange = { nombre = it }, label = { Text("Nombre *") },
                    leadingIcon = { Icon(Icons.Default.Badge, null) }, modifier = Modifier.fillMaxWidth(), singleLine = true, shape = RoundedCornerShape(10.dp))
                OutlinedTextField(value = telefono, onValueChange = { telefono = it }, label = { Text("Teléfono") },
                    leadingIcon = { Icon(Icons.Default.Phone, null) }, modifier = Modifier.fillMaxWidth(), singleLine = true,
                    shape = RoundedCornerShape(10.dp), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone))
                OutlinedTextField(value = correo, onValueChange = { correo = it }, label = { Text("Correo electrónico") },
                    leadingIcon = { Icon(Icons.Default.Email, null) }, modifier = Modifier.fillMaxWidth(), singleLine = true,
                    shape = RoundedCornerShape(10.dp), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email))
                OutlinedTextField(value = direccion, onValueChange = { direccion = it }, label = { Text("Dirección") },
                    leadingIcon = { Icon(Icons.Default.LocationOn, null) }, modifier = Modifier.fillMaxWidth(), singleLine = true, shape = RoundedCornerShape(10.dp))
            }
        },
        confirmButton = {
            Button(onClick = { onConfirm(nombre, telefono, correo, direccion) }, enabled = !isSaving && nombre.isNotBlank(), shape = RoundedCornerShape(8.dp)) {
                if (isSaving) CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                else Text("Crear cliente")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } },
    )
}

// ── Editar cliente dialog ─────────────────────────────────────────────────────

@Composable
private fun EditarClienteDialog(
    cliente:   Cliente,
    isSaving:  Boolean,
    onDismiss: () -> Unit,
    onConfirm: (nombre: String, telefono: String, correo: String, direccion: String, activo: Boolean) -> Unit,
) {
    var nombre    by remember { mutableStateOf(cliente.nombre) }
    var telefono  by remember { mutableStateOf(cliente.telefono ?: "") }
    var correo    by remember { mutableStateOf(cliente.correo ?: "") }
    var direccion by remember { mutableStateOf(cliente.direccion ?: "") }
    var activo    by remember { mutableStateOf(cliente.activo) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.ManageAccounts, null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(8.dp))
                Text("Editar cliente")
            }
        },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = nombre, onValueChange = { nombre = it }, label = { Text("Nombre *") },
                    leadingIcon = { Icon(Icons.Default.Badge, null) }, modifier = Modifier.fillMaxWidth(), singleLine = true, shape = RoundedCornerShape(10.dp))
                OutlinedTextField(value = telefono, onValueChange = { telefono = it }, label = { Text("Teléfono") },
                    leadingIcon = { Icon(Icons.Default.Phone, null) }, modifier = Modifier.fillMaxWidth(), singleLine = true,
                    shape = RoundedCornerShape(10.dp), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone))
                OutlinedTextField(value = correo, onValueChange = { correo = it }, label = { Text("Correo electrónico") },
                    leadingIcon = { Icon(Icons.Default.Email, null) }, modifier = Modifier.fillMaxWidth(), singleLine = true,
                    shape = RoundedCornerShape(10.dp), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email))
                OutlinedTextField(value = direccion, onValueChange = { direccion = it }, label = { Text("Dirección") },
                    leadingIcon = { Icon(Icons.Default.LocationOn, null) }, modifier = Modifier.fillMaxWidth(), singleLine = true, shape = RoundedCornerShape(10.dp))

                Card(
                    shape  = RoundedCornerShape(10.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (activo) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                    ),
                ) {
                    Row(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            if (activo) Icons.Default.ToggleOn else Icons.Default.ToggleOff, null,
                            tint     = if (activo) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.outline,
                            modifier = Modifier.size(22.dp),
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            if (activo) "Cliente activo" else "Cliente inactivo",
                            style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f),
                        )
                        Switch(checked = activo, onCheckedChange = { activo = it })
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { onConfirm(nombre, telefono, correo, direccion, activo) }, enabled = !isSaving && nombre.isNotBlank(), shape = RoundedCornerShape(8.dp)) {
                if (isSaving) CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                else Text("Guardar cambios")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } },
    )
}
