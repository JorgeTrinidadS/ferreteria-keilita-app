package com.example.ferreterakeilita.ui.screens.inventario

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ferreterakeilita.data.api.ApiClient
import com.example.ferreterakeilita.data.api.models.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class InventarioUiState(
    val isLoading:  Boolean        = true,
    val productos:  List<Producto> = emptyList(),
    val categorias: List<Categoria> = emptyList(),
    val error:      String?        = null,
    val query:      String         = "",
    val soloStockBajo: Boolean     = false,
)

class InventarioViewModel(app: Application) : AndroidViewModel(app) {

    private val _state = MutableStateFlow(InventarioUiState())
    val state = _state.asStateFlow()

    init { load() }

    fun load() = viewModelScope.launch {
        _state.value = _state.value.copy(isLoading = true, error = null)
        try {
            val prods = ApiClient.service.getProductos(
                query      = _state.value.query.ifBlank { null },
                soloActivos = true,
            )
            val cats = ApiClient.service.getCategorias()
            _state.value = _state.value.copy(
                isLoading  = false,
                productos  = prods.body() ?: emptyList(),
                categorias = cats.body()  ?: emptyList(),
            )
        } catch (e: Exception) {
            _state.value = _state.value.copy(isLoading = false, error = "Error al cargar: ${e.message}")
        }
    }

    fun search(q: String) {
        _state.value = _state.value.copy(query = q)
        viewModelScope.launch {
            try {
                val prods = ApiClient.service.getProductos(query = q.ifBlank { null })
                _state.value = _state.value.copy(productos = prods.body() ?: emptyList())
            } catch (_: Exception) {}
        }
    }

    fun toggleStockBajo() {
        val nuevo = !_state.value.soloStockBajo
        _state.value = _state.value.copy(soloStockBajo = nuevo)
    }

    val productosFiltrados get() = if (_state.value.soloStockBajo)
        _state.value.productos.filter { it.stockMinimo > 0 && it.stockActual <= it.stockMinimo }
    else _state.value.productos
}

// ─── Form ViewModel ──────────────────────────────────────────────────────────

data class ProductoFormState(
    val isLoading: Boolean = false,
    val isSaving:  Boolean = false,
    val error:     String? = null,
    val success:   Boolean = false,
    val producto:  Producto? = null,
    val categorias: List<Categoria> = emptyList(),
)

class ProductoFormViewModel(app: Application) : AndroidViewModel(app) {

    private val _state = MutableStateFlow(ProductoFormState())
    val state = _state.asStateFlow()

    fun init(productoId: Int?) = viewModelScope.launch {
        _state.value = ProductoFormState(isLoading = true)
        try {
            val cats = ApiClient.service.getCategorias().body() ?: emptyList()
            val prod = if (productoId != null) ApiClient.service.getProducto(productoId).body() else null
            _state.value = ProductoFormState(isLoading = false, categorias = cats, producto = prod)
        } catch (e: Exception) {
            _state.value = ProductoFormState(isLoading = false, error = "Error: ${e.message}")
        }
    }

    fun save(
        nombre: String, codigo: String, descripcion: String,
        categoriaId: Int?, precioCompra: Double, precioVenta: Double,
        stockActual: Double, stockMinimo: Double, unidad: String,
        productoId: Int?,
    ) = viewModelScope.launch {
        if (nombre.isBlank()) { _state.value = _state.value.copy(error = "El nombre es requerido"); return@launch }
        if (precioVenta <= 0) { _state.value = _state.value.copy(error = "El precio de venta debe ser mayor a 0"); return@launch }

        _state.value = _state.value.copy(isSaving = true, error = null)
        try {
            if (productoId == null) {
                ApiClient.service.createProducto(
                    ProductoCreate(
                        nombre       = nombre.trim(),
                        codigo       = codigo.ifBlank { null },
                        descripcion  = descripcion.ifBlank { null },
                        categoriaId  = categoriaId,
                        precioCompra = precioCompra,
                        precioVenta  = precioVenta,
                        stockActual  = stockActual,
                        stockMinimo  = stockMinimo,
                        unidadMedida = unidad,
                    )
                )
            } else {
                ApiClient.service.updateProducto(
                    productoId,
                    ProductoUpdate(
                        nombre       = nombre.trim(),
                        codigo       = codigo.ifBlank { null },
                        descripcion  = descripcion.ifBlank { null },
                        categoriaId  = categoriaId,
                        precioCompra = precioCompra,
                        precioVenta  = precioVenta,
                        stockMinimo  = stockMinimo,
                        unidadMedida = unidad,
                    )
                )
            }
            _state.value = _state.value.copy(isSaving = false, success = true)
        } catch (e: Exception) {
            _state.value = _state.value.copy(isSaving = false, error = "Error al guardar: ${e.message}")
        }
    }

