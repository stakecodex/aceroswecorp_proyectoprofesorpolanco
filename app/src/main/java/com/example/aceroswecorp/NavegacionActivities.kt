package com.example.aceroswecorp

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.text.format.DateUtils
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ListView
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updateLayoutParams
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.ListenerRegistration
import kotlin.math.roundToLong

internal fun AppCompatActivity.applySystemBarInsets() {
    WindowCompat.setDecorFitsSystemWindows(window, false)
    val raiz = findViewById<View>(R.id.screen_root)
    val izquierdaInicial = raiz.paddingLeft
    val arribaInicial = raiz.paddingTop
    val derechaInicial = raiz.paddingRight
    val abajoInicial = raiz.paddingBottom
    raiz.background?.constantState?.newDrawable()?.let(window::setBackgroundDrawable)

    ViewCompat.setOnApplyWindowInsetsListener(raiz) { view, windowInsets ->
        val barras = windowInsets.getInsets(
            WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
        )
        val altoTeclado = windowInsets.getInsets(WindowInsetsCompat.Type.ime()).bottom
        val tecladoVisible = altoTeclado > barras.bottom
        view.setPadding(
            izquierdaInicial + barras.left,
            arribaInicial + barras.top,
            derechaInicial + barras.right,
            abajoInicial + if (tecladoVisible) 0 else barras.bottom
        )
        view.updateLayoutParams<ViewGroup.MarginLayoutParams> {
            bottomMargin = if (tecladoVisible) altoTeclado else 0
        }
        windowInsets
    }
    ViewCompat.requestApplyInsets(raiz)
}

abstract class PantallaNavegableActivity : AppCompatActivity() {
    protected abstract val layoutId: Int

    protected open val tituloPantalla: String = ""

    protected open fun pantallaInicio(): Class<out AppCompatActivity> =
        MenuPrincipal::class.java

    protected open fun pantallaInventario(): Class<out AppCompatActivity> =
        ConsultaInventarioActivity::class.java

    protected open fun pantallaCotizaciones(): Class<out AppCompatActivity> =
        MisCotizacionesActivity::class.java

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(layoutId)
        applySystemBarInsets()

        findViewById<TextView?>(R.id.header_title)?.text = tituloPantalla
        findViewById<View?>(R.id.screen_back)?.setOnClickListener { finish() }
        bindNavigation(R.id.nav_inicio, pantallaInicio())
        findViewById<View?>(R.id.nav_clientes)?.setOnClickListener { avisarClientesPendiente() }
        bindNavigation(R.id.nav_inventario, pantallaInventario())
        bindNavigation(R.id.nav_cotizaciones, pantallaCotizaciones())
        bindNavigation(R.id.nav_reportes, VentasDocumentosActivity::class.java)
        bindNavigation(R.id.nav_ventas, VentasDocumentosActivity::class.java)
        findViewById<View?>(R.id.nav_usuarios)?.setOnClickListener {
            Toast.makeText(
                this,
                "La gestión de usuarios estará disponible próximamente.",
                Toast.LENGTH_SHORT
            ).show()
        }

