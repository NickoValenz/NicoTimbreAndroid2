package com.example.nicotimbreandroid2.SensorFirebase

import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase

@Composable
fun <T : Any> LeerFirebase(
    collection: String,
    document: String,
    valueType: Class<T>
): Triple<T?, Boolean, String?> {
    var data by rememberSaveable { mutableStateOf<T?>(null) }
    var isLoading by rememberSaveable { mutableStateOf(true) }
    var errorMessage by rememberSaveable { mutableStateOf<String?>(null) }

    DisposableEffect(collection, document) {
        val docRef = Firebase.firestore.collection(collection).document(document)

        val listener = docRef.addSnapshotListener { snapshot, e ->
            isLoading = false
            if (e != null) {
                errorMessage = "Error escuchando los cambios: ${e.message}"
                Log.w("FirestoreRead", "Listen failed.", e)
                return@addSnapshotListener
            }

            if (snapshot != null && snapshot.exists()) {
                try {
                    data = snapshot.toObject(valueType)
                    errorMessage = null
                } catch (ex: Exception) {
                    errorMessage = "Error parseando los datos: ${ex.message}"
                }
            } else {
                errorMessage = "El documento no existe"
                Log.d("FirestoreRead", "El documento no fue encontrado")
            }
        }

        // Cuando el composable se va, se ejecuta onDispose para limpiar el listener
        onDispose {
            listener.remove()
            Log.d("FirestoreRead", "Listener para $collection/$document removido.")
        }
    }

    return Triple(data, isLoading, errorMessage)
}
