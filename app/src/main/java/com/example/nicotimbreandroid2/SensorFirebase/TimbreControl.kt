package com.example.nicotimbreandroid2.SensorFirebase

/**
 * Representa la configuración principal del timbre en Firestore.
 * El historial de activaciones se guarda en una subcolección aparte.
 */
data class TimbreControl(
    // Controla si el sistema del timbre está activo o no.
    val enabled: Boolean = false,

    // El rango de detección en centímetros para el sensor de ultrasonido.
    val detectionRange: Int = 100,

    // Duración en segundos que el timbre permanecerá sonando.
    val activationDuration: Int = 5,

    // Campo que el Arduino pondrá a 'true' cuando detecte movimiento.
    val isRinging: Boolean = false
) {
    // Constructor vacío requerido por Firestore.
    constructor() : this(false, 100, 5, false)
}
