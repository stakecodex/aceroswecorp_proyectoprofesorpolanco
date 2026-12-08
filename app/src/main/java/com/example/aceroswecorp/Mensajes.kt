package com.example.aceroswecorp

import android.content.Context
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AlertDialog

internal fun Context.avisarFallo(mensaje: String, error: Exception) {
    Log.e("AcerosWeCorp", mensaje, error)
    Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show()
}

internal fun Context.mostrarError(mensaje: String, error: Exception? = null) {
    if (error != null) {
        Log.e("AcerosWeCorp", mensaje, error)
    }
    AlertDialog.Builder(this)
        .setTitle("Error")
        .setMessage(mensaje)
        .setPositiveButton("Aceptar", null)
        .show()
}
