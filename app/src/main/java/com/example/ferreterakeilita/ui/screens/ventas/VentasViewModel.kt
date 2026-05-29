package com.example.ferreterakeilita.ui.screens.ventas

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ferreterakeilita.data.api.ApiClient
import com.example.ferreterakeilita.data.api.models.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate

data class VentasUiState(
    val isLoading:  Boolean      = true,
    val ventas:     List<Venta>  = emptyList(),
    val error:      String?      = null,
    val fechaDesde: String       = LocalDate.now().withDayOfMonth(1).toString(),
    val fechaHasta: String       = LocalDate.now().toString(),
)

class VentasViewModel(app: Application) : AndroidViewModel(app) {
    private val _state = MutableStateFlow(VentasUiState())
    val state = _state.asStateFlow()

    init { load() }

    fun load() = viewModelScope.launch {
        _state.value = _state.value.copy(isLoading = true, error = null)
        try {
            val ventas = ApiClient.service.getVentas(
                fechaDesde = _state.value.fechaDesde,
                fechaHasta = _state.value.fechaHasta,
            ).body() ?: emptyList()
            _state.value = _state.value.copy(isLoading = false, ventas = ventas)
        } catch (e: Exception) {
            _state.value = _state.value.copy(isLoading = false, error = "Error al cargar: ${e.message}")
        }
    }

    fun anular(ventaId: Int) = viewModelScope.launch {
        try {
            ApiClient.service.anularVenta(ventaId)
            load()
        } catch (e: Exception) {
            _state.value = _state.value.copy(error = "Error al anular: ${e.message}")
        }
    }
}

// ─── Nueva Venta ─────────────────────────────────────────────────────────────

data class ItemCarrito(
    val producto:       Producto,
    val cantidad:       Double,
    val precioUnitario: Double,
    val descuento:      Double = 0.0,
) {
    val subtotal get() = maxOf(precioUnitario - descuento, 0.0) * cantidad
}

data class NuevaVentaState(
    val isLoading:  Boolean            = true,
    val isSaving:   Boolean            = false,
    val error:      String?            = null,
    val success:    Boolean            = false,
    val productos:  List<Producto>     = emptyList(),
    val clientes:   List<Cliente>      = emptyList(),
    val carrito:    List<ItemCarrito>  = emptyList(),
    val metodoPago: String             = "efectivo",
    val clienteId:  Int?               = null,
    val notas:      String             = "",
    val query:      String             = "",
) {
    val total get() = carrito.sumOf { it.subtotal }
}

class NuevaVentaViewModel(app: Application) : AndroidViewModel(app) {
    private val _state = MutableStateFlow(NuevaVentaState())
    val state = _state.asStateFlow()

    init {
        viewModelScope.launch {
            try {
                val prods    = ApiClient.service.getProductos(soloActivos = true).body() ?: emptyList()
                val clientes = ApiClient.service.getClientes().body() ?: emptyList()
                _state.value = _state.value.copy(isLoading = false, productos = prods, clientes = clientes)
            } catch (e: Exception) {
                _state.value = _state.value.copy(isLoading = false, error = "Error: ${e.message}")
            }
        }
    }

    fun search(q: String) { _state.value = _state.value.copy(query = q) }

    val productosFiltrados get() = _state.value.productos.filter { p ->
        val q = _state.value.query.trim()
        q.isBlank() || p.nombre.contains(q, ignoreCase = true) || p.codigo?.contains(q, ignoreCase = true) == true
    }

    fun addToCarrito(producto: Producto) {
        val carrito = _state.value.carrito.toMutableList()
        val idx = carrito.indexOfFirst { it.producto.id == producto.id }
        val cantActual = if (idx >= 0) carrito[idx].cantidad else 0.0
        if (cantActual >= producto.stockActual) {
            _state.value = _state.value.copy(error = "Stock insuficiente para \"${producto.nombre}\"")
            return
        }
        if (idx >= 0) {
            carrito[idx] = carrito[idx].copy(cantidad = carrito[idx].cantidad + 1)
        } else {
            carrito.add(ItemCarrito(producto, 1.0, producto.precioVenta))
        }
        _state.value = _state.value.copy(carrito = carrito)
    }

    fun removeFromCarrito(productoId: Int) {
        _state.value = _state.value.copy(
            carrito = _state.value.carrito.filter { it.producto.id != productoId }
        )
    }

    fun updateCantidad(productoId: Int, cantidad: Double) {
        if (cantidad <= 0) { removeFromCarrito(productoId); return }
        val producto = _state.value.productos.find { it.id == productoId }
        if (producto != null && cantidad > producto.stockActual) {
            _state.value = _state.value.copy(
                error = "Stock insuficiente: máximo ${producto.stockActual} ${producto.unidadMedida}"
            )
            return
        }
        _state.value = _state.value.copy(
            carrito = _state.value.carrito.map {
                if (it.producto.id == productoId) it.copy(cantidad = cantidad) else it
            }
        )
    }

    fun clearError() { _state.value = _state.value.copy(error = null) }

    fun setMetodoPago(m: String) { _state.value = _state.value.copy(metodoPago = m) }
    fun setCliente(id: Int?)     { _state.value = _state.value.copy(clienteId = id) }
    fun setNotas(n: String)      { _state.value = _state.value.copy(notas = n) }

    fun submit() = viewModelScope.launch {
        val s = _state.value
        if (s.carrito.isEmpty()) {
            _state.value = s.copy(error = "Agrega al menos un producto")
            return@launch
        }
        if (s.metodoPago == "credito" && s.clienteId == null) {
            _state.value = s.copy(error = "Selecciona un cliente para ventas a crédito")
            return@launch
        }
        _state.value = s.copy(isSaving = true, error = null)
        try {
            ApiClient.service.createVenta(
                VentaCreate(
                    clienteId  = s.clienteId,
                    metodoPago = s.metodoPago,
                    notas      = s.notas.ifBlank { null },
                    items      = s.carrito.map {
                        DetalleVentaCreate(it.producto.id, it.cantidad, it.precioUnitario, it.descuento)
                    },
                )
            )
            _state.value = _state.value.copy(isSaving = false, success = true)
        } catch (e: Exception) {
            _state.value = _state.value.copy(isSaving = false, error = "Error: ${e.message}")
        }
    }
}
