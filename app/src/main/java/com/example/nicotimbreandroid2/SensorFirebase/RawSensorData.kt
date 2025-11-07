package com.example.nicotimbreandroid2.SensorFirebase

import com.google.firebase.Timestamp

data class RawSensorData(
    val raw_value: Int = 0,
    val last_update: Timestamp? = null
) {
    // Constructor vacío requerido por Firestore para la deserialización
    constructor() : this(0, null)
}
