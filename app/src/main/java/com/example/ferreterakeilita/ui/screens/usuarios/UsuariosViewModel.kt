package com.example.ferreterakeilita.ui.screens.usuarios

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ferreterakeilita.data.api.ApiClient
import com.example.ferreterakeilita.data.api.models.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class UsuariosUiState(
    val isLoading:      Boolean          = true,
    val usuarios:       List<UsuarioOut> = emptyList(),
    val error:          String?          = null,
    val isSaving:       Boolean          = false,
    val successMessage: String?          = null,
)

class UsuariosViewModel(app: Application) : AndroidViewModel(app) {

    private val _state = MutableStateFlow(UsuariosUiState())
    val state = _state.asStateFlow()

    init { load() }

    fun load() = viewModelScope.launch {
        _state.value = _state.value.copy(isLoading = true, error = null)
        try {
            val lista = ApiClient.service.getUsuarios().body() ?: emptyList()
            _state.value = _state.value.copy(isLoading = false, usuarios = lista)
        } catch (e: Exception) {
            _state.value = _state.value.copy(isLoading = false, error = "Error al cargar: ${e.message}")
        }
    }

    fun crear(
        nombre: String,
        username: String,
        password: String,
        rol: String,
        onDone: () -> Unit,
    ) = viewModelScope.launch {
        if (nombre.isBlank())    { _state.value = _state.value.copy(error = "El nombre es requerido");   return@launch }
        if (username.isBlank())  { _state.value = _state.value.copy(error = "El usuario es requerido");  return@launch }
        if (password.length < 6) { _state.value = _state.value.copy(error = "La contraseña debe tener al menos 6 caracteres"); return@launch }

        _state.value = _state.value.copy(isSaving = true, error = null)
        try {
            ApiClient.service.createUsuario(
                UsuarioCreate(nombre.trim(), username.trim(), password, rol)
            )
            _state.value = _state.value.copy(isSaving = false, successMessage = "Usuario creado correctamente")
            load()
            onDone()
        } catch (e: Exception) {
            _state.value = _state.value.copy(isSaving = false, error = "Error: ${e.message}")
        }
    }

    fun actualizar(
        id: Int,
        nombre: String,
        rol: String,
        activo: Boolean,
        nuevaPassword: String,
        onDone: () -> Unit,
    ) = viewModelScope.launch {
        if (nombre.isBlank()) { _state.value = _state.value.copy(error = "El nombre no puede estar vacío"); return@launch }
        if (nuevaPassword.isNotBlank() && nuevaPassword.length < 6) {
            _state.value = _state.value.copy(error = "La contraseña debe tener al menos 6 caracteres")
            return@launch
        }

        _state.value = _state.value.copy(isSaving = true, error = null)
        try {
            ApiClient.service.updateUsuario(
                id,
                UsuarioUpdate(
                    nombre   = nombre.trim(),
                    rol      = rol,
                    activo   = activo,
                    password = nuevaPassword.ifBlank { null },
                )
            )
            _state.value = _state.value.copy(isSaving = false, successMessage = "Usuario actualizado")
            load()
            onDone()
        } catch (e: Exception) {
            _state.value = _state.value.copy(isSaving = false, error = "Error: ${e.message}")
        }
    }

    fun clearMessages() {
        _state.value = _state.value.copy(error = null, successMessage = null)
    }
}