        val uid = FirebaseAuth.getInstance().currentUser?.uid
        if (uid != null) {
            RepositorioDatos().cargarPerfil(
                uid,
                onResult = { perfil ->
                    if (perfil == null || !perfil.activo) {
                        FirebaseAuth.getInstance().signOut()
                        Toast.makeText(
                            applicationContext,
                            "Tu perfil no está disponible o está desactivado.",
                            Toast.LENGTH_LONG
                        ).show()
                        volverAlLogin()
                    } else {
                        findViewById<TextView?>(R.id.header_subtitle)?.text =
                            "${perfil.nombre} · ${perfil.rol.replaceFirstChar(Char::uppercase)}"
                    }
                },
                onError = { error ->
                    Toast.makeText(
                        this,
                        "No se pudo cargar el perfil: ${error.localizedMessage ?: "error de conexión"}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            )
        }
    }

    override fun onStart() {
        super.onStart()
        if (FirebaseAuth.getInstance().currentUser == null) {
            volverAlLogin()
        }
    }

    protected fun configurarCerrarSesion() {
        findViewById<View>(R.id.screen_back).setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Cerrar sesión")
                .setMessage("¿Quieres cerrar tu sesión?")
                .setPositiveButton("Cerrar sesión") { _, _ ->
                    FirebaseAuth.getInstance().signOut()
                    volverAlLogin()
                }
                .setNegativeButton("Cancelar", null)
                .show()
        }
    }

    private fun volverAlLogin() {
        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
    }

    protected fun avisarClientesPendiente() {
        Toast.makeText(
            this,
            "La gestión de clientes estará disponible próximamente.",
            Toast.LENGTH_SHORT
        ).show()
    }

    protected fun avisarErrorResumen(error: Exception) {
        Log.e("AcerosWeCorp", "No se pudo cargar el resumen.", error)
        if (FirebaseAuth.getInstance().currentUser != null) {
            Toast.makeText(this, "No se pudo cargar el resumen.", Toast.LENGTH_LONG).show()
        }
    }

    protected fun bindNavigation(idVista: Int, destino: Class<out AppCompatActivity>) {
        findViewById<View?>(idVista)?.setOnClickListener {
            if (destino != javaClass) {
                val banderas = if (destino == pantallaInicio()) {
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                } else {
                    Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
                }
                startActivity(Intent(this, destino).addFlags(banderas))
            }
        }
    }
}

class MenuPrincipal : PantallaNavegableActivity() {
    override val layoutId = R.layout.activity_menu_ventas

    private val repositorio by lazy { RepositorioDatos() }
    private var escuchaProductos: ListenerRegistration? = null
    private var escuchaCotizaciones: ListenerRegistration? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configurarCerrarSesion()
        bindNavigation(R.id.button_new_quote, NuevaCotizacionActivity::class.java)
        bindNavigation(R.id.button_inventory, ConsultaInventarioActivity::class.java)
        bindNavigation(R.id.button_my_quotes, MisCotizacionesActivity::class.java)
        findViewById<View>(R.id.button_clients).setOnClickListener { avisarClientesPendiente() }
        observarResumen()
    }

    override fun onDestroy() {
        escuchaProductos?.remove()
        escuchaCotizaciones?.remove()
        super.onDestroy()
    }

    private fun observarResumen() {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        escuchaProductos = repositorio.observarProductos(
            onResult = { productos ->
                val ultima = productos.mapNotNull { it.actualizadoEn?.toDate() }.maxOrNull()
                findViewById<TextView>(R.id.menu_catalog_updated).text =
                    "Última actualización: ${ultima?.let(::formatearMomento) ?: SIN_DATO}"
            },
            onError = { error -> avisarErrorResumen(error) }
        )
        escuchaCotizaciones = repositorio.observarCotizaciones(
            vendedorUid = uid,
            onResult = { cotizaciones ->
                findViewById<TextView>(R.id.menu_quotes_today).text = cotizaciones.count {
                    it.creadoEn?.let { fecha -> DateUtils.isToday(fecha.toDate().time) } == true
                }.toString()
            },
            onError = { error -> avisarErrorResumen(error) }
        )
    }
}

class MenuAdministradorActivity : PantallaNavegableActivity() {
    override val layoutId = R.layout.activity_menu_administrador

    private val repositorio by lazy { RepositorioDatos() }
    private var escuchaCotizaciones: ListenerRegistration? = null
    private var ultimas: List<Cotizacion> = emptyList()
    private val nombresVendedores = mutableMapOf<String, String>()

    override fun pantallaInicio(): Class<out AppCompatActivity> =
        MenuAdministradorActivity::class.java

    override fun pantallaInventario(): Class<out AppCompatActivity> =
        HistorialInventarioActivity::class.java

