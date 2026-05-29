package com.example.ferreterakeilita.data.api.models

import com.google.gson.annotations.SerializedName

// ─── AUTH ────────────────────────────────────────────────────────────────────
data class TokenResponse(
    @SerializedName("access_token") val accessToken: String,
    @SerializedName("token_type")   val tokenType: String,
    val usuario: UsuarioOut,
)

data class UsuarioOut(
    val id:       Int,
    val nombre:   String,
    val username: String,
    val rol:      String,
    val activo:   Boolean,
)

data class UsuarioCreate(
    val nombre:   String,
    val username: String,
    val password: String,
    val rol:      String = "usuario",
)

data class UsuarioUpdate(
    val nombre:   String?  = null,
    val rol:      String?  = null,
    val activo:   Boolean? = null,
    val password: String?  = null,
)

// ─── INVENTARIO ───────────────────────────────────────────────────────────────
data class Categoria(
    val id:          Int,
    val nombre:      String,
    val descripcion: String?,
)

data class Proveedor(
    val id:        Int,
    val nombre:    String,
    val telefono:  String?,
    val correo:    String?,
    val direccion: String?,
    val activo:    Boolean,
)

data class Producto(
    val id:                          Int,
    val codigo:                      String?,
    val nombre:                      String,
    val descripcion:                 String?,
    @SerializedName("categoria_id")  val categoriaId: Int?,
    @SerializedName("proveedor_id")  val proveedorId: Int?,
    @SerializedName("precio_compra") val precioCompra: Double,
    @SerializedName("precio_venta")  val precioVenta: Double,
    @SerializedName("stock_actual")  val stockActual: Double,
    @SerializedName("stock_minimo")  val stockMinimo: Double,
    @SerializedName("unidad_medida") val unidadMedida: String,
    val activo:                      Boolean,
    @SerializedName("created_at")    val createdAt: String,
    @SerializedName("updated_at")    val updatedAt: String,
)

data class ProductoCreate(
    val nombre:                      String,
    val codigo:                      String?  = null,
    val descripcion:                 String?  = null,
    @SerializedName("categoria_id")  val categoriaId: Int? = null,
    @SerializedName("precio_compra") val precioCompra: Double = 0.0,
    @SerializedName("precio_venta")  val precioVenta: Double = 0.0,
    @SerializedName("stock_actual")  val stockActual: Double = 0.0,
    @SerializedName("stock_minimo")  val stockMinimo: Double = 0.0,
    @SerializedName("unidad_medida") val unidadMedida: String = "unidad",
)

data class ProductoUpdate(
    val nombre:                      String?  = null,
    val codigo:                      String?  = null,
    val descripcion:                 String?  = null,
    @SerializedName("categoria_id")  val categoriaId: Int? = null,
    @SerializedName("precio_compra") val precioCompra: Double? = null,
    @SerializedName("precio_venta")  val precioVenta: Double? = null,
    @SerializedName("stock_minimo")  val stockMinimo: Double? = null,
    @SerializedName("unidad_medida") val unidadMedida: String? = null,
    val activo:                      Boolean? = null,
)

data class EntradaInventario(
    @SerializedName("producto_id") val productoId: Int,
    val cantidad: Double,
    val motivo:   String = "compra",
    val notas:    String? = null,
)

data class SalidaInventario(
    @SerializedName("producto_id") val productoId: Int,
    val cantidad: Double,
    val motivo:   String = "merma",
    val notas:    String? = null,
)

data class MovimientoInventario(
    val id:                            Int,
    @SerializedName("producto_id")     val productoId: Int,
    val tipo:                          String,
    val cantidad:                      Double,
    @SerializedName("stock_antes")     val stockAntes: Double,
    @SerializedName("stock_despues")   val stockDespues: Double,
    val motivo:                        String,
    val notas:                         String?,
    @SerializedName("usuario_id")      val usuarioId: Int?,
    val fecha:                         String,
)

// ─── CLIENTES ────────────────────────────────────────────────────────────────
data class Cliente(
    val id:        Int,
    val nombre:    String,
    val telefono:  String?,
    val correo:    String?,
    val direccion: String?,
    val activo:    Boolean,
)

data class ClienteCreate(
    val nombre:    String,
    val telefono:  String? = null,
    val correo:    String? = null,
    val direccion: String? = null,
)

data class ClienteUpdate(
    val nombre:    String?  = null,
    val telefono:  String?  = null,
    val correo:    String?  = null,
    val direccion: String?  = null,
    val activo:    Boolean? = null,
)

// ─── VENTAS ──────────────────────────────────────────────────────────────────
data class DetalleVenta(
    val id:                              Int,
    @SerializedName("venta_id")          val ventaId: Int,
    @SerializedName("producto_id")       val productoId: Int,
    val cantidad:                        Double,
    @SerializedName("precio_unitario")   val precioUnitario: Double,
    val descuento:                       Double,
    val subtotal:                        Double,
)

