package com.example.ferreterakeilita.ui.screens.gastos

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ferreterakeilita.data.api.ApiClient
import com.example.ferreterakeilita.data.api.models.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate

data class GastosUiState(
    val isLoading:  Boolean              = true,
    val gastos:     List<Gasto>          = emptyList(),
    val categorias: List<CategoriaGasto> = emptyList(),
    val error:      String?              = null,
    val fechaDesde: String               = LocalDate.now().withDayOfMonth(1).toString(),
    val fechaHasta: String               = LocalDate.now().toString(),
)

class GastosViewModel(app: Application) : AndroidViewModel(app) {
    private val _state = MutableStateFlow(GastosUiState())
    val state = _state.asStateFlow()

    init { load() }

    fun load() = viewModelScope.launch {
        _state.value = _state.value.copy(isLoading = true, error = null)
        try {
            val gastos = ApiClient.service.getGastos(
                fechaDesde = _state.value.fechaDesde,
                fechaHasta = _state.value.fechaHasta,
            ).body() ?: emptyList()
            val cats = ApiClient.service.getCategoriasGasto().body() ?: emptyList()
            _state.value = _state.value.copy(isLoading = false, gastos = gastos, categorias = cats)
        } catch (e: Exception) {
            _state.value = _state.value.copy(isLoading = false, error = "Error: ${e.message}")
        }
    }

    fun delete(id: Int) = viewModelScope.launch {
        try {
            ApiClient.service.deleteGasto(id)
            load()
        } catch (e: Exception) {
            _state.value = _state.value.copy(error = "Error al eliminar: ${e.message}")
        }
    }

    fun nombreCategoria(id: Int): String =
        _state.value.categorias.find { it.id == id }?.nombre ?: "Categoría $id"
}

// ─── Nuevo Gasto ─────────────────────────────────────────────────────────────

data class NuevoGastoState(
    val isLoading:  Boolean              = true,
    val isSaving:   Boolean              = false,
    val error:      String?              = null,
    val success:    Boolean              = false,
    val categorias: List<CategoriaGasto> = emptyList(),
)

class NuevoGastoViewModel(app: Application) : AndroidViewModel(app) {
    private val _state = MutableStateFlow(NuevoGastoState())
    val state = _state.asStateFlow()

    init {
        viewModelScope.launch {
            try {
                val cats = ApiClient.service.getCategoriasGasto().body() ?: emptyList()
                _state.value = NuevoGastoState(isLoading = false, categorias = cats)
            } catch (e: Exception) {
                _state.value = NuevoGastoState(isLoading = false, error = "Error: ${e.message}")
            }
        }
    }

    fun save(
        descripcion: String,
        categoriaId: Int?,
        monto: Double,
        metodoPago: String,
        notas: String,
    ) = viewModelScope.launch {
        if (descripcion.isBlank()) {
            _state.value = _state.value.copy(error = "La descripción es requerida")
            return@launch
        }
        if (categoriaId == null) {
            _state.value = _state.value.copy(error = "Selecciona una categoría")
            return@launch
        }
        if (monto <= 0) {
            _state.value = _state.value.copy(error = "El monto debe ser mayor a 0")
            return@launch
        }
        _state.value = _state.value.copy(isSaving = true, error = null)
        try {
            ApiClient.service.createGasto(
                GastoCreate(
                    descripcion = descripcion.trim(),
                    categoriaId = categoriaId,
                    monto       = monto,
                    metodoPago  = metodoPago,
                    notas       = notas.ifBlank { null },
                )
            )
            _state.value = _state.value.copy(isSaving = false, success = true)
        } catch (e: Exception) {
            _state.value = _state.value.copy(isSaving = false, error = "Error: ${e.message}")
        }
    }
}
