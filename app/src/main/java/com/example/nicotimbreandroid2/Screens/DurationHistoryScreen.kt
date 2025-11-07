package com.example.nicotimbreandroid2.Screens

import android.util.Log
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.nicotimbreandroid2.Composables.BottomBar
import com.example.nicotimbreandroid2.SensorFirebase.DurationChangeRecord
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun DurationHistoryScreen(navController: NavHostController) {
    var records by remember { mutableStateOf<List<DurationChangeRecord>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    DisposableEffect(Unit) {
        val db = Firebase.firestore
        val listener = db.collection("timbre/config/duration_history")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("DurationHistoryScreen", "Error al escuchar historial de duración", error)
                    errorMessage = "Error al cargar el historial."
                    isLoading = false
                    return@addSnapshotListener
                }

                if (snapshot != null) {
                    try {
                        val newRecords = snapshot.documents.mapNotNull { doc ->
                            doc.toObject(DurationChangeRecord::class.java)
                        }
                        records = newRecords
                    } catch (e: Exception) {
                        Log.e("DurationHistoryScreen", "Error al pasar los datos de historial", e)
                        errorMessage = "Un error inesperado impidió cargar el historial."
                    } finally {
                        isLoading = false
                    }
                }
            }

        onDispose {
            listener.remove()
        }
    }

    Scaffold(
        bottomBar = { BottomBar(navController) }
    ) { paddingValues ->
        Column(modifier = Modifier.padding(paddingValues).padding(16.dp)) {
            Text("Historial de Cambios de Duración", style = androidx.compose.material3.MaterialTheme.typography.headlineSmall)

            if (isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else if (errorMessage != null) {
                Text(text = errorMessage ?: "Ha ocurrido un error desconocido.")
            } else if (records.isEmpty()) {
                Text("No se han registrado cambios de duración.")
            } else {
                LazyColumn {
                    items(records) { record ->
                        val formattedDate = record.timestamp?.toDate()?.let {
                            SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault()).format(it)
                        } ?: "Fecha desconocida"
                        Text(text = "Duración cambiada a: ${record.newDuration}s el $formattedDate")
                    }
                }
            }
        }
    }
}