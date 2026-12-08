package com.example.aceroswecorp

import android.content.ActivityNotFoundException
import android.graphics.Bitmap
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth

private const val ESTADO_FOTO = "adjunto_foto"
private const val ESTADO_LATITUD = "adjunto_latitud"
private const val ESTADO_LONGITUD = "adjunto_longitud"

internal class AdjuntosCotizacion(private val activity: AppCompatActivity) {
    var fotoRuta: String? = null
        private set
    var latitud: Double? = null
        private set
    var longitud: Double? = null
        private set

    private val camara = activity.registerForActivityResult(
        ActivityResultContracts.TakePicturePreview()
    ) { bitmap -> recibirFoto(bitmap) }

    private val ubicacion = UbicacionDispositivo(
        activity,
        onBuscando = { textoUbicacion().text = "Buscando ubicación actual..." },
        onUbicacion = { location ->
            latitud = location.latitude
            longitud = location.longitude
            mostrarUbicacion()
        },
        onFallo = ::avisarFalloUbicacion
    )

    fun conectar(estado: Bundle?) {
        fotoRuta = estado?.getString(ESTADO_FOTO)
        latitud = estado?.takeIf { it.containsKey(ESTADO_LATITUD) }?.getDouble(ESTADO_LATITUD)
        longitud = estado?.takeIf { it.containsKey(ESTADO_LONGITUD) }?.getDouble(ESTADO_LONGITUD)
        activity.findViewById<Button>(R.id.button_attach_photo).setOnClickListener { abrirCamara() }
        activity.findViewById<Button>(R.id.button_register_location).setOnClickListener {
            ubicacion.solicitar()
        }
        mostrarFoto()
        mostrarUbicacion()
    }

    fun guardarEstado(estado: Bundle) {
        fotoRuta?.let { estado.putString(ESTADO_FOTO, it) }
        latitud?.let { estado.putDouble(ESTADO_LATITUD, it) }
        longitud?.let { estado.putDouble(ESTADO_LONGITUD, it) }
    }

    fun habilitar(habilitado: Boolean) {
        activity.findViewById<Button>(R.id.button_attach_photo).isEnabled = habilitado
        activity.findViewById<Button>(R.id.button_register_location).isEnabled = habilitado
    }

    fun detener() = ubicacion.detener()

    private fun abrirCamara() {
        try {
            camara.launch(null)
        } catch (error: ActivityNotFoundException) {
            avisar("No hay cámara disponible. Puedes guardar sin foto.")
        } catch (error: SecurityException) {
            avisar("Sin permiso de cámara. Puedes guardar sin foto.")
        }
    }

    private fun recibirFoto(bitmap: Bitmap?) {
        if (bitmap == null) {
            avisar("No se tomó la foto. Puedes guardar sin ella.")
            return
        }
        val uid = FirebaseAuth.getInstance().currentUser?.uid
        val ruta = uid?.let { guardarFotoLocal(activity, it, bitmap) }
        if (ruta == null) {
            avisar("No se pudo guardar la foto.")
            return
        }
        fotoRuta = ruta
        mostrarFoto()
        avisar("Foto adjuntada.")
    }

    private fun mostrarFoto() {
        val foto = fotoRuta?.let { cargarFotoLocal(activity, it) }
        activity.findViewById<ImageView>(R.id.quote_photo_preview).apply {
            setImageBitmap(foto)
            visibility = if (foto == null) View.GONE else View.VISIBLE
        }
    }

    private fun mostrarUbicacion() {
        val lat = latitud
        val lon = longitud
        textoUbicacion().text =
            if (lat != null && lon != null) formatearCoordenadas(lat, lon) else "Sin ubicación registrada"
    }

    private fun avisarFalloUbicacion(mensaje: String) {
        if (latitud == null) {
            textoUbicacion().text = "$mensaje\nPuedes guardar la cotización sin ubicación."
        } else {
            mostrarUbicacion()
        }
        avisar(mensaje)
    }

    private fun textoUbicacion(): TextView = activity.findViewById(R.id.quote_location_result)

    private fun avisar(mensaje: String) {
        Toast.makeText(activity, mensaje, Toast.LENGTH_LONG).show()
    }
}