    override fun pantallaCotizaciones(): Class<out AppCompatActivity> =
        HistorialCotizacionesActivity::class.java

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configurarCerrarSesion()
        bindNavigation(R.id.admin_quotes, HistorialCotizacionesActivity::class.java)
        bindNavigation(R.id.admin_reports, VentasDocumentosActivity::class.java)
        findViewById<View>(R.id.admin_users).setOnClickListener {
            Toast.makeText(
                this,
                "La gestión de usuarios estará disponible próximamente.",
                Toast.LENGTH_SHORT
            ).show()
        }
        observarUltimas()
    }

    override fun onDestroy() {
        escuchaCotizaciones?.remove()
        super.onDestroy()
    }

    private fun observarUltimas() {
        if (FirebaseAuth.getInstance().currentUser == null) return
        escuchaCotizaciones = repositorio.observarCotizaciones(
            vendedorUid = null,
            onResult = { items ->
                findViewById<TextView>(R.id.admin_active_count).text =
                    cantidadVigentes(items).toString()
                ultimas = items.take(MAXIMO_ULTIMAS)
                mostrarUltimas()
                ultimas.map(Cotizacion::vendedorUid)
                    .distinct()
                    .filter { it.isNotBlank() && it !in nombresVendedores }
                    .forEach(::cargarNombreVendedor)
            },
            onError = { error -> avisarErrorResumen(error) }
        )
    }

    private fun cargarNombreVendedor(uid: String) {
        repositorio.cargarPerfil(
            uid,
            onResult = { perfil ->
                perfil?.nombre?.takeIf(String::isNotBlank)?.let { nombre ->
                    nombresVendedores[uid] = nombre
                    mostrarUltimas()
                }
            },
            onError = { error -> Log.e("AcerosWeCorp", "No se pudo cargar el vendedor.", error) }
        )
    }

    private fun mostrarUltimas() {
        findViewById<View>(R.id.admin_latest_empty).visibility =
            if (ultimas.isEmpty()) View.VISIBLE else View.GONE
        val lista = findViewById<LinearLayout>(R.id.admin_latest_list)
        lista.removeAllViews()
        ultimas.forEach { cotizacion ->
            val fila = layoutInflater.inflate(R.layout.row_ultima_cotizacion, lista, false)
            fila.findViewById<TextView>(R.id.latest_client).text = cotizacion.cliente
            fila.findViewById<TextView>(R.id.latest_seller).text =
                nombresVendedores[cotizacion.vendedorUid] ?: SIN_DATO
            fila.findViewById<TextView>(R.id.latest_total).text = formatearMoneda(cotizacion.total)
            lista.addView(fila)
        }
    }

    private companion object {
        const val MAXIMO_ULTIMAS = 2
    }
}

class NuevaCotizacionActivity : PantallaNavegableActivity() {
    override val layoutId = R.layout.activity_nueva_cotizacion
    override val tituloPantalla = "NUEVA COTIZACIÓN"

    private val repositorio by lazy { RepositorioDatos() }
    private var escuchaProductos: ListenerRegistration? = null
    private lateinit var selectorProductos: Spinner
    private lateinit var adaptadorProductos: ArrayAdapter<Producto>
    private lateinit var campoCantidad: EditText
    private lateinit var textoSubtotal: TextView
    private lateinit var textoTotal: TextView
    private var guardando = false
    private val adjuntos = AdjuntosCotizacion(this)
    private var productoSeleccionadoId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        adjuntos.conectar(savedInstanceState)
        productoSeleccionadoId = savedInstanceState?.getString(ESTADO_PRODUCTO)
        selectorProductos = findViewById(R.id.spinner_quote_products)
        campoCantidad = findViewById(R.id.input_quote_quantity)
        textoSubtotal = findViewById(R.id.quote_product_total)
        textoTotal = findViewById(R.id.quote_final_total)
        adaptadorProductos = ArrayAdapter(
            this,
            R.layout.item_spinner_seleccionado,
            mutableListOf<Producto>()
        ).also { it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }
        selectorProductos.adapter = adaptadorProductos

