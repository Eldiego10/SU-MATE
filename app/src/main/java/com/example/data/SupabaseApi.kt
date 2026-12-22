package com.example.data

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Query

interface SupabaseApi {

    // ----- comercios -----
    @GET("rest/v1/comercios")
    suspend fun getComercios(
        @Query("select") select: String = "*",
        @Query("activo") activoFilter: String? = null,
        @Query("order") order: String = "nombre.asc",
    ): List<Comercio>

    @POST("rest/v1/comercios")
    suspend fun createComercio(
        @Header("Prefer") prefer: String = "return=representation",
        @Body body: ComercioInsert,
    ): List<Comercio>

    @PATCH("rest/v1/comercios")
    suspend fun updateComercioActivo(
        @Header("Prefer") prefer: String = "return=representation",
        @Query("id") idFilter: String,
        @Body body: ComercioActivoPatch,
    ): List<Comercio>

    // ----- clientes -----
    @GET("rest/v1/clientes")
    suspend fun getClientes(
        @Query("select") select: String = "*",
        @Query("order") order: String = "nombre.asc",
    ): List<Cliente>

    @GET("rest/v1/clientes")
    suspend fun findClienteByTelefono(
        @Query("select") select: String = "*",
        @Query("telefono") telefonoFilter: String,
        @Query("limit") limit: Int = 1,
    ): List<Cliente>

    @GET("rest/v1/clientes")
    suspend fun findClienteById(
        @Query("select") select: String = "*",
        @Query("id") idFilter: String,
        @Query("limit") limit: Int = 1,
    ): List<Cliente>

    @GET("rest/v1/clientes")
    suspend fun searchClientes(
        @Query("select") select: String = "*",
        @Query("or") orFilter: String,
        @Query("order") order: String = "nombre.asc",
        @Query("limit") limit: Int = 25,
    ): List<Cliente>

    @POST("rest/v1/clientes")
    suspend fun createCliente(
        @Header("Prefer") prefer: String = "return=representation",
        @Body body: ClienteInsert,
    ): List<Cliente>

    // ----- billeteras -----
    @GET("rest/v1/billeteras")
    suspend fun getBilleteras(
        @Query("select") select: String = "*",
        @Query("comercio_id") comercioIdFilter: String? = null,
        @Query("cliente_id") clienteIdFilter: String? = null,
    ): List<Billetera>

    @POST("rest/v1/billeteras")
    suspend fun createBilletera(
        @Header("Prefer") prefer: String = "return=representation",
        @Body body: BilleteraInsert,
    ): List<Billetera>

    @PATCH("rest/v1/billeteras")
    suspend fun updateBilleteraPuntos(
        @Header("Prefer") prefer: String = "return=representation",
        @Query("id") idFilter: String,
        @Body body: BilleteraPuntosPatch,
    ): List<Billetera>

    // ----- premios -----
    @GET("rest/v1/premios")
    suspend fun getPremios(
        @Query("select") select: String = "*",
        @Query("comercio_id") comercioIdFilter: String,
        @Query("activo") activoFilter: String? = null,
        @Query("order") order: String = "puntos_requeridos.asc",
    ): List<Premio>

    @POST("rest/v1/premios")
    suspend fun createPremio(
        @Header("Prefer") prefer: String = "return=representation",
        @Body body: PremioInsert,
    ): List<Premio>

    @PATCH("rest/v1/premios")
    suspend fun updatePremioActivo(
        @Header("Prefer") prefer: String = "return=representation",
        @Query("id") idFilter: String,
        @Body body: PremioActivoPatch,
    ): List<Premio>

    // ----- movimientos -----
    @GET("rest/v1/movimientos")
    suspend fun getMovimientos(
        @Query("select") select: String = "*",
        @Query("comercio_id") comercioIdFilter: String? = null,
        @Query("order") order: String = "fecha.desc",
        @Query("limit") limit: Int = 200,
    ): List<Movimiento>

    @POST("rest/v1/movimientos")
    suspend fun createMovimiento(
        @Header("Prefer") prefer: String = "return=representation",
        @Body body: MovimientoInsert,
    ): List<Movimiento>
}
