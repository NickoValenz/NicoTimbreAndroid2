package com.example.nicotimbreandroid2.SensorFirebase

import com.google.firebase.Timestamp

/**
 * Representa un registro de cambio en la duración de la activación.
 * Las propiedades son 'var' para ser compatibles con Firestore.
 */
data class DurationChangeRecord(
    var newDuration: Int = 0,
    var timestamp: Timestamp? = null
)
