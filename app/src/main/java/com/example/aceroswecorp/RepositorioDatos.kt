package com.example.aceroswecorp

import com.google.android.gms.tasks.Task
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query

class RepositorioDatos(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    fun observarProductos(
        onResult: (List<Producto>) -> Unit,
        onError: (Exception) -> Unit
    ): ListenerRegistration = db.collection("productos")
        .orderBy("nombre", Query.Direction.ASCENDING)
        .addSnapshotListener { snapshot, error ->
            if (error != null) {
                onError(error)
            } else {
                onResult(snapshot?.documents.orEmpty().map(::toProducto))
            }
        }

    fun guardarProducto(producto: Producto): Task<String> {
        val coleccion = db.collection("productos")
        val referencia = if (producto.id.isBlank()) coleccion.document() else coleccion.document(producto.id)
        val valores = mapOf(
            "nombre" to producto.nombre,
            "codigo" to producto.codigo,
            "categoria" to producto.categoria,
            "unidad" to producto.unidad,
            "stock" to producto.stock,
            "precio" to producto.precio,
            "actualizadoEn" to FieldValue.serverTimestamp()
        )
        return referencia.set(valores).continueWith { task ->
            task.getResult()
            referencia.id
        }
    }

    fun eliminarProducto(id: String): Task<Void> =
        db.collection("productos").document(id).delete()

    fun observarCotizaciones(
        vendedorUid: String?,
        onResult: (List<Cotizacion>) -> Unit,
        onError: (Exception) -> Unit
    ): ListenerRegistration {
        val base = db.collection("cotizaciones")
        val consulta = if (vendedorUid == null) base else base.whereEqualTo("vendedorUid", vendedorUid)
        return consulta.addSnapshotListener { snapshot, error ->
            if (error != null) {
                onError(error)
            } else {
                onResult(
                    snapshot?.documents.orEmpty()
                        .map(::toCotizacion)
                        .sortedByDescending { it.creadoEn?.seconds ?: 0L }
                )
            }
        }
    }

    fun crearCotizacion(cotizacion: Cotizacion): Task<String> {
        val referencia = db.collection("cotizaciones").document()
        val valores = cotizacion.toFirestoreMap().toMutableMap().apply {
            put("creadoEn", FieldValue.serverTimestamp())
            put("actualizadoEn", FieldValue.serverTimestamp())
        }
        return referencia.set(valores).continueWith { task ->
            task.getResult()
            referencia.id
        }
    }

    fun actualizarCotizacion(id: String, valores: Map<String, Any>): Task<Void> {
        val valoresSeguros = valores.toMutableMap().apply {
            put("actualizadoEn", FieldValue.serverTimestamp())
        }
        return db.collection("cotizaciones").document(id).update(valoresSeguros)
    }

    fun eliminarCotizacion(id: String): Task<Void> =
        db.collection("cotizaciones").document(id).delete()

    fun cargarPerfil(uid: String, onResult: (PerfilUsuario?) -> Unit, onError: (Exception) -> Unit) {
        db.collection("perfiles").document(uid).get()
            .addOnSuccessListener { documento ->
                onResult(
                    if (documento.exists()) {
                        PerfilUsuario(
                            uid = uid,
                            nombre = documento.getString("nombre").orEmpty(),
                            correo = documento.getString("correo").orEmpty(),
                            rol = documento.getString("rol").orEmpty(),
                            activo = documento.getBoolean("activo") == true
                        )
                    } else {
                        null
                    }
                )
            }
            .addOnFailureListener(onError)
    }

    private fun DocumentSnapshot.marcaDeTiempo(campo: String): Timestamp? =
        getTimestamp(campo, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)

    private fun toProducto(documento: DocumentSnapshot) = Producto(
        id = documento.id,
        nombre = documento.getString("nombre").orEmpty(),
        codigo = documento.getString("codigo").orEmpty(),
        categoria = documento.getString("categoria").orEmpty(),
        unidad = documento.getString("unidad") ?: "unidad",
        stock = documento.getDouble("stock") ?: documento.getLong("stock")?.toDouble() ?: 0.0,
        precio = documento.getDouble("precio") ?: documento.getLong("precio")?.toDouble() ?: 0.0,
        actualizadoEn = documento.marcaDeTiempo("actualizadoEn")
    )

    private fun toCotizacion(documento: DocumentSnapshot): Cotizacion {
        val items = (documento.get("items") as? List<*>).orEmpty().mapNotNull { crudo ->
            val item = crudo as? Map<*, *> ?: return@mapNotNull null
            ItemCotizacion(
                productoId = item["productoId"] as? String ?: "",
                productoNombre = item["productoNombre"] as? String ?: "",
                codigoProducto = item["codigoProducto"] as? String ?: "",
                cantidad = (item["cantidad"] as? Number)?.toDouble() ?: 0.0,
                precioUnitario = (item["precioUnitario"] as? Number)?.toDouble() ?: 0.0,
                subtotal = (item["subtotal"] as? Number)?.toDouble() ?: 0.0
            )
        }
        return Cotizacion(
            id = documento.id,
            vendedorUid = documento.getString("vendedorUid").orEmpty(),
            cliente = documento.getString("cliente").orEmpty(),
            items = items,
            notas = documento.getString("notas").orEmpty(),
            subtotal = documento.getDouble("subtotal") ?: documento.getLong("subtotal")?.toDouble() ?: 0.0,
            iva = documento.getDouble("iva") ?: 0.19,
            total = documento.getDouble("total") ?: documento.getLong("total")?.toDouble() ?: 0.0,
            estado = documento.getString("estado") ?: "pendiente",
            fotoRuta = documento.getString("fotoRuta"),
            latitud = documento.getDouble("latitud"),
            longitud = documento.getDouble("longitud"),
            creadoEn = documento.marcaDeTiempo("creadoEn"),
            actualizadoEn = documento.marcaDeTiempo("actualizadoEn")
        )
    }

    private fun Cotizacion.toFirestoreMap(): Map<String, Any> = mapOf(
        "vendedorUid" to vendedorUid,
        "cliente" to cliente,
        "items" to items.map { item ->
            mapOf(
                "productoId" to item.productoId,
                "productoNombre" to item.productoNombre,
                "codigoProducto" to item.codigoProducto,
                "cantidad" to item.cantidad,
                "precioUnitario" to item.precioUnitario,
                "subtotal" to item.subtotal
            )
        },
        "notas" to notas,
        "subtotal" to subtotal,
        "iva" to iva,
        "total" to total,
        "estado" to estado
    ) + listOfNotNull(
        fotoRuta?.let { "fotoRuta" to it },
        latitud?.let { "latitud" to it },
        longitud?.let { "longitud" to it }
    )
}
