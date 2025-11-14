package com.example.nicotimbreandroid2.Screens

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.nicotimbreandroid2.SensorFirebase.LeerFirebase
import com.example.nicotimbreandroid2.SensorFirebase.MotionSensorControl
import com.example.nicotimbreandroid2.SensorFirebase.TimbreControl
import com.example.nicotimbreandroid2.SensorFirebase.escribirFirebase

@Composable
fun ControlPanelScreen(navController: NavHostController) {
    val context = LocalContext.current

    val (timbreData, isTimbreLoading, timbreError) = LeerFirebase(
        collection = "timbre",
        document = "config",
        valueType = TimbreControl::class.java
    )

    val (motionData, isMotionLoading, motionError) = LeerFirebase(
        collection = "motion_sensor",
        document = "config",
        valueType = MotionSensorControl::class.java
    )

    var activationDurationState by remember { mutableStateOf("") }

    LaunchedEffect(timbreData) {
        if (timbreData != null) {
            activationDurationState = timbreData.activationDuration.toString()
        }
    }

    //esto se maneja de topbar y navcontroler
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        if (isTimbreLoading || (isMotionLoading && motionError != "El documento no existe")) {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            return@Column
        }

        // --- Controles del Timbre / Buzzer ---
        Text("Timbre / Buzzer", style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(8.dp))
        if (timbreData == null && timbreError != null) {
            Button(onClick = { escribirFirebase("timbre", "config", TimbreControl()) }) {
                Text("Inicializar Timbre")
            }
        } else {
            ControlRow("Activar Buzzer") {
                Switch(
                    checked = timbreData?.enabled ?: false,
                    onCheckedChange = { isChecked ->
                        escribirFirebase("timbre", "config", mapOf("enabled" to isChecked))
                    }
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text("Rango de Detección: ${timbreData?.detectionRange ?: 100} cm")
            Slider(
                value = timbreData?.detectionRange?.toFloat() ?: 100f,
                onValueChange = { range ->
                    escribirFirebase("timbre", "config", mapOf("detectionRange" to range.toInt()))
                },
                valueRange = 10f..300f,
                steps = 28
            )
            Spacer(modifier = Modifier.height(16.dp))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = activationDurationState,
                    onValueChange = { activationDurationState = it },
                    label = { Text("Duración (seg)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Button(onClick = {
                    val duration = activationDurationState.toIntOrNull()
                    if (duration != null && duration != timbreData?.activationDuration) {
                        escribirFirebase(
                            collection = "timbre",
                            document = "config",
                            data = mapOf("activationDuration" to duration),
                            onSuccess = {
                                Toast.makeText(context, "Duracion guardada", Toast.LENGTH_SHORT).show()
                            },
                            onError = {
                                Toast.makeText(context, "Error al guardar", Toast.LENGTH_SHORT).show()
                            }
                        )
                    }
                }) {
                    Text("Guardar")
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // --- Controles del Sensor de Movimiento ---
        Text("Sensor de Movimiento", style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(8.dp))

        if (motionData == null && motionError != null) {
            Button(onClick = { escribirFirebase("motion_sensor", "config", MotionSensorControl()) }) {
                Text("Inicializar Sensor")
            }
        } else {
            ControlRow("Activar Sensor") {
                Switch(
                    checked = motionData?.enabled ?: false,
                    onCheckedChange = { isChecked ->
                        escribirFirebase("motion_sensor", "config", mapOf("enabled" to isChecked))
                    }
                )
            }
        }
    }
}

@Composable
private fun ControlRow(title: String, content: @Composable () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(title)
        content()
    }
}
