package com.example.ferreterakeilita.ui.screens.clientes

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ferreterakeilita.data.api.ApiClient
import com.example.ferreterakeilita.data.api.models.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ClientesUiState(
    val isLoading:      Boolean       = true,
    val clientes:       List<Cliente> = emptyList(),
    val error:          String?       = null,
    val isSaving:       Boolean       = false,
    val successMessage: String?       = null,
    val query:          String        = "",
)

class ClientesViewModel(app: Application) : AndroidViewModel(app) {

    private val _state = MutableStateFlow(ClientesUiState())
    val state = _state.asStateFlow()

    init { load() }

    fun load() = viewModelScope.launch {
        _state.value = _state.value.copy(isLoading = true, error = null)
        try {
            val lista = ApiClient.service.getClientes().body() ?: emptyList()
            _state.value = _state.value.copy(isLoading = false, clientes = lista)
        } catch (e: Exception) {
            _state.value = _state.value.copy(isLoading = false, error = "Error al cargar: ${e.message}")
        }
    }

    fun setQuery(q: String) { _state.value = _state.value.copy(query = q) }

    fun crear(
        nombre:    String,
        telefono:  String,
        correo:    String,
        direccion: String,
        onDone:    () -> Unit,
    ) = viewModelScope.launch {
        if (nombre.isBlank()) {
            _state.value = _state.value.copy(error = "El nombre es requerido")
            return@launch
        }
        _state.value = _state.value.copy(isSaving = true, error = null)
        try {
            ApiClient.service.createCliente(
                ClienteCreate(
                    nombre    = nombre.trim(),
                    telefono  = telefono.trimOrNull(),
                    correo    = correo.trimOrNull(),
                    direccion = direccion.trimOrNull(),
                )
            )
            _state.value = _state.value.copy(isSaving = false, successMessage = "Cliente creado correctamente")
            load()
            onDone()
        } catch (e: Exception) {
            _state.value = _state.value.copy(isSaving = false, error = "Error: ${e.message}")
        }
    }

    fun actualizar(
        id:        Int,
        nombre:    String,
        telefono:  String,
        correo:    String,
        direccion: String,
        activo:    Boolean,
        onDone:    () -> Unit,
    ) = viewModelScope.launch {
        if (nombre.isBlank()) {
            _state.value = _state.value.copy(error = "El nombre no puede estar vacío")
            return@launch
        }
        _state.value = _state.value.copy(isSaving = true, error = null)
        try {
            ApiClient.service.updateCliente(
                id,
                ClienteUpdate(
                    nombre    = nombre.trim(),
                    telefono  = telefono.trimOrNull(),
                    correo    = correo.trimOrNull(),
                    direccion = direccion.trimOrNull(),
                    activo    = activo,
                )
            )
            _state.value = _state.value.copy(isSaving = false, successMessage = "Cliente actualizado")
            load()
            onDone()
        } catch (e: Exception) {
            _state.value = _state.value.copy(isSaving = false, error = "Error: ${e.message}")
        }
    }

    fun clearMessages() {
        _state.value = _state.value.copy(error = null, successMessage = null)
    }

    private fun String.trimOrNull(): String? = trim().ifBlank { null }
}
