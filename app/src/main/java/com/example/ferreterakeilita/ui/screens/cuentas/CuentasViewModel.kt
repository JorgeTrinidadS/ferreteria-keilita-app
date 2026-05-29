package com.example.ferreterakeilita.ui.screens.cuentas

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ferreterakeilita.data.api.ApiClient
import com.example.ferreterakeilita.data.api.models.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class CuentasUiState(
    val isLoading:    Boolean             = true,
    val cuentas:      List<CuentaCobrar> = emptyList(),
    val error:        String?             = null,
    val filtroEstado: String?             = "pendiente",
    val pagoEnCurso:  Boolean             = false,
)

class CuentasViewModel(app: Application) : AndroidViewModel(app) {
    private val _state = MutableStateFlow(CuentasUiState())
    val state = _state.asStateFlow()

    init { load() }

    fun load() = viewModelScope.launch {
        _state.value = _state.value.copy(isLoading = true, error = null)
        try {
            val cuentas = ApiClient.service.getCuentasCobrar(
                estado = _state.value.filtroEstado
            ).body() ?: emptyList()
            _state.value = _state.value.copy(isLoading = false, cuentas = cuentas)
        } catch (e: Exception) {
            _state.value = _state.value.copy(isLoading = false, error = "Error: ${e.message}")
        }
    }

    fun setFiltro(estado: String?) {
        _state.value = _state.value.copy(filtroEstado = estado)
        load()
    }

    fun registrarPago(cuentaId: Int, monto: Double, metodoPago: String, notas: String) =
        viewModelScope.launch {
            _state.value = _state.value.copy(pagoEnCurso = true, error = null)
            try {
                ApiClient.service.registrarPago(
                    cuentaId,
                    PagoCuentaCreate(monto, metodoPago, notas.ifBlank { null }),
                )
                _state.value = _state.value.copy(pagoEnCurso = false)
                load()
            } catch (e: Exception) {
                _state.value = _state.value.copy(pagoEnCurso = false, error = "Error: ${e.message}")
            }
        }
}
