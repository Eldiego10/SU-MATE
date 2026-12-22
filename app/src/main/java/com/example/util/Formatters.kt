package com.example.util

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone
import kotlin.math.roundToInt

object Formatters {
    private val arLocale = Locale("es", "AR")

    fun formatPesos(amount: Double): String {
        val nf = NumberFormat.getNumberInstance(arLocale).apply {
            minimumFractionDigits = 0
            maximumFractionDigits = 2
        }
        return "$${nf.format(amount)}"
    }

    fun formatPuntos(puntos: Int): String {
        val nf = NumberFormat.getIntegerInstance(arLocale)
        return nf.format(puntos)
    }

    fun formatReglaLegible(reglaPuntos: Double): String {
        if (reglaPuntos <= 0.0) return "Sin regla configurada"
        val pesosPorPunto = 1.0 / reglaPuntos
        return if (reglaPuntos >= 1.0) {
            val pts = if (reglaPuntos == reglaPuntos.toInt().toDouble()) {
                reglaPuntos.toInt().toString()
            } else {
                String.format(arLocale, "%.2f", reglaPuntos)
            }
            "$pts pt${if (reglaPuntos > 1.0) "s" else ""} por cada $1"
        } else if (pesosPorPunto >= 1.0) {
            "1 pt cada ${formatPesos(pesosPorPunto.roundToInt().toDouble())}"
        } else {
            String.format(arLocale, "%.4f pts por $1", reglaPuntos)
        }
    }

    fun formatFechaArgentina(isoDate: String?): String {
        if (isoDate.isNullOrBlank()) return "Sin fecha"
        val patterns = listOf(
            "yyyy-MM-dd'T'HH:mm:ss.SSSSSSXXX",
            "yyyy-MM-dd'T'HH:mm:ss.SSSXXX",
            "yyyy-MM-dd'T'HH:mm:ssXXX",
            "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
            "yyyy-MM-dd'T'HH:mm:ss'Z'",
            "yyyy-MM-dd HH:mm:ss",
            "yyyy-MM-dd",
        )
        for (pattern in patterns) {
            try {
                val parser = SimpleDateFormat(pattern, Locale.US).apply {
                    if (pattern.endsWith("'Z'") || !pattern.contains("XXX")) {
                        timeZone = TimeZone.getTimeZone("UTC")
                    }
                }
                val parsed = parser.parse(isoDate)
                if (parsed != null) {
                    val output = SimpleDateFormat("dd/MM/yyyy · HH:mm", arLocale).apply {
                        timeZone = TimeZone.getTimeZone("America/Argentina/Buenos_Aires")
                    }
                    return output.format(parsed)
                }
            } catch (_: Exception) {
                // try next pattern
            }
        }
        return isoDate.take(16).replace("T", " · ")
    }
}
