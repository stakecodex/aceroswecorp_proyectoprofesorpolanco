package com.example.aceroswecorp

import android.content.res.ColorStateList
import android.text.format.DateUtils
import android.widget.TextView
import androidx.annotation.ColorRes
import androidx.core.content.ContextCompat
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

internal const val SIN_DATO = "—"
internal const val UMBRAL_STOCK_BAJO = 10.0

internal enum class EstiloEtiqueta(@param:ColorRes val fondo: Int, @param:ColorRes val texto: Int) {
    VERDE(R.color.etiqueta_verde_fondo, R.color.etiqueta_verde_texto),
    AMBAR(R.color.etiqueta_ambar_fondo, R.color.etiqueta_ambar_texto),
    ROJA(R.color.etiqueta_roja_fondo, R.color.etiqueta_roja_texto),
    NEUTRA(R.color.etiqueta_neutra_fondo, R.color.etiqueta_neutra_texto)
}

internal fun TextView.aplicarEtiqueta(estilo: EstiloEtiqueta) {
    backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(context, estilo.fondo))
    setTextColor(ContextCompat.getColor(context, estilo.texto))
}

internal fun etiquetaDeEstado(estado: String): EstiloEtiqueta = when (estado.lowercase()) {
    "pendiente" -> EstiloEtiqueta.AMBAR
    "aprobada" -> EstiloEtiqueta.VERDE
    "rechazada" -> EstiloEtiqueta.ROJA
    else -> EstiloEtiqueta.NEUTRA
}

internal fun etiquetaDeStock(stock: Double): EstiloEtiqueta = when {
    stock <= 0.0 -> EstiloEtiqueta.ROJA
    stock <= UMBRAL_STOCK_BAJO -> EstiloEtiqueta.AMBAR
    else -> EstiloEtiqueta.VERDE
}

fun formatearMoneda(valor: Double): String =
    NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-CL")).format(valor)

internal fun formatearCantidad(valor: Double): String =
    NumberFormat.getNumberInstance(Locale.forLanguageTag("es-CL")).format(valor)

internal fun formatearCoordenadas(latitud: Double, longitud: Double): String =
    "Latitud: ${"%.5f".format(latitud)} · Longitud: ${"%.5f".format(longitud)}"

internal fun formatearFecha(fecha: Date): String =
    SimpleDateFormat("dd-MM-yyyy", Locale.forLanguageTag("es-CL")).format(fecha)

internal fun formatearMomento(fecha: Date): String {
    val patron = if (DateUtils.isToday(fecha.time)) "'hoy' HH:mm" else "dd-MM HH:mm"
    return SimpleDateFormat(patron, Locale.forLanguageTag("es-CL")).format(fecha)
}