        selectorProductos.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onNothingSelected(parent: AdapterView<*>?) = actualizarTotal()
            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: View?,
                position: Int,
                id: Long
            ) {
                productoSeleccionadoId = idProductoElegido()
                actualizarTotal()
            }
        }
        campoCantidad.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) =
                actualizarTotal()
            override fun afterTextChanged(s: Editable?) = Unit
        })

        escuchaProductos = repositorio.observarProductos(
            onResult = { items ->
                mostrarProductos(items)
                findViewById<Button>(R.id.button_save_quote).isEnabled = items.isNotEmpty()
                if (items.isEmpty()) {
                    textoSubtotal.text = "Agrega productos al inventario antes de cotizar."
                    textoTotal.text = SIN_DATO
                } else {
                    actualizarTotal()
                }
            },
            onError = { error ->
                mostrarError("No se pudo cargar el catálogo de productos.", error)
            }
        )

        findViewById<View>(R.id.button_save_quote).setOnClickListener {
            guardarCotizacion()
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        adjuntos.guardarEstado(outState)
        outState.putString(ESTADO_PRODUCTO, idProductoElegido() ?: productoSeleccionadoId)
    }

    override fun onDestroy() {
        escuchaProductos?.remove()
        adjuntos.detener()
        super.onDestroy()
    }

    private fun idProductoElegido(): String? = (selectorProductos.selectedItem as? Producto)?.id

    private fun mostrarProductos(items: List<Producto>) {
        val actuales = (0 until adaptadorProductos.count).map { adaptadorProductos.getItem(it) }
        if (actuales == items) return
        val idAnterior = idProductoElegido() ?: productoSeleccionadoId
        adaptadorProductos.clear()
        adaptadorProductos.addAll(items)
        val posicion = items.indexOfFirst { it.id == idAnterior }
        if (posicion >= 0) {
            selectorProductos.setSelection(posicion)
        }
    }

    private fun actualizarTotal() {
        val producto = selectorProductos.selectedItem as? Producto ?: return
        val cantidad = campoCantidad.text.toString().toDoubleOrNull() ?: 0.0
        val subtotal = producto.precio * cantidad
        textoSubtotal.text = "${producto.nombre} · ${formatearMoneda(subtotal)} + IVA " +
            "(${formatearMoneda(subtotal * 1.19)})"
        textoTotal.text = formatearMoneda(subtotal * 1.19)
    }

    private fun guardarCotizacion() {
        if (guardando) return
        val uid = FirebaseAuth.getInstance().currentUser?.uid
        val cliente = findViewById<EditText>(R.id.input_quote_client).text.toString().trim()
        val cantidad = campoCantidad.text.toString().toDoubleOrNull()
        val producto = selectorProductos.selectedItem as? Producto
        if (uid == null) {
            mostrarError("Tu sesión expiró. Inicia sesión nuevamente.")
            return
        }
        if (cliente.isBlank()) {
            mostrarError("Ingresa el nombre del cliente.")
            return
        }
        if (producto == null || cantidad == null || cantidad <= 0.0) {
            mostrarError("Selecciona un producto e ingresa una cantidad mayor que cero.")
            return
        }

        val subtotal = producto.precio * cantidad
        val item = ItemCotizacion(
            productoId = producto.id,
            productoNombre = producto.nombre,
            codigoProducto = producto.codigo,
            cantidad = cantidad,
            precioUnitario = producto.precio,
            subtotal = subtotal
        )
        val cotizacion = Cotizacion(
            vendedorUid = uid,
            cliente = cliente,
            items = listOf(item),
            notas = findViewById<EditText>(R.id.input_quote_notes).text.toString().trim(),
            subtotal = subtotal,
            iva = 0.19,
            total = subtotal * 1.19,
            fotoRuta = adjuntos.fotoRuta,
            latitud = adjuntos.latitud,
            longitud = adjuntos.longitud
        )
        guardando = true
        val contexto = applicationContext
        repositorio.crearCotizacion(cotizacion)
            .addOnFailureListener { error ->
                contexto.avisarFallo("No se pudo guardar la cotización.", error)
            }
        Toast.makeText(this, "Cotización guardada.", Toast.LENGTH_SHORT).show()
        finish()
    }

    private companion object {
        const val ESTADO_PRODUCTO = "producto_seleccionado"
    }
}

class ConsultaInventarioActivity : PantallaNavegableActivity() {
    override val layoutId = R.layout.activity_consulta_inventario
    override val tituloPantalla = "INVENTARIO"

    private val repositorio by lazy { RepositorioDatos() }
    private var productos: List<Producto> = emptyList()
    private var catalogoCargado = false
    private var escuchaProductos: ListenerRegistration? = null
    private lateinit var adaptador: ProductoAdapter
    private var categoriaSeleccionada = "Todas las categorías"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        adaptador = ProductoAdapter(this)
        val lista = findViewById<ListView>(R.id.list_inventory)
        val vacio = findViewById<TextView>(R.id.inventory_empty)
        val buscador = findViewById<EditText>(R.id.input_inventory_search)
        val selectorCategorias = findViewById<Spinner>(R.id.spinner_categories)
        lista.adapter = adaptador
        lista.emptyView = vacio
        vacio.text = "No hay productos para mostrar."

