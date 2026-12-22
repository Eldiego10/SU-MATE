package com.example.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import com.example.data.ComprobanteWhatsApp

object WhatsAppHelper {

    fun normalizePhoneForWhatsApp(rawPhone: String): String {
        val digits = rawPhone.filter { it.isDigit() }
        if (digits.isEmpty()) return ""
        return when {
            digits.startsWith("549") -> digits
            digits.startsWith("54") && digits.length >= 12 -> digits
            digits.startsWith("0") -> "549${digits.drop(1)}"
            digits.length == 10 -> "549$digits"
            else -> digits
        }
    }

    fun openReceipt(context: Context, comprobante: ComprobanteWhatsApp) {
        val phone = normalizePhoneForWhatsApp(comprobante.clienteTelefono)
        val message = buildString {
            append("¡Hola ${comprobante.clienteNombre}! ")
            append("Gracias por tu compra en *${comprobante.comercioNombre}*.\n\n")
            if (comprobante.montoCompra > 0) {
                append("Compra: ${Formatters.formatPesos(comprobante.montoCompra)}\n")
            }
            append("Puntos sumados: *+${Formatters.formatPuntos(comprobante.puntosSumados)} pts*\n")
            append("Tu saldo total: *${Formatters.formatPuntos(comprobante.saldoTotal)} pts*\n\n")
            append("Seguí sumando y ganá premios con *Fideliza*.")
        }
        val encoded = Uri.encode(message)
        val uri = if (phone.isNotEmpty()) {
            Uri.parse("https://wa.me/$phone?text=$encoded")
        } else {
            Uri.parse("https://wa.me/?text=$encoded")
        }
        try {
            val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(
                context,
                "No pudimos abrir WhatsApp en este dispositivo.",
                Toast.LENGTH_SHORT,
            ).show()
        }
    }
}
