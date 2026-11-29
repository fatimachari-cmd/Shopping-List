package com.fatimachari.listadecompra.data

import android.util.Log
import com.fatimachari.listadecompra.models.Category
import com.fatimachari.listadecompra.models.Product
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.SetOptions

class ShoppingRepository {

    private val db = FirebaseFirestore.getInstance()
    private val TAG = "MiCesta"

    private fun lista(listId: String) =
        db.collection("lists").document(listId)

    fun listenLists(
        userId: String,
        onChange: (List<Map<String, Any?>>) -> Unit
    ): ListenerRegistration {

        return db.collection("lists")
            .whereArrayContains("members", userId)
            .addSnapshotListener { snapshot, error ->

                if (error != null) {
                    Log.e(TAG, "Error al escuchar listas: ${error.message}")
                    return@addSnapshotListener
                }

                if (snapshot == null) {
                    return@addSnapshotListener
                }

                val listas = mutableListOf<Map<String, Any?>>()

                for (documento in snapshot.documents) {
                    val datos = documento.data.orEmpty().toMutableMap()
                    datos["id"] = documento.id
                    listas.add(datos)
                }

                onChange(listas)
            }
    }

    fun createList(
        listId: String,
        title: String,
        ownerId: String,
        onResult: (Boolean) -> Unit
    ) {

        val datos = mapOf(
            "title" to title,
            "ownerId" to ownerId,
            "members" to listOf(ownerId),
            "favoritedBy" to listOf<String>()
        )

        lista(listId).set(datos)
            .addOnSuccessListener {
                onResult(true)
            }
            .addOnFailureListener {
                Log.e(TAG, "Error al crear lista: ${it.message}")
                onResult(false)
            }
    }

    fun updateListName(listId: String, nuevoNombre: String) {

        lista(listId).update("title", nuevoNombre)
            .addOnFailureListener {
                Log.e(TAG, "Error al cambiar nombre: ${it.message}")
            }
    }

    fun updateListFavorite(
        listId: String,
        userId: String,
        esFavorita: Boolean
    ) {

        var cambio: FieldValue

        if (esFavorita) {
            cambio = FieldValue.arrayUnion(userId)
        } else {
            cambio = FieldValue.arrayRemove(userId)
        }

        lista(listId).update("favoritedBy", cambio)
            .addOnFailureListener {
                Log.e(TAG, "Error al actualizar favorito: ${it.message}")
            }
    }

    fun deleteList(listId: String) {

        lista(listId).collection("products").get()
            .addOnSuccessListener { productos ->

                lista(listId).collection("categories").get()
                    .addOnSuccessListener { categorias ->

                        val batch = db.batch()

                        for (producto in productos.documents) {
                            batch.delete(producto.reference)
                        }

                        for (categoria in categorias.documents) {
                            batch.delete(categoria.reference)
                        }

                        batch.delete(lista(listId))

                        batch.commit()
                            .addOnFailureListener {
                                Log.e(TAG, "Error al eliminar lista: ${it.message}")
                            }
                    }
                    .addOnFailureListener {
                        Log.e(TAG, "Error al consultar categorías: ${it.message}")
                    }
            }
            .addOnFailureListener {
                Log.e(TAG, "Error al consultar productos: ${it.message}")
            }
    }

    fun leaveList(listId: String, userId: String) {

        val cambios = mapOf(
            "members" to FieldValue.arrayRemove(userId),
            "favoritedBy" to FieldValue.arrayRemove(userId)
        )

        lista(listId).update(cambios)
            .addOnFailureListener {
                Log.e(TAG, "Error al salir de la lista: ${it.message}")
            }
    }

    fun listenListName(
        listId: String,
        onChange: (String) -> Unit
    ): ListenerRegistration {

        return lista(listId).addSnapshotListener { documento, error ->

            if (error != null) {
                Log.e(TAG, "Error al leer el nombre: ${error.message}")
                return@addSnapshotListener
            }

            if (documento == null) {
                return@addSnapshotListener
            }

            val nombre = documento.getString("title") ?: ""
            onChange(nombre)
        }
    }

    fun sendInvitation(
        listId: String,
        listName: String,
        fromName: String,
        toEmail: String,
        onResult: (Boolean) -> Unit
    ) {

        val datos = mapOf(
            "listId" to listId,
            "listName" to listName,
            "fromName" to fromName,
            "toEmail" to toEmail.trim().lowercase()
        )

        db.collection("invitations").add(datos)
            .addOnSuccessListener {
                onResult(true)
            }
            .addOnFailureListener {
                Log.e(TAG, "Error al enviar invitación: ${it.message}")
                onResult(false)
            }
    }

