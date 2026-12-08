package com.example.aceroswecorp

import java.time.YearMonth
import java.time.ZoneId
import kotlin.math.roundToInt

internal fun totalAprobadoDelMes(
    cotizaciones: List<Cotizacion>,
    mes: YearMonth,
    zona: ZoneId
): Double? {
    if (cotizaciones.isEmpty()) return null
    return cotizaciones
        .filter { it.estado.equals("aprobada", ignoreCase = true) }
        .filter { cotizacion ->
            val creada = cotizacion.creadoEn?.toDate()?.toInstant()
            creada != null && YearMonth.from(creada.atZone(zona)) == mes
        }
        .sumOf(Cotizacion::total)
}

internal fun cantidadVigentes(cotizaciones: List<Cotizacion>): Int =
    cotizaciones.count { it.estado.equals("pendiente", ignoreCase = true) }

internal fun porcentajeConversion(cotizaciones: List<Cotizacion>): Int? {
    if (cotizaciones.isEmpty()) return null
    val aprobadas = cotizaciones.count { it.estado.equals("aprobada", ignoreCase = true) }
    return (aprobadas * 100.0 / cotizaciones.size).roundToInt()
}

internal fun Cotizacion.coincideCon(texto: String): Boolean {
    val termino = texto.trim().lowercase().removePrefix("cot-")
    return termino.isBlank() || cliente.lowercase().contains(termino) ||
        id.lowercase().contains(termino) || vendedorUid.lowercase().contains(termino)
}
