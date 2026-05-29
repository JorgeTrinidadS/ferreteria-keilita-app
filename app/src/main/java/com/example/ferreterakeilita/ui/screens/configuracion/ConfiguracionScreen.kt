package com.example.ferreterakeilita.ui.screens.configuracion

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ferreterakeilita.data.api.ApiClient
import com.example.ferreterakeilita.data.local.PreferencesManager
import com.example.ferreterakeilita.ui.components.FkTopBar
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConfiguracionScreen(
    onBack: () -> Unit,
    onGestionUsuarios: () -> Unit = {},
) {
    val prefs = PreferencesManager.instance
    val scope = rememberCoroutineScope()

    var serverUrl by remember { mutableStateOf("Cargando...") }
    var userName  by remember { mutableStateOf("") }
    var userRole  by remember { mutableStateOf("") }
    var editUrl   by remember { mutableStateOf(false) }
    var newUrl    by remember { mutableStateOf("") }
    var urlError  by remember { mutableStateOf<String?>(null) }
    var saved     by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        serverUrl = prefs.getServerUrlOnce()
        userName  = prefs.getUserNameOnce()
        userRole  = prefs.userRole.first()
    }

    if (editUrl) {
        AlertDialog(
            onDismissRequest = { editUrl = false },
            title = { Text("Cambiar servidor") },
            text  = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    OutlinedTextField(
                        value         = newUrl,
                        onValueChange = { newUrl = it; urlError = null },
                        label         = { Text("URL del servidor") },
                        placeholder   = { Text("http://192.168.1.10:8000") },
                        modifier      = Modifier.fillMaxWidth(),
                        singleLine    = true,
                        shape         = RoundedCornerShape(8.dp),
                        isError       = urlError != null,
                        supportingText = urlError?.let { { Text(it, color = MaterialTheme.colorScheme.error) } },
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    scope.launch {
                        val url = newUrl.trim().trimEnd('/')
                        if (!url.startsWith("http://") && !url.startsWith("https://")) {
                            urlError = "La URL debe comenzar con http:// o https://"
                            return@launch
                        }
                        try {
                            prefs.saveServerUrl(url)
                            ApiClient.configure(url, prefs.getTokenOnce())
                            serverUrl = url
                            editUrl   = false
                            saved     = true
                        } catch (e: Exception) {
                            urlError = "URL inválida: verifique el formato"
                        }
                    }
                }) { Text("Guardar") }
            },
            dismissButton = {
                TextButton(onClick = { editUrl = false }) { Text("Cancelar") }
            },
        )
    }

    Scaffold(topBar = { FkTopBar(title = "Configuración", onBack = onBack) }) { padding ->
        Column(
            modifier            = Modifier.padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            if (saved) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
                    shape  = RoundedCornerShape(8.dp),
                ) {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CheckCircle, null, tint = MaterialTheme.colorScheme.tertiary)
                        Spacer(Modifier.width(8.dp))
                        Text("Configuración guardada", color = MaterialTheme.colorScheme.onTertiaryContainer)
                    }
                }
            }

            Card(shape = RoundedCornerShape(14.dp), elevation = CardDefaults.cardElevation(2.dp)) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        modifier = Modifier.size(52.dp),
                        shape    = RoundedCornerShape(26.dp),
                        color    = if (userRole == "admin")
                            MaterialTheme.colorScheme.primaryContainer
                        else
                            MaterialTheme.colorScheme.secondaryContainer,
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                if (userRole == "admin") Icons.Default.AdminPanelSettings else Icons.Default.Person,
                                null,
                                tint     = if (userRole == "admin") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(30.dp),
                            )
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            userName.ifEmpty { "Usuario" },
                            style      = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            if (userRole == "admin") "Administrador" else "Usuario",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (userRole == "admin")
                                MaterialTheme.colorScheme.primary
                            else
                                MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = if (userRole == "admin") FontWeight.Medium else FontWeight.Normal,
                        )
                    }
                    if (userRole == "admin") {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.primaryContainer,
                        ) {
                            Text(
                                "ADMIN",
                                modifier  = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                style     = MaterialTheme.typography.labelSmall,
                                color     = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }

            if (userRole == "admin") {
                Card(
                    shape    = RoundedCornerShape(14.dp),
                    elevation = CardDefaults.cardElevation(2.dp),
                    onClick  = onGestionUsuarios,
                    colors   = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                    ),
                ) {
                    Row(
                        modifier          = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            modifier = Modifier.size(44.dp),
                            shape    = RoundedCornerShape(12.dp),
                            color    = MaterialTheme.colorScheme.primary,
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.Default.Group,
                                    null,
                                    tint     = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(24.dp),
                                )
                            }
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                "Gestión de usuarios",
                                style      = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color      = MaterialTheme.colorScheme.primary,
                            )
                            Text(
                                "Crear, editar y gestionar accesos al sistema",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Icon(
                            Icons.Default.ChevronRight,
                            null,
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }

            Card(shape = RoundedCornerShape(14.dp), elevation = CardDefaults.cardElevation(2.dp)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.Dns,
                            null,
                            tint     = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Servidor", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    }
                    Text(
                        serverUrl,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    OutlinedButton(
                        onClick = { newUrl = serverUrl; urlError = null; editUrl = true },
                        shape   = RoundedCornerShape(8.dp),
                    ) {
                        Icon(Icons.Default.Edit, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Cambiar URL")
                    }
                }
            }

            Card(shape = RoundedCornerShape(14.dp), elevation = CardDefaults.cardElevation(2.dp)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.Info,
                            null,
                            tint     = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Acerca de", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    }
                    Text("Ferretería Keilita", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                    Text("Sistema de gestión v1.0", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        "Control de inventario, ventas, gastos y cuentas por cobrar",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}
