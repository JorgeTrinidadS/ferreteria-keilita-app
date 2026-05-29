package com.example.ferreterakeilita.ui.screens.usuarios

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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ferreterakeilita.data.api.models.UsuarioOut
import com.example.ferreterakeilita.ui.components.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UsuariosScreen(
    vm: UsuariosViewModel = viewModel(),
    onBack: () -> Unit,
) {
    val state by vm.state.collectAsState()
    var showCrear  by remember { mutableStateOf(false) }
    var editTarget by remember { mutableStateOf<UsuarioOut?>(null) }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) vm.load()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(state.successMessage) {
        if (state.successMessage != null) {
            kotlinx.coroutines.delay(2500)
            vm.clearMessages()
        }
    }

    if (showCrear) {
        CrearUsuarioDialog(
            isSaving = state.isSaving,
            onDismiss = { showCrear = false; vm.clearMessages() },
            onConfirm = { nombre, username, password, rol ->
                vm.crear(nombre, username, password, rol) { showCrear = false }
            },
        )
    }

    editTarget?.let { usuario ->
        EditarUsuarioDialog(
            usuario   = usuario,
            isSaving  = state.isSaving,
            onDismiss = { editTarget = null; vm.clearMessages() },
            onConfirm = { nombre, rol, activo, pwd ->
                vm.actualizar(usuario.id, nombre, rol, activo, pwd) { editTarget = null }
            },
        )
    }

    Scaffold(
        topBar = {
            FkTopBar(
                title   = "Gestión de usuarios",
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
                text    = { Text("Nuevo usuario") },
            )
        },
    ) { padding ->
        Column(Modifier.padding(padding)) {

            state.successMessage?.let { msg ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color    = MaterialTheme.colorScheme.tertiaryContainer,
                ) {
                    Row(
                        Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Default.CheckCircle, null, tint = MaterialTheme.colorScheme.tertiary)
                        Spacer(Modifier.width(8.dp))
                        Text(msg, color = MaterialTheme.colorScheme.onTertiaryContainer, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }

            state.error?.let { err ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color    = MaterialTheme.colorScheme.errorContainer,
                ) {
                    Row(
                        Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Default.Error, null, tint = MaterialTheme.colorScheme.error)
                        Spacer(Modifier.width(8.dp))
                        Text(err, color = MaterialTheme.colorScheme.onErrorContainer, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }

            when {
                state.isLoading -> LoadingBox()
                state.usuarios.isEmpty() -> EmptyState(
                    icon     = Icons.Default.Group,
                    title    = "Sin usuarios",
                    subtitle = "Agrega el primer usuario del sistema",
                    modifier = Modifier.fillMaxSize(),
                )
                else -> LazyColumn(
                    contentPadding      = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    item {
                        Text(
                            "${state.usuarios.size} usuario(s) registrado(s)",
                            style    = MaterialTheme.typography.labelMedium,
                            color    = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 4.dp),
                        )
                    }
                    items(state.usuarios, key = { it.id }) { usuario ->
                        UsuarioCard(
                            usuario = usuario,
                            onEdit  = { editTarget = usuario },
                        )
                    }
                    item { Spacer(Modifier.height(80.dp)) }
                }
            }
        }
    }
}

// ── Usuario card ─────────────────────────────────────────────────────────────

