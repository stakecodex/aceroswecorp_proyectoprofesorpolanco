package com.example.aceroswecorp

import android.text.format.DateUtils
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

internal const val SIN_DATO = "—"

internal fun formatearMomento(fecha: Date): String {
    val patron = if (DateUtils.isToday(fecha.time)) "'hoy' HH:mm" else "dd-MM HH:mm"
    return SimpleDateFormat(patron, Locale.forLanguageTag("es-CL")).format(fecha)
}
