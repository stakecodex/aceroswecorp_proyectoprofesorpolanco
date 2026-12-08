package com.example.aceroswecorp

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat

private const val ESPERA_UBICACION_MILLIS = 15_000L
private const val ANTIGUEDAD_MAXIMA_MILLIS = 5 * 60 * 1000L

internal class UbicacionDispositivo(
    private val activity: ComponentActivity,
    private val onBuscando: () -> Unit,
    private val onUbicacion: (Location) -> Unit,
    private val onFallo: (String) -> Unit
) {
    private val permisos = activity.registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { resultado ->
        if (resultado.values.any { it }) {
            obtener()
        } else {
            onFallo("Permiso de ubicación denegado.")
        }
    }
    private val mainHandler = Handler(Looper.getMainLooper())
    private var escucha: LocationListener? = null
    private var espera: Runnable? = null

    fun solicitar() {
        if (tienePermiso(Manifest.permission.ACCESS_FINE_LOCATION) ||
            tienePermiso(Manifest.permission.ACCESS_COARSE_LOCATION)
        ) {
            obtener()
        } else {
            permisos.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    fun detener() {
        espera?.let(mainHandler::removeCallbacks)
        espera = null
        val actual = escucha ?: return
        escucha = null
        try {
            administrador().removeUpdates(actual)
        } catch (error: SecurityException) {
            onFallo("El permiso de ubicación fue revocado.")
        }
    }

    private fun obtener() {
        detener()
        val administrador = administrador()
        val candidatos = if (tienePermiso(Manifest.permission.ACCESS_FINE_LOCATION)) {
            listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER)
        } else {
            listOf(LocationManager.NETWORK_PROVIDER)
        }
        try {
            val activos = candidatos.filter { administrador.isProviderEnabled(it) }
            if (activos.isEmpty()) {
                onFallo(
                    if (tienePermiso(Manifest.permission.ACCESS_FINE_LOCATION)) {
                        "Activa la ubicación del dispositivo e inténtalo nuevamente."
                    } else {
                        "Activa la ubicación o permite la ubicación precisa."
                    }
                )
                return
            }
            val reciente = activos
                .mapNotNull { administrador.getLastKnownLocation(it) }
                .filter { System.currentTimeMillis() - it.time <= ANTIGUEDAD_MAXIMA_MILLIS }
                .maxByOrNull { it.time }
            if (reciente != null) {
                onUbicacion(reciente)
                return
            }
            onBuscando()
            val nueva = crearEscucha()
            escucha = nueva
            activos.forEach {
                administrador.requestLocationUpdates(it, 0L, 0f, nueva, Looper.getMainLooper())
            }
            programarEspera()
        } catch (error: SecurityException) {
            detener()
            onFallo("No hay permiso para consultar la ubicación.")
        } catch (error: IllegalArgumentException) {
            detener()
            onFallo("El proveedor de ubicación dejó de estar disponible.")
        }
    }

    private fun crearEscucha(): LocationListener = object : LocationListener {
        override fun onLocationChanged(location: Location) {
            detener()
            onUbicacion(location)
        }

        override fun onProviderEnabled(provider: String) = Unit

        override fun onProviderDisabled(provider: String) = Unit

        @Deprecated("Deprecated in Java")
        override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) = Unit
    }

    private fun programarEspera() {
        val limite = Runnable {
            detener()
            onFallo("No se encontró una ubicación reciente. Inténtalo al aire libre.")
        }
        espera = limite
        mainHandler.postDelayed(limite, ESPERA_UBICACION_MILLIS)
    }

    private fun administrador(): LocationManager =
        activity.getSystemService(Context.LOCATION_SERVICE) as LocationManager

    private fun tienePermiso(permiso: String): Boolean =
        ContextCompat.checkSelfPermission(activity, permiso) == PackageManager.PERMISSION_GRANTED
}
