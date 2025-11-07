package com.example.nicotimbreandroid2.SensorFirebase

import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore
import com.google.firebase.firestore.ktx.firestore
import kotlinx.coroutines.awaitCancellation

@Composable
fun <T : Any> LeerFirebase(
    collection: String,
    document: String,
    valueType: Class<T>
): Triple<T?, Boolean, String?> {
    var data by rememberSaveable { mutableStateOf<T?>(null) }
    var isLoading by rememberSaveable { mutableStateOf(true) }
    var errorMessage by rememberSaveable { mutableStateOf<String?>(null) }

    val db = Firebase.firestore

    LaunchedEffect(collection, document) {
        val docRef = db.collection(collection).document(document)

        val registration = docRef.addSnapshotListener { snapshot, e ->
            if (e != null) {
                errorMessage = "Error escuchando los cambios: ${e.message}"
                isLoading = false
                Log.w("FirestoreRead", "Listen failed.", e)
                return@addSnapshotListener
            }

            if (snapshot != null && snapshot.exists()) {
                try {
                    val value = snapshot.toObject(valueType)
                    data = value
                    isLoading = false
                    errorMessage = null
                    Log.d("FirestoreRead", "Documento actualizado: $data")
                } catch (ex: Exception) {
                    errorMessage = "Error parseando los datos: ${ex.message}"
                    isLoading = false
                }
            } else {
                errorMessage = "El documento no existe"
                isLoading = false
                Log.d("FirestoreRead", "El documento no fue encontrado")
            }
        }

        try {
            awaitCancellation()
        } finally {
            registration.remove()
        }
    }

    return Triple(data, isLoading, errorMessage)
}
