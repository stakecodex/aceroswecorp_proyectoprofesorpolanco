package com.example.aceroswecorp

import java.time.YearMonth
import java.time.ZoneId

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
