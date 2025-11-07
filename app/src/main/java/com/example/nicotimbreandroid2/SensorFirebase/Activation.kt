package com.example.nicotimbreandroid2.SensorFirebase

import com.google.firebase.Timestamp

/**
 * Representa un único registro de activación en la subcolección de Firestore.
 * La propiedad es 'var' para ser compatible con la deserialización de Firestore.
 */
data class Activation(
    var timestamp: Timestamp? = null
)
