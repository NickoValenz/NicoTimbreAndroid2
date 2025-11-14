package com.example.nicotimbreandroid2.Screens

import android.util.Log
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.nicotimbreandroid2.SensorFirebase.Activation
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import java.text.SimpleDateFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MotionNotificationsScreen(navController: NavHostController) {
    var activations by remember { mutableStateOf<List<Activation>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    DisposableEffect(Unit) {
        val db = Firebase.firestore
        val listener = db.collection("motion_sensor/config/history") // CORREGIDO: Apunta al historial del sensor
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("MotionHistory", "Error al escuchar historial", error)
                    isLoading = false
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    activations = snapshot.toObjects(Activation::class.java)
                    isLoading = false
                }
            }
        onDispose { listener.remove() }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Notificaciones de Movimiento") },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(modifier = Modifier.padding(paddingValues).padding(16.dp)) {
            if (isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            } else if (activations.isEmpty()) {
                Text("No se han detectado movimientos.")
            } else {
                LazyColumn {
                    items(activations) {
                        val formattedDate = it.timestamp?.toDate()?.let {
                            SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault()).format(it)
                        } ?: "Fecha desconocida"
                        Text(text = "Movimiento detectado: $formattedDate")
                    }
                }
            }
        }
    }
}