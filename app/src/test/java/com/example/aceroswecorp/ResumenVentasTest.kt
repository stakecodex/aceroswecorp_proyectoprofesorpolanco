package com.example.aceroswecorp

import com.google.firebase.Timestamp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.Instant
import java.time.YearMonth
import java.time.ZoneId
import java.util.Date

class ResumenVentasTest {
    private val zona = ZoneId.of("America/Santiago")
    private val noviembre = YearMonth.of(2026, 11)

    @Test
    fun sinCotizacionesNoHayTotal() {
        assertNull(totalAprobadoDelMes(emptyList(), noviembre, zona))
    }

    @Test
    fun sumaSoloLasAprobadasCreadasEnElMes() {
        val cotizaciones = listOf(
            cotizacion("aprobada", 1000.0, "2026-11-05T12:00:00Z"),
            cotizacion("Aprobada", 500.0, "2026-11-20T12:00:00Z"),
            cotizacion("pendiente", 9000.0, "2026-11-10T12:00:00Z"),
            cotizacion("rechazada", 7000.0, "2026-11-10T12:00:00Z"),
            cotizacion("aprobada", 3000.0, "2026-10-15T12:00:00Z"),
            cotizacion("aprobada", 4000.0, "2025-11-15T12:00:00Z"),
            cotizacion("aprobada", 2000.0, null)
        )

        assertEquals(1500.0, totalAprobadoDelMes(cotizaciones, noviembre, zona)!!, 0.001)
    }

    @Test
    fun usaLaZonaHorariaParaDecidirElMes() {
        val cotizaciones = listOf(cotizacion("aprobada", 800.0, "2026-12-01T01:00:00Z"))

        assertEquals(800.0, totalAprobadoDelMes(cotizaciones, noviembre, zona)!!, 0.001)
    }

    @Test
    fun conCotizacionesPeroSinAprobadasElTotalEsCero() {
        val cotizaciones = listOf(cotizacion("pendiente", 9000.0, "2026-11-10T12:00:00Z"))

        assertEquals(0.0, totalAprobadoDelMes(cotizaciones, noviembre, zona)!!, 0.001)
    }

    private fun cotizacion(estado: String, total: Double, creada: String?) = Cotizacion(
        estado = estado,
        total = total,
        creadoEn = creada?.let { Timestamp(Date.from(Instant.parse(it))) }
    )
}
