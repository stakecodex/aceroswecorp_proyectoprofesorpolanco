package com.example.aceroswecorp

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Log
import java.io.File
import java.io.IOException

private const val CARPETA_FOTOS = "fotos"
private const val CALIDAD_JPEG = 85

internal fun guardarFotoLocal(context: Context, uid: String, bitmap: Bitmap): String? {
    val carpeta = File(context.filesDir, CARPETA_FOTOS)
    val archivo = File(carpeta, "${uid}_${System.currentTimeMillis()}.jpg")
    val guardada = try {
        (carpeta.isDirectory || carpeta.mkdirs()) &&
            archivo.outputStream().use { salida ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, CALIDAD_JPEG, salida)
            }
    } catch (error: IOException) {
        Log.e("AcerosWeCorp", "No se pudo escribir la fotografía.", error)
        false
    }
    if (!guardada) {
        archivo.delete()
        return null
    }
    return "$CARPETA_FOTOS/${archivo.name}"
}

internal fun cargarFotoLocal(context: Context, ruta: String): Bitmap? {
    val archivo = archivoDeFoto(context, ruta)
    return if (archivo.isFile) BitmapFactory.decodeFile(archivo.path) else null
}

internal fun eliminarFotoLocal(context: Context, ruta: String) {
    val archivo = archivoDeFoto(context, ruta)
    if (archivo.isFile && !archivo.delete()) {
        Log.w("AcerosWeCorp", "No se pudo eliminar la fotografía descartada.")
    }
}

private fun archivoDeFoto(context: Context, ruta: String): File =
    File(File(context.filesDir, CARPETA_FOTOS), File(ruta).name)
