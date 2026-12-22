package com.example.data

import com.squareup.moshi.FromJson
import com.squareup.moshi.Json
import com.squareup.moshi.JsonQualifier
import com.squareup.moshi.JsonReader
import com.squareup.moshi.JsonWriter
import com.squareup.moshi.ToJson

@Retention(AnnotationRetention.RUNTIME)
@Target(
    AnnotationTarget.PROPERTY,
    AnnotationTarget.FIELD,
    AnnotationTarget.VALUE_PARAMETER,
    AnnotationTarget.FUNCTION,
)
@JsonQualifier
annotation class FlexibleId

/**
 * Permite leer columnas `id` o claves foráneas desde Supabase tanto si son
 * `bigint`/`integer` como si son `uuid`/`text`.
 */
class FlexibleIdAdapter {
    @FromJson
    @FlexibleId
    fun fromJson(reader: JsonReader): String {
        return when (reader.peek()) {
            JsonReader.Token.STRING -> reader.nextString()
            JsonReader.Token.NUMBER -> {
                val raw = reader.nextString()
                if (raw.endsWith(".0")) raw.dropLast(2) else raw
            }
            JsonReader.Token.NULL -> {
                reader.nextNull<Unit>()
                ""
            }
            else -> reader.nextString()
        }
    }

    @ToJson
    fun toJson(writer: JsonWriter, @FlexibleId value: String) {
        writer.value(value)
    }
}

data class Comercio(
    @FlexibleId val id: String = "",
    val nombre: String = "",
    val rubro: String = "",
    @Json(name = "regla_puntos") val reglaPuntos: Double = 0.01,
    val activo: Boolean = true,
    @Json(name = "clave_admin") val claveAdmin: String = "",
)

data class ComercioInsert(
    val nombre: String,
    val rubro: String,
    @Json(name = "regla_puntos") val reglaPuntos: Double,
    val activo: Boolean = true,
    @Json(name = "clave_admin") val claveAdmin: String,
)

data class ComercioActivoPatch(
    val activo: Boolean,
)

data class Cliente(
    @FlexibleId val id: String = "",
    val nombre: String = "",
    val telefono: String = "",
)

data class ClienteInsert(
    val nombre: String,
    val telefono: String,
)

data class Billetera(
    @FlexibleId val id: String = "",
    @FlexibleId @Json(name = "cliente_id") val clienteId: String = "",
    @FlexibleId @Json(name = "comercio_id") val comercioId: String = "",
    val puntos: Int = 0,
)

data class BilleteraInsert(
    @Json(name = "cliente_id") val clienteId: Any,
    @Json(name = "comercio_id") val comercioId: Any,
    val puntos: Int = 0,
)

data class BilleteraPuntosPatch(
    val puntos: Int,
)

data class Premio(
    @FlexibleId val id: String = "",
    @FlexibleId @Json(name = "comercio_id") val comercioId: String = "",
    val nombre: String = "",
    val descripcion: String? = null,
    @Json(name = "puntos_requeridos") val puntosRequeridos: Int = 0,
    val activo: Boolean = true,
)

data class PremioInsert(
    @Json(name = "comercio_id") val comercioId: Any,
    val nombre: String,
    val descripcion: String,
    @Json(name = "puntos_requeridos") val puntosRequeridos: Int,
    val activo: Boolean = true,
)

data class PremioActivoPatch(
    val activo: Boolean,
)

data class Movimiento(
    @FlexibleId val id: String = "",
    @FlexibleId @Json(name = "comercio_id") val comercioId: String = "",
    @FlexibleId @Json(name = "cliente_id") val clienteId: String = "",
    val tipo: String = "",
    val puntos: Int = 0,
    @Json(name = "monto_compra") val montoCompra: Double? = null,
    val fecha: String? = null,
)

data class MovimientoInsert(
    @Json(name = "comercio_id") val comercioId: Any,
    @Json(name = "cliente_id") val clienteId: Any,
    val tipo: String,
    val puntos: Int,
    @Json(name = "monto_compra") val montoCompra: Double?,
    val fecha: String,
)

data class ComercioMetrica(
    val comercio: Comercio,
    val totalClientes: Int,
    val totalPuntosEntregados: Int,
)

data class ComprobanteWhatsApp(
    val clienteNombre: String,
    val clienteTelefono: String,
    val comercioNombre: String,
    val puntosSumados: Int,
    val montoCompra: Double,
    val saldoTotal: Int,
)

/**
 * Si el id de Supabase es puramente numérico (bigint/serial), se envía como Long;
 * en caso contrario se envía como String (uuid/text).
 */
fun String.toSupabaseKey(): Any = this.toLongOrNull() ?: this
