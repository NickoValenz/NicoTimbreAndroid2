package com.example.nicotimbreandroid2.SensorFirebase

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun EjemploLectura(){
    // Llamamos a LeerFirebase con la colección y el documento correctos.
    // Asumiré que el documento que quieres leer se llama "data1".
    // Si tiene otro nombre, por favor, cámbialo aquí.
    val (sensorData, isLoading, errorMessage) = LeerFirebase(
        collection = "sensor_data",
        document = "data1", // <-- CAMBIA ESTO SI TU DOCUMENTO TIENE OTRO NOMBRE
        valueType = RawSensorData::class.java
    )

    Column(modifier = Modifier.padding(16.dp)) {
        if (isLoading) {
            Text("Cargando datos del sensor...")
        } else if (errorMessage != null) {
            Text("Error: $errorMessage")
        } else {
            Text("Sensor Raw Value: ${sensorData?.raw_value ?: "No disponible"}")
            Text("Última actualización: ${sensorData?.last_update?.toDate()?.toString() ?: "No disponible"}")
        }
    }
}