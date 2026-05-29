package com.example.ferreterakeilita.ui.screens.reportes

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ferreterakeilita.data.api.ApiClient
import com.example.ferreterakeilita.data.api.models.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate

data class ReportesUiState(
    val isLoading:    Boolean                   = true,
    val error:        String?                   = null,
    val resumen:      ResumenFinanciero?         = null,
    val topProductos: List<ProductoMasVendido>   = emptyList(),
    val gastosCat:    List<GastoPorCategoria>    = emptyList(),
    val inventario:   ReporteInventario?         = null,
    val fechaDesde:   String                    = LocalDate.now().withDayOfMonth(1).toString(),
    val fechaHasta:   String                    = LocalDate.now().toString(),
)

class ReportesViewModel(app: Application) : AndroidViewModel(app) {
    private val _state = MutableStateFlow(ReportesUiState())
    val state = _state.asStateFlow()

    init { load() }

    fun load() = viewModelScope.launch {
        _state.value = _state.value.copy(isLoading = true, error = null)
        try {
            val desde     = _state.value.fechaDesde
            val hasta     = _state.value.fechaHasta
            val resumen   = ApiClient.service.getResumen(desde, hasta).body()
            val topProds  = ApiClient.service.getProductosMasVendidos(desde, hasta).body() ?: emptyList()
            val gastosCat = ApiClient.service.getGastosPorCategoria(desde, hasta).body() ?: emptyList()
            val inv       = ApiClient.service.getReporteInventario().body()
            _state.value = _state.value.copy(
                isLoading    = false,
                resumen      = resumen,
                topProductos = topProds,
                gastosCat    = gastosCat,
                inventario   = inv,
            )
        } catch (e: Exception) {
            _state.value = _state.value.copy(isLoading = false, error = "Error: ${e.message}")
        }
    }

    fun setPeriodo(desde: String, hasta: String) {
        _state.value = _state.value.copy(fechaDesde = desde, fechaHasta = hasta)
        load()
    }
}