    fun clearError() { _state.value = _state.value.copy(error = null) }
}

// ─── Movimientos ViewModel ───────────────────────────────────────────────────
data class MovimientosState(
    val isLoading:    Boolean                  = true,
    val movimientos:  List<MovimientoInventario> = emptyList(),
    val producto:     Producto?                = null,
    val error:        String?                  = null,
)

class MovimientosViewModel(app: Application) : AndroidViewModel(app) {
    private val _state = MutableStateFlow(MovimientosState())
    val state = _state.asStateFlow()

    fun init(productoId: Int) = viewModelScope.launch {
        _state.value = MovimientosState(isLoading = true)
        try {
            val producto     = ApiClient.service.getProducto(productoId).body()
            val movimientos  = ApiClient.service.getMovimientos(productoId).body() ?: emptyList()
            _state.value = MovimientosState(isLoading = false, producto = producto, movimientos = movimientos)
        } catch (e: Exception) {
            _state.value = MovimientosState(isLoading = false, error = "Error: ${e.message}")
        }
    }

    fun reload(productoId: Int) = init(productoId)
}

// ─── Salida Stock ViewModel ──────────────────────────────────────────────────
data class SalidaStockState(
    val isLoading: Boolean   = true,
    val isSaving:  Boolean   = false,
    val error:     String?   = null,
    val success:   Boolean   = false,
    val producto:  Producto? = null,
)

class SalidaStockViewModel(app: Application) : AndroidViewModel(app) {
    private val _state = MutableStateFlow(SalidaStockState())
    val state = _state.asStateFlow()

    fun init(productoId: Int) = viewModelScope.launch {
        try {
            val p = ApiClient.service.getProducto(productoId).body()
            _state.value = SalidaStockState(isLoading = false, producto = p)
        } catch (e: Exception) {
            _state.value = SalidaStockState(isLoading = false, error = "Error: ${e.message}")
        }
    }

    fun registrar(productoId: Int, cantidad: Double, motivo: String, notas: String) = viewModelScope.launch {
        val stockActual = _state.value.producto?.stockActual ?: 0.0
        when {
            cantidad <= 0 -> { _state.value = _state.value.copy(error = "La cantidad debe ser mayor a 0"); return@launch }
            cantidad > stockActual -> { _state.value = _state.value.copy(error = "No hay suficiente stock (disponible: $stockActual)"); return@launch }
        }
        _state.value = _state.value.copy(isSaving = true, error = null)
        try {
            ApiClient.service.registrarSalida(SalidaInventario(productoId, cantidad, motivo, notas.ifBlank { null }))
            _state.value = _state.value.copy(isSaving = false, success = true)
        } catch (e: Exception) {
            _state.value = _state.value.copy(isSaving = false, error = "Error: ${e.message}")
        }
    }
}

// ─── Entrada Stock ViewModel ─────────────────────────────────────────────────
data class EntradaStockState(
    val isLoading: Boolean   = true,
    val isSaving:  Boolean   = false,
    val error:     String?   = null,
    val success:   Boolean   = false,
    val producto:  Producto? = null,
)

class EntradaStockViewModel(app: Application) : AndroidViewModel(app) {
    private val _state = MutableStateFlow(EntradaStockState())
    val state = _state.asStateFlow()

    fun init(productoId: Int) = viewModelScope.launch {
        try {
            val p = ApiClient.service.getProducto(productoId).body()
            _state.value = EntradaStockState(isLoading = false, producto = p)
        } catch (e: Exception) {
            _state.value = EntradaStockState(isLoading = false, error = "Error: ${e.message}")
        }
    }

    fun registrar(productoId: Int, cantidad: Double, motivo: String, notas: String) = viewModelScope.launch {
        if (cantidad <= 0) { _state.value = _state.value.copy(error = "La cantidad debe ser mayor a 0"); return@launch }
        _state.value = _state.value.copy(isSaving = true, error = null)
        try {
            ApiClient.service.registrarEntrada(EntradaInventario(productoId, cantidad, motivo, notas.ifBlank { null }))
            _state.value = _state.value.copy(isSaving = false, success = true)
        } catch (e: Exception) {
            _state.value = _state.value.copy(isSaving = false, error = "Error: ${e.message}")
        }
    }
}