@Composable
private fun UsuarioCard(usuario: UsuarioOut, onEdit: () -> Unit) {
    val isAdmin      = usuario.rol == "admin"
    val rolColor     = if (isAdmin) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
    val avatarColor  = if (isAdmin) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.secondaryContainer
    val iconTint     = if (isAdmin) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary

    Card(
        modifier  = Modifier.fillMaxWidth(),
        shape     = RoundedCornerShape(14.dp),
        elevation = CardDefaults.cardElevation(2.dp),
        colors    = CardDefaults.cardColors(
            containerColor = if (usuario.activo)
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
                color    = avatarColor,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        if (isAdmin) Icons.Default.AdminPanelSettings else Icons.Default.Person,
                        null,
                        tint     = iconTint,
                        modifier = Modifier.size(26.dp),
                    )
                }
            }

            Spacer(Modifier.width(12.dp))

            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        usuario.nombre,
                        style      = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        modifier   = Modifier.weight(1f),
                    )
                    if (!usuario.activo) {
                        StatusChip("Inactivo", MaterialTheme.colorScheme.outline)
                    }
                }
                Text(
                    "@${usuario.username}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                StatusChip(
                    label = if (isAdmin) "Administrador" else "Usuario",
                    color = rolColor,
                )
            }

            IconButton(onClick = onEdit) {
                Icon(
                    Icons.Default.Edit,
                    "Editar",
                    tint     = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

// ── Crear usuario dialog ──────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CrearUsuarioDialog(
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (nombre: String, username: String, password: String, rol: String) -> Unit,
) {
    var nombre      by remember { mutableStateOf("") }
    var username    by remember { mutableStateOf("") }
    var password    by remember { mutableStateOf("") }
    var showPass    by remember { mutableStateOf(false) }
    var rol         by remember { mutableStateOf("usuario") }
    var showRolMenu by remember { mutableStateOf(false) }
    val roles = listOf("usuario" to "Usuario", "admin" to "Administrador")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.PersonAdd, null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(8.dp))
                Text("Nuevo usuario")
            }
        },
        text = {
            Column(
                modifier            = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value         = nombre,
                    onValueChange = { nombre = it },
                    label         = { Text("Nombre completo *") },
                    leadingIcon   = { Icon(Icons.Default.Badge, null) },
                    modifier      = Modifier.fillMaxWidth(),
                    singleLine    = true,
                    shape         = RoundedCornerShape(10.dp),
                )
                OutlinedTextField(
                    value         = username,
                    onValueChange = { username = it.lowercase().replace(" ", "") },
                    label         = { Text("Nombre de usuario *") },
                    leadingIcon   = { Icon(Icons.Default.AlternateEmail, null) },
                    modifier      = Modifier.fillMaxWidth(),
                    singleLine    = true,
                    shape         = RoundedCornerShape(10.dp),
                )
                OutlinedTextField(
                    value               = password,
                    onValueChange       = { password = it },
                    label               = { Text("Contraseña * (mín. 6 caracteres)") },
                    leadingIcon         = { Icon(Icons.Default.Lock, null) },
                    trailingIcon        = {
                        IconButton(onClick = { showPass = !showPass }) {
                            Icon(if (showPass) Icons.Default.VisibilityOff else Icons.Default.Visibility, null)
                        }
                    },
                    visualTransformation = if (showPass) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions      = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier             = Modifier.fillMaxWidth(),
                    singleLine           = true,
                    shape                = RoundedCornerShape(10.dp),
                )

                ExposedDropdownMenuBox(expanded = showRolMenu, onExpandedChange = { showRolMenu = it }) {
                    OutlinedTextField(
                        value         = roles.find { it.first == rol }?.second ?: rol,
                        onValueChange = {},
                        readOnly      = true,
                        label         = { Text("Rol") },
                        leadingIcon   = { Icon(Icons.Default.AdminPanelSettings, null) },
                        trailingIcon  = { ExposedDropdownMenuDefaults.TrailingIcon(showRolMenu) },
                        modifier      = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth(),
                        shape         = RoundedCornerShape(10.dp),
                    )
                    ExposedDropdownMenu(expanded = showRolMenu, onDismissRequest = { showRolMenu = false }) {
                        roles.forEach { (valor, label) ->
                            DropdownMenuItem(
                                text    = { Text(label) },
                                onClick = { rol = valor; showRolMenu = false },
                            )
                        }
                    }
                }

                if (rol == "admin") {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f),
                    ) {
                        Row(
                            Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Default.Warning, null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                "Los administradores tienen acceso total al sistema.",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick  = { onConfirm(nombre, username, password, rol) },
                enabled  = !isSaving,
                shape    = RoundedCornerShape(8.dp),
            ) {
                if (isSaving) {
                    CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                } else {
                    Text("Crear usuario")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        },
    )
}

