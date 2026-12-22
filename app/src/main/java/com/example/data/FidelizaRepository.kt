package com.example.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.floor

class SupabaseNotConfiguredException : Exception(
    "Falta configurar SUPABASE_URL y SUPABASE_ANON_KEY en el panel de Secrets de AI Studio."
)

class FidelizaRepository(
    private val api: SupabaseApi? = SupabaseConfig.createApi(),
) {
    val isConfigured: Boolean
        get() = api != null

    private fun requireApi(): SupabaseApi = api ?: throw SupabaseNotConfiguredException()

    private suspend fun <T> safeCall(block: suspend (SupabaseApi) -> T): Result<T> =
        withContext(Dispatchers.IO) {
            try {
                Result.success(block(requireApi()))
            } catch (e: SupabaseNotConfiguredException) {
                Result.failure(e)
            } catch (e: HttpException) {
                val msg = when (e.code()) {
                    401, 403 -> "Sin permisos en Supabase (${e.code()}). Revisá tu ANON_KEY y las políticas RLS."
                    404 -> "No se encontró la tabla en Supabase (404). Verificá el esquema."
                    409 -> "Ya existe un registro con esos datos."
                    else -> "Error del servidor (${e.code()}). Intentá de nuevo en un momento."
                }
                Result.failure(Exception(msg, e))
            } catch (e: IOException) {
                Result.failure(Exception("Sin conexión a internet. Verificá tu señal e intentá de nuevo.", e))
            } catch (e: Exception) {
                Result.failure(Exception(e.message ?: "Ocurrió un error inesperado.", e))
            }
        }

    // --- Comercios ---
    suspend fun fetchComerciosActivos(): Result<List<Comercio>> = safeCall { client ->
        client.getComercios(activoFilter = "eq.true", order = "nombre.asc")
    }

    suspend fun fetchTodosComercios(): Result<List<Comercio>> = safeCall { client ->
        client.getComercios(order = "nombre.asc")
    }

    suspend fun crearComercio(
        nombre: String,
        rubro: String,
        reglaPuntos: Double,
        claveAdmin: String,
    ): Result<Comercio> = safeCall { client ->
        val created = client.createComercio(
            body = ComercioInsert(
                nombre = nombre.trim(),
                rubro = rubro.trim(),
                reglaPuntos = reglaPuntos,
                activo = true,
                claveAdmin = claveAdmin.trim(),
            )
        )
        created.firstOrNull() ?: throw Exception("No se pudo crear el comercio.")
    }

    suspend fun cambiarEstadoComercio(comercioId: String, activo: Boolean): Result<Comercio> =
        safeCall { client ->
            val updated = client.updateComercioActivo(
                idFilter = "eq.$comercioId",
                body = ComercioActivoPatch(activo = activo),
            )
            updated.firstOrNull() ?: throw Exception("No se pudo actualizar el comercio.")
        }

    // --- Clientes ---
    suspend fun ingresarOCrearCliente(nombre: String, telefono: String): Result<Cliente> =
        safeCall { client ->
            val cleanPhone = telefono.filter { it.isDigit() || it == '+' }.trim()
            val cleanName = nombre.trim()
            val existing = client.findClienteByTelefono(telefonoFilter = "eq.$cleanPhone")
            if (existing.isNotEmpty()) {
                existing.first()
            } else {
                val created = client.createCliente(
                    body = ClienteInsert(nombre = cleanName, telefono = cleanPhone)
                )
                created.firstOrNull() ?: throw Exception("No se pudo registrar el cliente.")
            }
        }

    suspend fun crearClienteRapido(nombre: String, telefono: String): Result<Cliente> =
        ingresarOCrearCliente(nombre, telefono)

    suspend fun buscarClientePorId(id: String): Result<Cliente?> = safeCall { client ->
        val cleanId = id.trim()
        if (cleanId.isEmpty()) return@safeCall null
        client.findClienteById(idFilter = "eq.$cleanId").firstOrNull()
    }

    suspend fun buscarClientes(query: String): Result<List<Cliente>> = safeCall { client ->
        val sanitized = query.trim().replace(",", "").replace("(", "").replace(")", "")
        if (sanitized.isEmpty()) {
            client.getClientes().take(25)
        } else {
            client.searchClientes(
                orFilter = "(nombre.ilike.*$sanitized*,telefono.ilike.*$sanitized*)"
            )
        }
    }

    suspend fun fetchTodosClientes(): Result<List<Cliente>> = safeCall { client ->
        client.getClientes()
    }

    // --- Billeteras ---
    suspend fun obtenerOCrearBilletera(clienteId: String, comercioId: String): Result<Billetera> =
        safeCall { client ->
            val existing = client.getBilleteras(
                clienteIdFilter = "eq.$clienteId",
                comercioIdFilter = "eq.$comercioId",
            )
            if (existing.isNotEmpty()) {
                existing.first()
            } else {
                val created = client.createBilletera(
                    body = BilleteraInsert(
                        clienteId = clienteId.toSupabaseKey(),
                        comercioId = comercioId.toSupabaseKey(),
                        puntos = 0,
                    )
                )
                created.firstOrNull() ?: throw Exception("No se pudo crear la billetera.")
            }
        }

    // --- Premios ---
    suspend fun fetchPremios(comercioId: String, soloActivos: Boolean): Result<List<Premio>> =
        safeCall { client ->
            client.getPremios(
                comercioIdFilter = "eq.$comercioId",
                activoFilter = if (soloActivos) "eq.true" else null,
                order = "puntos_requeridos.asc",
            )
        }

    suspend fun crearPremio(
        comercioId: String,
        nombre: String,
        descripcion: String,
        puntosRequeridos: Int,
    ): Result<Premio> = safeCall { client ->
        val created = client.createPremio(
            body = PremioInsert(
                comercioId = comercioId.toSupabaseKey(),
                nombre = nombre.trim(),
                descripcion = descripcion.trim(),
                puntosRequeridos = puntosRequeridos,
                activo = true,
            )
        )
        created.firstOrNull() ?: throw Exception("No se pudo crear el premio.")
    }

    suspend fun cambiarEstadoPremio(premioId: String, activo: Boolean): Result<Premio> =
        safeCall { client ->
            val updated = client.updatePremioActivo(
                idFilter = "eq.$premioId",
                body = PremioActivoPatch(activo = activo),
            )
            updated.firstOrNull() ?: throw Exception("No se pudo actualizar el premio.")
        }

    // --- Puntos & Movimientos ---
    suspend fun sumarPuntos(
        comercio: Comercio,
        cliente: Cliente,
        billetera: Billetera,
        montoCompra: Double,
    ): Result<Pair<Billetera, Int>> = safeCall { client ->
        val puntosGanados = calcularPuntos(montoCompra, comercio.reglaPuntos)
        if (puntosGanados <= 0) {
            throw Exception("El monto debe generar al menos 1 punto con la regla actual.")
        }
        val nuevoSaldo = billetera.puntos + puntosGanados
        val updated = client.updateBilleteraPuntos(
            idFilter = "eq.${billetera.id}",
            body = BilleteraPuntosPatch(puntos = nuevoSaldo),
        ).firstOrNull() ?: billetera.copy(puntos = nuevoSaldo)

        client.createMovimiento(
            body = MovimientoInsert(
                comercioId = comercio.id.toSupabaseKey(),
                clienteId = cliente.id.toSupabaseKey(),
                tipo = "carga",
                puntos = puntosGanados,
                montoCompra = montoCompra,
                fecha = nowIsoUtc(),
            )
        )
        updated to puntosGanados
    }

    suspend fun canjearPremio(
        comercio: Comercio,
        cliente: Cliente,
        billetera: Billetera,
        premio: Premio,
    ): Result<Billetera> = safeCall { client ->
        if (billetera.puntos < premio.puntosRequeridos) {
            throw Exception("El cliente no tiene puntos suficientes para este premio.")
        }
        val nuevoSaldo = billetera.puntos - premio.puntosRequeridos
        val updated = client.updateBilleteraPuntos(
            idFilter = "eq.${billetera.id}",
            body = BilleteraPuntosPatch(puntos = nuevoSaldo),
        ).firstOrNull() ?: billetera.copy(puntos = nuevoSaldo)

        client.createMovimiento(
            body = MovimientoInsert(
                comercioId = comercio.id.toSupabaseKey(),
                clienteId = cliente.id.toSupabaseKey(),
                tipo = "canje",
                puntos = premio.puntosRequeridos,
                montoCompra = null,
                fecha = nowIsoUtc(),
            )
        )
        updated
    }

    suspend fun fetchMovimientosComercio(comercioId: String): Result<List<Movimiento>> =
        safeCall { client ->
            client.getMovimientos(
                comercioIdFilter = "eq.$comercioId",
                order = "fecha.desc",
                limit = 200,
            )
        }

    // --- Métricas Admin ---
    suspend fun fetchMetricasAdmin(): Result<List<ComercioMetrica>> = safeCall { client ->
        val comercios = client.getComercios(order = "nombre.asc")
        val billeteras = client.getBilleteras()
        val movimientos = client.getMovimientos(limit = 1000)

        comercios.map { comercio ->
            val clientesCount = billeteras
                .filter { it.comercioId == comercio.id }
                .map { it.clienteId }
                .toSet()
                .size
            val puntosEntregados = movimientos
                .filter {
                    it.comercioId == comercio.id &&
                        it.tipo.lowercase(Locale.ROOT).contains("carga")
                }
                .sumOf { it.puntos.coerceAtLeast(0) }
            ComercioMetrica(
                comercio = comercio,
                totalClientes = clientesCount,
                totalPuntosEntregados = puntosEntregados,
            )
        }
    }

    companion object {
        fun calcularPuntos(monto: Double, reglaPuntos: Double): Int {
            if (monto <= 0.0 || reglaPuntos <= 0.0) return 0
            return floor(monto * reglaPuntos).toInt()
        }

        fun nowIsoUtc(): String {
            val fmt = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US)
            fmt.timeZone = TimeZone.getTimeZone("UTC")
            return fmt.format(Date())
        }
    }
}