    fun listenInvitations(
        myEmail: String,
        onChange: (List<Map<String, Any?>>) -> Unit
    ): ListenerRegistration {

        return db.collection("invitations")
            .whereEqualTo("toEmail", myEmail.trim().lowercase())
            .addSnapshotListener { snapshot, error ->

                if (error != null) {
                    Log.e(TAG, "Error al escuchar invitaciones: ${error.message}")
                    return@addSnapshotListener
                }

                if (snapshot == null) {
                    return@addSnapshotListener
                }

                val invitaciones = mutableListOf<Map<String, Any?>>()

                for (documento in snapshot.documents) {
                    val datos = documento.data.orEmpty().toMutableMap()
                    datos["id"] = documento.id
                    invitaciones.add(datos)
                }

                onChange(invitaciones)
            }
    }

    fun acceptInvitation(
        invitationId: String,
        listId: String,
        userId: String
    ) {

        lista(listId).update(
            "members",
            FieldValue.arrayUnion(userId)
        ).addOnCompleteListener {

            db.collection("invitations")
                .document(invitationId)
                .delete()
        }
    }

    fun rejectInvitation(invitationId: String) {

        db.collection("invitations")
            .document(invitationId)
            .delete()
    }

    fun listenCategories(
        listId: String,
        onChange: (List<Category>) -> Unit
    ): ListenerRegistration {

        return lista(listId).collection("categories")
            .addSnapshotListener { snapshot, error ->

                if (error != null) {
                    Log.e(TAG, "Error al escuchar categorías: ${error.message}")
                    return@addSnapshotListener
                }

                if (snapshot == null) {
                    return@addSnapshotListener
                }

                val categorias = mutableListOf<Category>()

                for (documento in snapshot.documents) {

                    val categoria = documento.toObject(Category::class.java)

                    if (categoria != null) {
                        categorias.add(
                            categoria.copy(id = documento.id)
                        )
                    }
                }

                onChange(categorias)
            }
    }

    fun saveCategory(listId: String, category: Category): String {

        val coleccion = lista(listId).collection("categories")

        val documento: com.google.firebase.firestore.DocumentReference

        if (category.id.isEmpty()) {
            documento = coleccion.document()
        } else {
            documento = coleccion.document(category.id)
        }

        documento.set(category.copy(id = documento.id))

        return documento.id
    }

    fun deleteCategory(
        listId: String,
        categoryId: String,
        productIds: List<String>
    ) {

        val batch = db.batch()

        for (id in productIds) {
            batch.delete(
                lista(listId).collection("products").document(id)
            )
        }

        batch.delete(
            lista(listId).collection("categories").document(categoryId)
        )

        batch.commit()
    }

    fun listenProducts(
        listId: String,
        onChange: (List<Product>) -> Unit
    ): ListenerRegistration {

        return lista(listId).collection("products")
            .addSnapshotListener { snapshot, error ->

                if (error != null) {
                    Log.e(TAG, "Error al escuchar productos: ${error.message}")
                    return@addSnapshotListener
                }

                if (snapshot == null) {
                    return@addSnapshotListener
                }

                val productos = mutableListOf<Product>()

                for (documento in snapshot.documents) {

                    val producto = documento.toObject(Product::class.java)

                    if (producto != null) {
                        productos.add(
                            producto.copy(id = documento.id)
                        )
                    }
                }

                onChange(productos)
            }
    }

    fun saveProduct(listId: String, product: Product) {

        val coleccion = lista(listId).collection("products")

        val documento: com.google.firebase.firestore.DocumentReference

        if (product.id.isEmpty()) {
            documento = coleccion.document()
        } else {
            documento = coleccion.document(product.id)
        }

        documento.set(product.copy(id = documento.id))
    }

    fun deleteProduct(listId: String, productId: String) {

        lista(listId).collection("products")
            .document(productId)
            .delete()
    }

    fun saveUserPhoto(userId: String, fotoBase64: String) {

        db.collection("users").document(userId)
            .set(
                mapOf("photo" to fotoBase64),
                SetOptions.merge()
            )
            .addOnFailureListener {
                Log.e(TAG, "Error al guardar la foto: ${it.message}")
            }
    }

    fun listenUserPhoto(
        userId: String,
        onChange: (String) -> Unit
    ): ListenerRegistration {

        return db.collection("users").document(userId)
            .addSnapshotListener { documento, error ->

                if (error != null) {
                    Log.e(TAG, "Error al leer la foto: ${error.message}")
                    return@addSnapshotListener
                }

                val foto = documento?.getString("photo") ?: ""
                onChange(foto)
            }
    }
}