// ── Editar usuario dialog ─────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EditarUsuarioDialog(
    usuario: UsuarioOut,
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (nombre: String, rol: String, activo: Boolean, nuevaPassword: String) -> Unit,
) {
    var nombre      by remember { mutableStateOf(usuario.nombre) }
    var rol         by remember { mutableStateOf(usuario.rol) }
    var activo      by remember { mutableStateOf(usuario.activo) }
    var nuevaPass   by remember { mutableStateOf("") }
    var showPass    by remember { mutableStateOf(false) }
    var showRolMenu by remember { mutableStateOf(false) }
    val roles = listOf("usuario" to "Usuario", "admin" to "Administrador")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.ManageAccounts, null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(8.dp))
                Text("Editar usuario")
            }
        },
        text = {
            Column(
                modifier            = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                ) {
                    Row(
                        Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Default.AlternateEmail, null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.width(6.dp))
                        Text(
                            "@${usuario.username}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                OutlinedTextField(
                    value         = nombre,
                    onValueChange = { nombre = it },
                    label         = { Text("Nombre completo") },
                    leadingIcon   = { Icon(Icons.Default.Badge, null) },
                    modifier      = Modifier.fillMaxWidth(),
                    singleLine    = true,
                    shape         = RoundedCornerShape(10.dp),
                )

                ExposedDropdownMenuBox(expanded = showRolMenu, onExpandedChange = { showRolMenu = it }) {
                    OutlinedTextField(
                        value         = roles.find { it.first == rol }?.second ?: rol,
                        onValueChange = {},
                        readOnly      = true,
                        label         = { Text("Rol") },
                        leadingIcon   = { Icon(Icons.Default.AdminPanelSettings, null) },
                        trailingIcon  = { ExposedDropdownMenuDefaults.TrailingIcon(showRolMenu) },
                        modifier      = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth(),
                        shape         = RoundedCornerShape(10.dp),
                    )
                    ExposedDropdownMenu(expanded = showRolMenu, onDismissRequest = { showRolMenu = false }) {
                        roles.forEach { (valor, label) ->
                            DropdownMenuItem(
                                text    = { Text(label) },
                                onClick = { rol = valor; showRolMenu = false },
                            )
                        }
                    }
                }

                Card(
                    shape  = RoundedCornerShape(10.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (activo)
                            MaterialTheme.colorScheme.tertiaryContainer
                        else
                            MaterialTheme.colorScheme.surfaceVariant,
                    ),
                ) {
                    Row(
                        modifier          = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            if (activo) Icons.Default.ToggleOn else Icons.Default.ToggleOff,
                            null,
                            tint     = if (activo) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.outline,
                            modifier = Modifier.size(22.dp),
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                if (activo) "Usuario activo" else "Usuario inactivo",
                                style      = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                            )
                            Text(
                                "Los usuarios inactivos no pueden iniciar sesión",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Switch(checked = activo, onCheckedChange = { activo = it })
                    }
                }

                HorizontalDivider()

                Text(
                    "Nueva contraseña",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                OutlinedTextField(
                    value               = nuevaPass,
                    onValueChange       = { nuevaPass = it },
                    label               = { Text("Dejar vacío para no cambiar") },
                    leadingIcon         = { Icon(Icons.Default.Lock, null) },
                    trailingIcon        = {
                        IconButton(onClick = { showPass = !showPass }) {
                            Icon(if (showPass) Icons.Default.VisibilityOff else Icons.Default.Visibility, null)
                        }
                    },
                    visualTransformation = if (showPass) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions      = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier             = Modifier.fillMaxWidth(),
                    singleLine           = true,
                    shape                = RoundedCornerShape(10.dp),
                )
            }
        },
        confirmButton = {
            Button(
                onClick  = { onConfirm(nombre, rol, activo, nuevaPass) },
                enabled  = !isSaving,
                shape    = RoundedCornerShape(8.dp),
            ) {
                if (isSaving) {
                    CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                } else {
                    Text("Guardar cambios")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        },
    )
}