        buscador.addTextChangedListener(simpleTextWatcher { filtrar(buscador.text.toString()) })
        selectorCategorias.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {
                override fun onNothingSelected(parent: AdapterView<*>?) = Unit
                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {
                    categoriaSeleccionada = parent?.getItemAtPosition(position)?.toString()
                        ?: "Todas las categorías"
                    filtrar(buscador.text.toString())
                }
            }
        lista.setOnItemClickListener { _, _, position, _ ->
            val producto = adaptador.getItem(position)
            AlertDialog.Builder(this)
                .setTitle(producto.nombre)
                .setMessage(
                    "${producto.codigo}\n${formatearCantidad(producto.stock)} ${producto.unidad} disponibles\n" +
                        formatearMoneda(producto.precio)
                )
                .setPositiveButton("Cerrar", null)
                .show()
        }
        escuchaProductos = repositorio.observarProductos(
            onResult = { items ->
                productos = items
                catalogoCargado = true
                val categorias = listOf("Todas las categorías") +
                    items.map { it.categoria }.filter(String::isNotBlank).distinct().sorted()
                val actual = selectorCategorias.selectedItem?.toString()
                selectorCategorias.adapter = ArrayAdapter(
                    this,
                    R.layout.item_spinner_seleccionado,
                    categorias
                ).also { it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }
                val indice = categorias.indexOf(actual).takeIf { it >= 0 } ?: 0
                selectorCategorias.setSelection(indice)
                filtrar(buscador.text.toString())
                vacio.text = if (items.isEmpty()) "El inventario aún no tiene productos." else "No hay resultados."
            },
            onError = { error -> mostrarError("No se pudo cargar el inventario.", error) }
        )
    }

    override fun onDestroy() {
        escuchaProductos?.remove()
        super.onDestroy()
    }

    private fun filtrar(texto: String) {
        val termino = texto.trim().lowercase()
        val visibles = productos.filter { producto ->
            val coincideTexto = termino.isBlank() ||
                producto.nombre.lowercase().contains(termino) ||
                producto.codigo.lowercase().contains(termino)
            val coincideCategoria = categoriaSeleccionada == "Todas las categorías" ||
                producto.categoria == categoriaSeleccionada
            coincideTexto && coincideCategoria
        }
        adaptador.actualizar(visibles)
        mostrarContador(visibles.size)
    }

    private fun mostrarContador(cantidad: Int) {
        if (!catalogoCargado) return
        val unidad = if (cantidad == 1) "producto" else "productos"
        findViewById<TextView>(R.id.inventory_count).apply {
            text = "$cantidad $unidad · precios netos"
            visibility = View.VISIBLE
        }
    }
}

class MisCotizacionesActivity : PantallaNavegableActivity() {
    override val layoutId = R.layout.activity_mis_cotizaciones
    override val tituloPantalla = "MIS COTIZACIONES"

