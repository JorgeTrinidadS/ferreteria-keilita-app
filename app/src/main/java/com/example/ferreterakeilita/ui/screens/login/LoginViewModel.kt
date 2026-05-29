package com.example.ferreterakeilita.ui.screens.login

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ferreterakeilita.data.api.ApiClient
import com.example.ferreterakeilita.data.local.PreferencesManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class LoginUiState(
    val isLoading: Boolean = false,
    val error:     String? = null,
    val success:   Boolean = false,
)

class LoginViewModel(app: Application) : AndroidViewModel(app) {

    private val prefs = PreferencesManager.instance

    private val _state = MutableStateFlow(LoginUiState())
    val state = _state.asStateFlow()

    val serverUrl = prefs.serverUrl

    fun login(username: String, password: String) = viewModelScope.launch {
        if (username.isBlank() || password.isBlank()) {
            _state.value = LoginUiState(error = "Ingrese usuario y contraseña")
            return@launch
        }
        _state.value = LoginUiState(isLoading = true)
        try {
            val url = prefs.getServerUrlOnce()
            ApiClient.configure(url)
            val resp = ApiClient.service.login(username.trim(), password)
            if (resp.isSuccessful) {
                val body = resp.body() ?: run {
                    _state.value = LoginUiState(error = "Respuesta inválida del servidor")
                    return@launch
                }
                prefs.saveSession(
                    token    = body.accessToken,
                    name     = body.usuario.nombre,
                    username = body.usuario.username,
                    role     = body.usuario.rol,
                )
                ApiClient.configure(url, body.accessToken)
                _state.value = LoginUiState(success = true)
            } else {
                _state.value = LoginUiState(error = "Usuario o contraseña incorrectos")
            }
        } catch (e: Exception) {
            _state.value = LoginUiState(error = "No se pudo conectar al servidor.\nVerifique la URL en Configuración.")
        }
    }

    fun saveServerUrl(url: String) = viewModelScope.launch {
        prefs.saveServerUrl(url.trim())
        ApiClient.configure(url.trim())
    }

    fun clearError() { _state.value = _state.value.copy(error = null) }
}