data class Venta(
    val id:                          Int,
    val fecha:                       String,
    @SerializedName("cliente_id")    val clienteId: Int?,
    @SerializedName("usuario_id")    val usuarioId: Int,
    val subtotal:                    Double,
    val descuento:                   Double,
    val total:                       Double,
    @SerializedName("metodo_pago")   val metodoPago: String,
    val estado:                      String,
    val notas:                       String?,
    val items:                       List<DetalleVenta>,
)

data class DetalleVentaCreate(
    @SerializedName("producto_id")      val productoId: Int,
    val cantidad:                       Double,
    @SerializedName("precio_unitario")  val precioUnitario: Double,
    val descuento:                      Double = 0.0,
)

data class VentaCreate(
    @SerializedName("cliente_id")  val clienteId: Int? = null,
    @SerializedName("metodo_pago") val metodoPago: String,
    val descuento:                 Double = 0.0,
    val notas:                     String? = null,
    val items:                     List<DetalleVentaCreate>,
)

// ─── GASTOS ──────────────────────────────────────────────────────────────────
data class CategoriaGasto(
    val id:     Int,
    val nombre: String,
)

data class Gasto(
    val id:                          Int,
    val fecha:                       String,
    val descripcion:                 String,
    @SerializedName("categoria_id")  val categoriaId: Int,
    val monto:                       Double,
    @SerializedName("metodo_pago")   val metodoPago: String,
    @SerializedName("proveedor_id")  val proveedorId: Int?,
    val comprobante:                 String?,
    val notas:                       String?,
    @SerializedName("usuario_id")    val usuarioId: Int,
)

data class GastoCreate(
    val descripcion:                 String,
    @SerializedName("categoria_id")  val categoriaId: Int,
    val monto:                       Double,
    @SerializedName("metodo_pago")   val metodoPago: String = "efectivo",
    val comprobante:                 String? = null,
    val notas:                       String? = null,
    val fecha:                       String? = null,
)

// ─── CUENTAS POR COBRAR ───────────────────────────────────────────────────────
data class PagoCuenta(
    val id:                          Int,
    @SerializedName("cuenta_id")     val cuentaId: Int,
    @SerializedName("fecha_pago")    val fechaPago: String,
    val monto:                       Double,
    @SerializedName("metodo_pago")   val metodoPago: String,
    val notas:                       String?,
)

data class CuentaCobrar(
    val id:                              Int,
    @SerializedName("cliente_id")        val clienteId: Int,
    @SerializedName("venta_id")          val ventaId: Int?,
    val descripcion:                     String,
    @SerializedName("monto_total")       val montoTotal: Double,
    @SerializedName("monto_pagado")      val montoPagado: Double,
    @SerializedName("saldo_pendiente")   val saldoPendiente: Double,
    @SerializedName("fecha_credito")     val fechaCredito: String,
    @SerializedName("fecha_vencimiento") val fechaVencimiento: String?,
    val estado:                          String,
    val notas:                           String?,
    val pagos:                           List<PagoCuenta>,
)

data class PagoCuentaCreate(
    val monto:                       Double,
    @SerializedName("metodo_pago")   val metodoPago: String = "efectivo",
    val notas:                       String? = null,
)

// ─── REPORTES ────────────────────────────────────────────────────────────────
data class ResumenFinanciero(
    val periodo:                         Map<String, String>,
    @SerializedName("total_ventas")      val totalVentas: Double,
    @SerializedName("total_gastos")      val totalGastos: Double,
    @SerializedName("ganancia_neta")     val gananciaNeta: Double,
    @SerializedName("cantidad_ventas")   val cantidadVentas: Int,
    @SerializedName("cuentas_pendientes") val cuentasPendientes: Double,
)

data class ProductoMasVendido(
    @SerializedName("producto_id")    val productoId: Int,
    val nombre:                       String,
    @SerializedName("unidad_medida")  val unidadMedida: String,
    @SerializedName("total_vendido")  val totalVendido: Double,
    @SerializedName("total_ingresos") val totalIngresos: Double,
)

data class ReporteInventario(
    @SerializedName("total_productos_activos") val totalProductosActivos: Int,
    @SerializedName("productos_stock_bajo")    val productosStockBajo: Int,
    @SerializedName("valor_inventario")        val valorInventario: Double,
    @SerializedName("alertas_stock")           val alertasStock: List<AlertaStock>,
)

data class AlertaStock(
    val id:                          Int,
    val nombre:                      String,
    @SerializedName("stock_actual")  val stockActual: Double,
    @SerializedName("stock_minimo")  val stockMinimo: Double,
    @SerializedName("unidad_medida") val unidadMedida: String,
)

data class GastoPorCategoria(
    val categoria: String,
    val total:     Double,
    val cantidad:  Int,
)
