package com.example.aceroswecorp

import android.content.ActivityNotFoundException
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.ListenerRegistration
import org.json.JSONException
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.time.YearMonth
import java.time.ZoneId
import java.util.concurrent.Executors

class VentasDocumentosActivity : PantallaNavegableActivity() {
    override val layoutId = R.layout.activity_ventas_documentos
    override val tituloPantalla = "VENTAS Y DOCUMENTOS"

    private val cameraLauncher = registerForActivityResult(
        ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap == null) {
            Toast.makeText(
                this,
                "No se tomó ninguna foto. Revisa el permiso de la cámara si no pudiste abrirla.",
                Toast.LENGTH_LONG
            ).show()
        } else {
            guardarFoto(bitmap)
        }
    }

    private val networkExecutor = Executors.newSingleThreadExecutor()
    private val ubicacion = UbicacionDispositivo(
        this,
        onBuscando = {
            findViewById<TextView>(R.id.location_result).text = "Buscando ubicación actual..."
        },
        onUbicacion = { location ->
            mostrarResultadoUbicacion(formatearCoordenadas(location.latitude, location.longitude))
        },
        onFallo = ::mostrarResultadoUbicacion
    )
    private val repositorio by lazy { RepositorioDatos() }
    private var quotesListener: ListenerRegistration? = null
    private var cotizaciones: List<Cotizacion> = emptyList()
    private var busqueda = ""

    override fun pantallaInicio(): Class<out AppCompatActivity> =
        MenuAdministradorActivity::class.java

    override fun pantallaCotizaciones(): Class<out AppCompatActivity> =
        HistorialCotizacionesActivity::class.java

    override fun pantallaInventario(): Class<out AppCompatActivity> =
        HistorialInventarioActivity::class.java

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        findViewById<Button>(R.id.button_capture_photo).setOnClickListener {
            abrirCamara()
        }
        findViewById<Button>(R.id.button_get_location).setOnClickListener {
            ubicacion.solicitar()
        }
        findViewById<Button>(R.id.button_get_exchange_rate).setOnClickListener {
            consultarTipoCambio()
        }
        findViewById<Button>(R.id.button_three_actions).setOnClickListener {
            mostrarDialogoAcciones()
        }
        findViewById<Button>(R.id.button_open_website).setOnClickListener {
            abrirReferenciaWeb()
        }
        val buscador = findViewById<EditText>(R.id.input_sales_search)
        buscador.addTextChangedListener(
            simpleTextWatcher {
                busqueda = buscador.text.toString()
                mostrarDocumentos()
            }
        )
        observarVentas()
    }

    override fun onDestroy() {
        quotesListener?.remove()
        ubicacion.detener()
        networkExecutor.shutdownNow()
        super.onDestroy()
    }

    private fun observarVentas() {
        if (FirebaseAuth.getInstance().currentUser == null) return
        quotesListener = repositorio.observarCotizaciones(
            vendedorUid = null,
            onResult = { items ->
                cotizaciones = items
                mostrarTotalDelMes(items)
                mostrarDocumentos()
            },
            onError = { error -> mostrarError("No se pudieron cargar las cotizaciones.", error) }
        )
    }

    private fun mostrarTotalDelMes(cotizaciones: List<Cotizacion>) {
        val zona = ZoneId.systemDefault()
        val total = totalAprobadoDelMes(cotizaciones, YearMonth.now(zona), zona)
        findViewById<TextView>(R.id.sales_month_total).text =
            "${total?.let(::formatearMoneda) ?: SIN_DATO}\nAprobado del mes"
    }

    private fun mostrarDocumentos() {
        val visibles = cotizaciones.filter { it.coincideCon(busqueda) }.take(MAXIMO_DOCUMENTOS)
        findViewById<TextView>(R.id.sales_documents_empty).apply {
            text = if (cotizaciones.isEmpty()) "Sin cotizaciones aún" else "No hay resultados."
            visibility = if (visibles.isEmpty()) View.VISIBLE else View.GONE
        }
        val lista = findViewById<LinearLayout>(R.id.sales_documents_list)
        val adaptador = CotizacionAdapter(this).apply { actualizar(visibles) }
        lista.removeAllViews()
        visibles.forEachIndexed { posicion, cotizacion ->
            val fila = adaptador.getView(posicion, null, lista)
            val fecha = cotizacion.creadoEn?.toDate()?.let(::formatearFecha) ?: SIN_DATO
            fila.findViewById<TextView>(R.id.quote_items).text = "$fecha · Documento: $SIN_DATO"
            lista.addView(fila)
        }
    }

    private fun abrirCamara() {
        try {
            cameraLauncher.launch(null)
        } catch (error: ActivityNotFoundException) {
            mostrarError("No hay una cámara disponible en este dispositivo.", error)
        } catch (error: SecurityException) {
            mostrarError("No hay permiso para usar la cámara.", error)
        }
    }

    private fun guardarFoto(bitmap: Bitmap) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid
        if (uid == null) {
            mostrarError("Inicia sesión antes de guardar una foto.")
            return
        }
        val ruta = guardarFotoLocal(this, uid, bitmap)
        val mensaje = if (ruta == null) {
            "No se pudo guardar la fotografía."
        } else {
            "Foto guardada en este dispositivo."
        }
        findViewById<TextView>(R.id.camera_upload_result).text = mensaje
        findViewById<ImageView>(R.id.camera_photo_preview).apply {
            val guardada = ruta?.let { cargarFotoLocal(this@VentasDocumentosActivity, it) }
            setImageBitmap(guardada)
            visibility = if (guardada == null) View.GONE else View.VISIBLE
        }
        Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show()
    }

    private fun mostrarResultadoUbicacion(message: String) {
        findViewById<TextView>(R.id.location_result).text = message
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    private fun consultarTipoCambio() {
        val result = findViewById<TextView>(R.id.exchange_rate_result)
        result.text = "Consultando tipo de cambio..."
        networkExecutor.execute {
            var connection: HttpURLConnection? = null
            try {
                connection = URL(EXCHANGE_RATE_URL).openConnection() as HttpURLConnection
                connection.requestMethod = "GET"
                connection.connectTimeout = NETWORK_TIMEOUT_MILLIS
                connection.readTimeout = NETWORK_TIMEOUT_MILLIS
                val responseCode = connection.responseCode
                if (responseCode !in 200..299) {
                    throw IOException("El servicio respondió con HTTP $responseCode.")
                }
                val body = connection.inputStream.bufferedReader().use { it.readText() }
                val rate = JSONObject(body).getJSONObject("rates").getDouble("CLP")
                runOnUiThread {
                    if (!isFinishing && !isDestroyed) {
                        result.text = "1 USD = ${formatearMoneda(rate)}"
                    }
                }
            } catch (error: IOException) {
                runOnUiThread {
                    if (!isFinishing && !isDestroyed) {
                        result.text = "No se pudo consultar el tipo de cambio."
                        mostrarError("Revisa tu conexión e inténtalo nuevamente.", error)
                    }
                }
            } catch (error: JSONException) {
                runOnUiThread {
                    if (!isFinishing && !isDestroyed) {
                        result.text = "La respuesta del servicio no tiene el formato esperado."
                        mostrarError("No se pudo interpretar el tipo de cambio.", error)
                    }
                }
            } finally {
                connection?.disconnect()
            }
        }
    }

    private fun mostrarDialogoAcciones() {
        AlertDialog.Builder(this)
            .setTitle("Acción de prueba")
            .setMessage("Elige una acción para continuar.")
            .setPositiveButton("Confirmar") { _, _ ->
                Toast.makeText(this, "Acción confirmada.", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancelar") { _, _ ->
                Toast.makeText(this, "Acción cancelada.", Toast.LENGTH_SHORT).show()
            }
            .setNeutralButton("Más tarde") { _, _ ->
                Toast.makeText(this, "Acción pospuesta.", Toast.LENGTH_SHORT).show()
            }
            .show()
    }

    private fun abrirReferenciaWeb() {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(EXCHANGE_RATE_URL))
        try {
            startActivity(intent)
        } catch (error: ActivityNotFoundException) {
            mostrarError("No hay una aplicación disponible para abrir el enlace.", error)
        }
    }

    private companion object {
        const val MAXIMO_DOCUMENTOS = 4
        const val EXCHANGE_RATE_URL = "https://open.er-api.com/v6/latest/USD"
        const val NETWORK_TIMEOUT_MILLIS = 10_000
    }
}