    private val repositorio by lazy { RepositorioDatos() }
    private var escuchaCotizaciones: ListenerRegistration? = null
    private var cotizaciones: List<Cotizacion> = emptyList()
    private lateinit var adaptador: CotizacionAdapter
    private var estadoSeleccionado = "pendiente"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        adaptador = CotizacionAdapter(this)
        val lista = findViewById<ListView>(R.id.list_quotes)
        val vacio = findViewById<TextView>(R.id.quotes_empty)
        lista.adapter = adaptador
        lista.emptyView = vacio
        vacio.text = "No tienes cotizaciones en este estado."
        findViewById<Button>(R.id.filter_pending).setOnClickListener {
            mostrarEstado("pendiente")
        }
        findViewById<Button>(R.id.filter_approved).setOnClickListener {
            mostrarEstado("aprobada")
        }
        findViewById<Button>(R.id.filter_rejected).setOnClickListener {
            mostrarEstado("rechazada")
        }
        mostrarEstado("pendiente")
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        escuchaCotizaciones = repositorio.observarCotizaciones(
            vendedorUid = uid,
            onResult = { items ->
                cotizaciones = items
                filtrarCotizaciones()
            },
            onError = { error -> mostrarError("No se pudieron cargar tus cotizaciones.", error) }
        )
        lista.setOnItemClickListener { _, _, position, _ ->
            mostrarEdicionNotas(adaptador.getItem(position))
        }
    }

    override fun onDestroy() {
        escuchaCotizaciones?.remove()
        super.onDestroy()
    }

    private fun mostrarEstado(estado: String) {
        estadoSeleccionado = estado
        mapOf(
            "pendiente" to R.id.filter_pending,
            "aprobada" to R.id.filter_approved,
            "rechazada" to R.id.filter_rejected
        ).forEach { (nombre, idBoton) ->
            findViewById<Button>(idBoton).isSelected = nombre == estado
        }
        filtrarCotizaciones()
    }

    private fun filtrarCotizaciones() {
        adaptador.actualizar(cotizaciones.filter { it.estado.equals(estadoSeleccionado, ignoreCase = true) })
    }

    private fun mostrarEdicionNotas(cotizacion: Cotizacion) {
        val detalle = layoutInflater.inflate(R.layout.dialog_detalle_cotizacion, null)
        val campoNotas = detalle.findViewById<EditText>(R.id.input_detail_notes)
        campoNotas.setText(cotizacion.notas)
        mostrarAdjuntos(detalle, cotizacion)
        AlertDialog.Builder(this)
            .setTitle("Detalle de la cotización")
            .setView(detalle)
            .setPositiveButton("Guardar") { _, _ ->
                repositorio.actualizarCotizacion(
                    cotizacion.id,
                    mapOf("notas" to campoNotas.text.toString().trim())
                ).addOnSuccessListener {
                    Toast.makeText(this, "Cotización actualizada.", Toast.LENGTH_SHORT).show()
                }.addOnFailureListener { error ->
                    mostrarError("No se pudieron guardar los cambios.", error)
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun mostrarAdjuntos(detalle: View, cotizacion: Cotizacion) {
        cotizacion.fotoRuta?.let { ruta ->
            val foto = cargarFotoLocal(this, ruta)
            if (foto == null) {
                detalle.findViewById<View>(R.id.detail_photo_missing).visibility = View.VISIBLE
            } else {
                detalle.findViewById<ImageView>(R.id.detail_photo).apply {
                    setImageBitmap(foto)
                    visibility = View.VISIBLE
                }
            }
        }
        val latitud = cotizacion.latitud ?: return
        val longitud = cotizacion.longitud ?: return
        detalle.findViewById<TextView>(R.id.detail_location).apply {
            text = formatearCoordenadas(latitud, longitud)
            visibility = View.VISIBLE
        }
    }
}

class HistorialCotizacionesActivity : PantallaNavegableActivity() {
    override val layoutId = R.layout.activity_historial_cotizaciones
    override val tituloPantalla = "HISTORIAL DE COTIZACIONES"

    private val repositorio by lazy { RepositorioDatos() }
    private var escuchaCotizaciones: ListenerRegistration? = null
    private var cotizaciones: List<Cotizacion> = emptyList()
    private lateinit var adaptador: CotizacionAdapter

    override fun pantallaInicio(): Class<out AppCompatActivity> =
        MenuAdministradorActivity::class.java

    override fun pantallaCotizaciones(): Class<out AppCompatActivity> =
        HistorialCotizacionesActivity::class.java

    override fun pantallaInventario(): Class<out AppCompatActivity> =
        HistorialInventarioActivity::class.java

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        adaptador = CotizacionAdapter(this)
        val lista = findViewById<ListView>(R.id.admin_quotes_list)
        val vacio = findViewById<TextView>(R.id.admin_quotes_empty)
        val buscador = findViewById<EditText>(R.id.input_admin_quotes_search)
        lista.adapter = adaptador
        lista.emptyView = vacio
        vacio.text = "No hay cotizaciones para mostrar."
        buscador.addTextChangedListener(simpleTextWatcher { filtrarCotizaciones(buscador.text.toString()) })
        lista.setOnItemClickListener { _, _, position, _ ->
            mostrarOpcionesCotizacion(adaptador.getItem(position))
        }
        escuchaCotizaciones = repositorio.observarCotizaciones(
            vendedorUid = null,
            onResult = { items ->
                cotizaciones = items
                findViewById<TextView>(R.id.admin_quotes_total).text =
                    "${formatearMoneda(items.sumOf(Cotizacion::total))}\nTotal cotizado"
                findViewById<TextView>(R.id.admin_quotes_count).text =
                    "${items.size}\nCotizaciones"
                val conversion = porcentajeConversion(items)?.let { "$it%" } ?: SIN_DATO
                findViewById<TextView>(R.id.admin_quotes_conversion).text = "$conversion\nConversión"
                filtrarCotizaciones(buscador.text.toString())
            },
            onError = { error -> mostrarError("No se pudo cargar el historial de cotizaciones.", error) }
        )
    }

    override fun onDestroy() {
        escuchaCotizaciones?.remove()
        super.onDestroy()
    }

    private fun filtrarCotizaciones(texto: String) {
        adaptador.actualizar(cotizaciones.filter { it.coincideCon(texto) })
    }

    private fun mostrarOpcionesCotizacion(cotizacion: Cotizacion) {
        AlertDialog.Builder(this)
            .setTitle("COT-${cotizacion.id.takeLast(6).uppercase()}")
            .setItems(arrayOf("Cambiar estado", "Eliminar")) { _, opcion ->
                if (opcion == 0) cambiarEstado(cotizacion) else confirmarEliminar(cotizacion)
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun cambiarEstado(cotizacion: Cotizacion) {
        val estados = arrayOf("pendiente", "aprobada", "rechazada")
        val nombres = estados.map { it.replaceFirstChar(Char::uppercase) }.toTypedArray()
        val seleccionado = estados.indexOf(cotizacion.estado).coerceAtLeast(0)
        AlertDialog.Builder(this)
            .setTitle("Estado de la cotización")
            .setSingleChoiceItems(nombres, seleccionado, null)
            .setPositiveButton("Guardar") { dialogo, _ ->
                val opcion = (dialogo as AlertDialog).listView.checkedItemPosition
                val nuevoEstado = estados.getOrElse(opcion) { estados[0] }
                repositorio.actualizarCotizacion(
                    cotizacion.id,
                    mapOf("estado" to nuevoEstado)
                ).addOnFailureListener { error ->
                    mostrarError("No se pudo cambiar el estado.", error)
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun confirmarEliminar(cotizacion: Cotizacion) {
        AlertDialog.Builder(this)
            .setTitle("Eliminar cotización")
            .setMessage("¿Eliminar la cotización de ${cotizacion.cliente}? Esta acción no se puede deshacer.")
            .setPositiveButton("Eliminar") { _, _ ->
                repositorio.eliminarCotizacion(cotizacion.id)
                    .addOnSuccessListener {
                        Toast.makeText(this, "Cotización eliminada.", Toast.LENGTH_SHORT).show()
                    }
                    .addOnFailureListener { error ->
                        mostrarError("No se pudo eliminar la cotización.", error)
                    }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }
}

class HistorialInventarioActivity : PantallaNavegableActivity() {
    override val layoutId = R.layout.activity_historial_inventario
    override val tituloPantalla = "HISTORIAL DE INVENTARIO"

    private val repositorio by lazy { RepositorioDatos() }
    private var escuchaProductos: ListenerRegistration? = null
    private var productos: List<Producto> = emptyList()
    private lateinit var adaptador: ProductoAdapter

    override fun pantallaInicio(): Class<out AppCompatActivity> =
        MenuAdministradorActivity::class.java

    override fun pantallaInventario(): Class<out AppCompatActivity> =
        HistorialInventarioActivity::class.java

    override fun pantallaCotizaciones(): Class<out AppCompatActivity> =
        HistorialCotizacionesActivity::class.java

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        adaptador = ProductoAdapter(this)
        val lista = findViewById<ListView>(R.id.admin_inventory_list)
        val vacio = findViewById<TextView>(R.id.admin_inventory_empty)
        val buscador = findViewById<EditText>(R.id.input_admin_inventory_search)
        lista.adapter = adaptador
        lista.emptyView = vacio
        vacio.text = "El inventario aún no tiene productos."
        buscador.addTextChangedListener(simpleTextWatcher { filtrarProductos(buscador.text.toString()) })
        findViewById<Button>(R.id.button_add_product).setOnClickListener {
            mostrarFormularioProducto(null)
        }
        lista.setOnItemClickListener { _, _, position, _ ->
            mostrarFormularioProducto(adaptador.getItem(position))
        }
        lista.setOnItemLongClickListener { _, _, position, _ ->
            confirmarEliminarProducto(adaptador.getItem(position))
            true
        }
        escuchaProductos = repositorio.observarProductos(
            onResult = { items ->
                productos = items
                filtrarProductos(buscador.text.toString())
            },
            onError = { error -> mostrarError("No se pudo cargar el inventario.", error) }
        )
    }

    override fun onDestroy() {
        escuchaProductos?.remove()
        super.onDestroy()
    }

    private fun filtrarProductos(texto: String) {
        val termino = texto.trim().lowercase()
        findViewById<TextView>(R.id.admin_inventory_empty).text =
            if (productos.isEmpty()) "El inventario aún no tiene productos." else "No hay resultados."
        adaptador.actualizar(productos.filter {
            termino.isBlank() || it.nombre.lowercase().contains(termino) || it.codigo.lowercase().contains(termino)
        })
    }

    private fun mostrarFormularioProducto(existente: Producto?) {
        val formulario = LayoutInflater.from(this).inflate(R.layout.dialog_producto, null)
        val campoNombre = formulario.findViewById<EditText>(R.id.input_product_name)
        val campoCodigo = formulario.findViewById<EditText>(R.id.input_product_code)
        val campoCategoria = formulario.findViewById<EditText>(R.id.input_product_category)
        val campoUnidad = formulario.findViewById<EditText>(R.id.input_product_unit)
        val campoStock = formulario.findViewById<EditText>(R.id.input_product_stock)
        val campoPrecio = formulario.findViewById<EditText>(R.id.input_product_price)
        if (existente != null) {
            campoNombre.setText(existente.nombre)
            campoCodigo.setText(existente.codigo)
            campoCategoria.setText(existente.categoria)
            campoUnidad.setText(existente.unidad)
            campoStock.setText(existente.stock.toBigDecimal().stripTrailingZeros().toPlainString())
            campoPrecio.setText(existente.precio.roundToLong().toString())
        } else {
            campoUnidad.setText("pieza")
        }
        val dialogo = AlertDialog.Builder(this)
            .setTitle(if (existente == null) "Nuevo producto" else "Editar producto")
            .setView(formulario)
            .setPositiveButton("Guardar", null)
            .setNegativeButton("Cancelar", null)
            .create()
        if (existente != null) {
            dialogo.setButton(AlertDialog.BUTTON_NEUTRAL, "Eliminar") { _, _ ->
                confirmarEliminarProducto(existente)
            }
        }
        dialogo.setOnShowListener {
            dialogo.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                if (!dialogo.isShowing) return@setOnClickListener
                val nombre = campoNombre.text.toString().trim()
                val codigo = campoCodigo.text.toString().trim()
                val stock = campoStock.text.toString().toDoubleOrNull()
                val precio = campoPrecio.text.toString().toDoubleOrNull()
                if (nombre.isBlank() || codigo.isBlank() ||
                    campoCategoria.text.toString().isBlank() || stock == null ||
                    stock < 0 || precio == null || precio < 0
                ) {
                    mostrarError("Completa los campos y usa valores numéricos no negativos para existencia y precio.")
                    return@setOnClickListener
                }
                val producto = Producto(
                    id = existente?.id.orEmpty(),
                    nombre = nombre,
                    codigo = codigo,
                    categoria = campoCategoria.text.toString().trim(),
                    unidad = campoUnidad.text.toString().trim().ifBlank { "unidad" },
                    stock = stock,
                    precio = precio
                )
                val contexto = applicationContext
                repositorio.guardarProducto(producto)
                    .addOnFailureListener { error ->
                        contexto.avisarFallo("No se pudo guardar el producto.", error)
                    }
                Toast.makeText(this, "Producto guardado.", Toast.LENGTH_SHORT).show()
                dialogo.dismiss()
            }
        }
        dialogo.show()
    }

    private fun confirmarEliminarProducto(producto: Producto) {
        AlertDialog.Builder(this)
            .setTitle("Eliminar producto")
            .setMessage("¿Eliminar ${producto.nombre} del inventario?")
            .setPositiveButton("Eliminar") { _, _ ->
                repositorio.eliminarProducto(producto.id)
                    .addOnSuccessListener {
                        Toast.makeText(this, "Producto eliminado.", Toast.LENGTH_SHORT).show()
                    }
                    .addOnFailureListener { error ->
                        mostrarError("No se pudo eliminar el producto.", error)
                    }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }
}

internal fun simpleTextWatcher(onTextChanged: () -> Unit): TextWatcher =
    object : TextWatcher {
        override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
        override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) =
            onTextChanged()
        override fun afterTextChanged(s: Editable?) = Unit
    }
