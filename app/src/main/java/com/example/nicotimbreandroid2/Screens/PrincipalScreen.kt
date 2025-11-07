package com.example.nicotimbreandroid2.Screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.nicotimbreandroid2.Composables.BottomBar
import com.example.nicotimbreandroid2.SensorFirebase.LeerFirebase
import com.example.nicotimbreandroid2.SensorFirebase.TimbreControl
import com.example.nicotimbreandroid2.SensorFirebase.escribirFirebase
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase

@Composable
fun PrincipalScreen(navController: NavHostController) {

    val (timbreData, isLoading, errorMessage) = LeerFirebase(
        collection = "timbre",
        document = "config",
        valueType = TimbreControl::class.java
    )
    var activationDurationState by remember { mutableStateOf("") }
    val focusManager = LocalFocusManager.current

    LaunchedEffect(timbreData) {
        if (timbreData != null && timbreData.activationDuration.toString() != activationDurationState) {
            activationDurationState = timbreData.activationDuration.toString()
        }
    }

    Scaffold(
        bottomBar = { BottomBar(navController) }
    ) { paddingValues ->
        Column(
            modifier = Modifier.padding(paddingValues).padding(16.dp)
        ) {
            // ... (código de título, loading, etc. sin cambios)
            Text("Control del Timbre Inteligente", style = MaterialTheme.typography.headlineSmall)
            Spacer(modifier = Modifier.height(24.dp))

            // --- Controles --- 
            // Switch y Slider (sin cambios)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Activar Timbre")
                Switch(
                    checked = timbreData?.enabled ?: false,
                    onCheckedChange = { isChecked ->
                         escribirFirebase("timbre", "config", mapOf("enabled" to isChecked))
                    }
                )
            }
            Spacer(modifier = Modifier.height(24.dp))
            Text("Rango de Detección: ${timbreData?.detectionRange ?: 100} cm")
            Slider(
                value = timbreData?.detectionRange?.toFloat() ?: 100f,
                onValueChange = { range ->
                    escribirFirebase("timbre", "config", mapOf("detectionRange" to range.toInt()))
                },
                valueRange = 10f..300f,
                steps = 28
            )
            Spacer(modifier = Modifier.height(24.dp))

            // --- Campo de Duración con NUEVA LÓGICA DE REGISTRO ---
            OutlinedTextField(
                value = activationDurationState,
                onValueChange = { activationDurationState = it },
                label = { Text("Duración de Activación (segundos)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier
                    .fillMaxWidth()
                    .onFocusChanged {
                        if (!it.isFocused) {
                            val duration = activationDurationState.toIntOrNull()
                            if (duration != null && duration != timbreData?.activationDuration) {
                                // 1. Actualiza el valor principal
                                escribirFirebase("timbre", "config", mapOf("activationDuration" to duration))

                                // 2. Crea un registro en la nueva subcolección
                                val record = hashMapOf(
                                    "newDuration" to duration,
                                    "timestamp" to FieldValue.serverTimestamp()
                                )
                                Firebase.firestore.collection("timbre/config/duration_history").add(record)
                            }
                        }
                    }
            )

            Spacer(modifier = Modifier.height(24.dp))
            
            // Card de estado (sin cambios)
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    val estado = if (timbreData?.isRinging == true) "SONANDO" else "En espera"
                    Text("Estado: $estado")
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("El historial se encuentra en la pestaña de la campana.")
                }
            }
        }
    }
}