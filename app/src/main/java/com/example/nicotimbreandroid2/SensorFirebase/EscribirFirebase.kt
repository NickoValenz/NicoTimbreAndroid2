package com.example.nicotimbreandroid2.SensorFirebase

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.firestore
import com.google.firebase.firestore.ktx.firestore

fun escribirFirebase(
    collection: String,
    document: String,
    data: Any,
    onSuccess: () -> Unit = {},
    onError: (String) -> Unit = {}
) {
    val db = Firebase.firestore

    Log.d("FirestoreWrite", "Iniciando escritura en: $collection/$document")
    Log.d("FirestoreWrite", "Datos a escribir: $data")

    db.collection(collection).document(document)
        .set(data, SetOptions.merge()) // Usamos merge para actualizar campos sin borrar los demás
        .addOnSuccessListener {
            Log.d("FirestoreWrite", "✅ Documento escrito/actualizado exitosamente en $collection/$document")
            onSuccess()
        }
        .addOnFailureListener { e ->
            Log.e("FirestoreWrite", "❌ Error escribiendo en $collection/$document", e)
            onError("Error: ${e.message}")
        }
}
