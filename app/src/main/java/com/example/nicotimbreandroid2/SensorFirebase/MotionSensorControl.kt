package com.example.nicotimbreandroid2.SensorFirebase

/**
 * Representa el estado y la configuración del sensor de movimiento en Firestore.
 */
data class MotionSensorControl(
    // Controla si el sensor de movimiento está activo o no.
    val enabled: Boolean = false,

    // Campo que el Arduino (o una simulación) pondrá a 'true' cuando detecte movimiento.
    val isDetecting: Boolean = false
) {
    // Constructor vacío requerido por Firestore.
    constructor() : this(false, false)
}
