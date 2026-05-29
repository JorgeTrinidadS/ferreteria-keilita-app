package com.example.ferreterakeilita.data.api

import com.example.ferreterakeilita.data.api.models.*
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    // ─── AUTH ─────────────────────────────────────────────────────────────────
    @FormUrlEncoded
    @POST("auth/login")
    suspend fun login(
        @Field("username") username: String,
        @Field("password") password: String,
    ): Response<TokenResponse>

    // ─── USUARIOS ─────────────────────────────────────────────────────────────
    @GET("usuarios")
    suspend fun getUsuarios(): Response<List<UsuarioOut>>

    @POST("usuarios")
    suspend fun createUsuario(@Body body: UsuarioCreate): Response<UsuarioOut>

    @PUT("usuarios/{id}")
    suspend fun updateUsuario(@Path("id") id: Int, @Body body: UsuarioUpdate): Response<UsuarioOut>

    // ─── CATEGORÍAS ───────────────────────────────────────────────────────────
    @GET("categorias")
    suspend fun getCategorias(): Response<List<Categoria>>

    @POST("categorias")
    suspend fun createCategoria(@Body body: Map<String, String>): Response<Categoria>

    // ─── PROVEEDORES ──────────────────────────────────────────────────────────
    @GET("proveedores")
    suspend fun getProveedores(): Response<List<Proveedor>>

    // ─── PRODUCTOS ────────────────────────────────────────────────────────────
    @GET("productos")
    suspend fun getProductos(
        @Query("q")            query: String?      = null,
        @Query("categoria_id") categoriaId: Int?   = null,
        @Query("solo_activos") soloActivos: Boolean = true,
    ): Response<List<Producto>>

    @GET("productos/alertas/stock-bajo")
    suspend fun getStockBajo(): Response<List<Producto>>

    @GET("productos/{id}")
    suspend fun getProducto(@Path("id") id: Int): Response<Producto>

    @POST("productos")
    suspend fun createProducto(@Body body: ProductoCreate): Response<Producto>

    @PUT("productos/{id}")
    suspend fun updateProducto(@Path("id") id: Int, @Body body: ProductoUpdate): Response<Producto>

    // ─── INVENTARIO MOVIMIENTOS ───────────────────────────────────────────────
    @POST("inventario/entrada")
    suspend fun registrarEntrada(@Body body: EntradaInventario): Response<Any>

    @POST("inventario/salida")
    suspend fun registrarSalida(@Body body: SalidaInventario): Response<Any>

    @GET("inventario/movimientos")
    suspend fun getMovimientos(
        @Query("producto_id") productoId: Int,
    ): Response<List<MovimientoInventario>>

    // ─── CLIENTES ─────────────────────────────────────────────────────────────
    @GET("clientes")
    suspend fun getClientes(): Response<List<Cliente>>

    @POST("clientes")
    suspend fun createCliente(@Body body: ClienteCreate): Response<Cliente>

    @PUT("clientes/{id}")
    suspend fun updateCliente(@Path("id") id: Int, @Body body: ClienteUpdate): Response<Cliente>

    // ─── VENTAS ───────────────────────────────────────────────────────────────
    @GET("ventas")
    suspend fun getVentas(
        @Query("fecha_desde") fechaDesde: String? = null,
        @Query("fecha_hasta") fechaHasta: String? = null,
    ): Response<List<Venta>>

    @POST("ventas")
    suspend fun createVenta(@Body body: VentaCreate): Response<Venta>

    @PUT("ventas/{id}/anular")
    suspend fun anularVenta(@Path("id") id: Int): Response<Venta>

    // ─── GASTOS ───────────────────────────────────────────────────────────────
    @GET("gastos/categorias")
    suspend fun getCategoriasGasto(): Response<List<CategoriaGasto>>

    @GET("gastos")
    suspend fun getGastos(
        @Query("fecha_desde") fechaDesde: String? = null,
        @Query("fecha_hasta") fechaHasta: String? = null,
    ): Response<List<Gasto>>

    @POST("gastos")
    suspend fun createGasto(@Body body: GastoCreate): Response<Gasto>

    @DELETE("gastos/{id}")
    suspend fun deleteGasto(@Path("id") id: Int): Response<Unit>

    // ─── CUENTAS POR COBRAR ───────────────────────────────────────────────────
    @GET("cuentas-cobrar")
    suspend fun getCuentasCobrar(
        @Query("estado") estado: String? = null,
    ): Response<List<CuentaCobrar>>

    @POST("cuentas-cobrar/{id}/pagos")
    suspend fun registrarPago(
        @Path("id") id: Int,
        @Body body: PagoCuentaCreate,
    ): Response<CuentaCobrar>

    // ─── REPORTES ─────────────────────────────────────────────────────────────
    @GET("reportes/resumen")
    suspend fun getResumen(
        @Query("fecha_desde") fechaDesde: String,
        @Query("fecha_hasta") fechaHasta: String,
    ): Response<ResumenFinanciero>

    @GET("reportes/productos-mas-vendidos")
    suspend fun getProductosMasVendidos(
        @Query("fecha_desde") fechaDesde: String,
        @Query("fecha_hasta") fechaHasta: String,
        @Query("limite") limite: Int = 10,
    ): Response<List<ProductoMasVendido>>

    @GET("reportes/inventario")
    suspend fun getReporteInventario(): Response<ReporteInventario>

    @GET("reportes/gastos-por-categoria")
    suspend fun getGastosPorCategoria(
        @Query("fecha_desde") fechaDesde: String,
        @Query("fecha_hasta") fechaHasta: String,
    ): Response<List<GastoPorCategoria>>
}
