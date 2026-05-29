package com.example.ferreterakeilita.ui.screens.dashboard

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ferreterakeilita.data.api.ApiClient
import com.example.ferreterakeilita.data.api.models.AlertaStock
import com.example.ferreterakeilita.data.api.models.ResumenFinanciero
import com.example.ferreterakeilita.data.local.PreferencesManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate

data class DashboardUiState(
    val isLoading:    Boolean           = true,
    val error:        String?           = null,
    val resumen:      ResumenFinanciero? = null,
    val alertasStock: List<AlertaStock>  = emptyList(),
    val userName:     String            = "",
)

class DashboardViewModel(app: Application) : AndroidViewModel(app) {

    private val prefs = PreferencesManager.instance

    private val _state = MutableStateFlow(DashboardUiState())
    val state = _state.asStateFlow()

    init { load() }

    fun load() = viewModelScope.launch {
        _state.value = DashboardUiState(isLoading = true, userName = prefs.getUserNameOnce())
        try {
            val today = LocalDate.now().toString()
            val firstDay = LocalDate.now().withDayOfMonth(1).toString()

            val resumenResp = ApiClient.service.getResumen(firstDay, today)
            val stockResp   = ApiClient.service.getReporteInventario()

            _state.value = DashboardUiState(
                isLoading    = false,
                resumen      = resumenResp.body(),
                alertasStock = stockResp.body()?.alertasStock ?: emptyList(),
                userName     = prefs.getUserNameOnce(),
            )
        } catch (e: Exception) {
            _state.value = DashboardUiState(isLoading = false, error = "Error al cargar datos: ${e.message}")
        }
    }

    fun logout() = viewModelScope.launch {
        prefs.clearSession()
        ApiClient.clearToken()
    }
}
