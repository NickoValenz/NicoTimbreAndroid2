package com.example.nicotimbreandroid2.SensorFirebase

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp


@Composable
fun EjemploEscritura() {
    var valor by rememberSaveable { mutableStateOf("0") }

    // 1. Leemos los datos en tiempo real desde Firestore
    val (actuatorData, isLoading, errorMessage) = LeerFirebase(
        collection = "actuator_control",
        document = "control1",
        valueType = ActuatorControl::class.java
    )

    Column(modifier = Modifier.padding(16.dp)) {
        if (isLoading) {
            CircularProgressIndicator()
            return
        }
        if (errorMessage != null) {
            Text(text = "Error: $errorMessage")
            return
        }

        // 2. Switch para prender/apagar el buzzer
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Buzzer")
            Switch(
                checked = actuatorData?.enabled ?: false,
                onCheckedChange = {
                    val dataToUpdate = mapOf("enabled" to it)
                    escribirFirebase("actuator_control", "control1", dataToUpdate)
                }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 3. Campo para la intensidad
        OutlinedTextField(
            value = valor,
            onValueChange = { newValue ->
                if (newValue.isEmpty() || newValue.toIntOrNull() in 0..100) {
                    valor = newValue
                }
            },
            label = { Text("Intensidad (0-100)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = {
                // 4. Actualizamos solo el campo de intensidad
                val intensityValue = valor.toIntOrNull() ?: 0
                val dataToUpdate = mapOf("intensity" to intensityValue)
                escribirFirebase(
                    collection = "actuator_control",
                    document = "control1",
                    data = dataToUpdate
                )
            }
        ) {
            Text("Enviar Intensidad")
        }
    }
}

data class ActuatorControl(
    var enabled: Boolean = false,
    var intensity: Int = 0,
    var last_update: Long = 0,
    var mode: String = "manual"
) {
    constructor() : this(false, 0, 0, "manual")
}