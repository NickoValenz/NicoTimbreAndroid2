package com.example.nicotimbreandroid2.Services

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.nicotimbreandroid2.SensorFirebase.MotionSensorControl
import com.example.nicotimbreandroid2.SensorFirebase.TimbreControl
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration

class FirestoreListenerService : Service() {

    private var timbreListener: ListenerRegistration? = null
    private var motionListener: ListenerRegistration? = null

    // Rastreadores de estado para notificar solo en el cambio
    private var wasBuzzerEnabled: Boolean? = null
    private var wasBuzzerRinging: Boolean? = null
    private var wasMotionEnabled: Boolean? = null
    private var wasMotionDetecting: Boolean? = null

    companion object {
        const val FOREGROUND_ID = 1
        const val BUZZER_STATUS_ID = 10
        const val BUZZER_RINGING_ID = 11
        const val MOTION_STATUS_ID = 20
        const val MOTION_DETECTING_ID = 21
        const val CHANNEL_ID = "TIMBRE_ALERTS_CHANNEL"
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        setupListeners()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = "Alertas de Sensores"
            val descriptionText = "Notificaciones de Timbre y Sensor de Movimiento"
            val importance = NotificationManager.IMPORTANCE_HIGH
            val channel = NotificationChannel(CHANNEL_ID, name, importance).apply { description = descriptionText }
            (getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager).createNotificationChannel(channel)
        }
    }

    private fun setupListeners() {
        val db = FirebaseFirestore.getInstance()

        // Listener para el Timbre/Buzzer
        timbreListener = db.collection("timbre").document("config").addSnapshotListener { snapshot, e ->
            if (e != null || snapshot == null || !snapshot.exists()) return@addSnapshotListener
            val control = snapshot.toObject(TimbreControl::class.java) ?: return@addSnapshotListener

            // CORREGIDO: Registrar historial también al activar/desactivar y usar la ruta correcta
            if (wasBuzzerEnabled != null && control.enabled != wasBuzzerEnabled) {
                showNotification(if (control.enabled) "Buzzer Activado" else "Buzzer Desactivado", "El sistema de timbre ha cambiado de estado.", BUZZER_STATUS_ID)
                registerHistory("timbre/config/duration_history")
            }
            wasBuzzerEnabled = control.enabled

            if (wasBuzzerRinging != null && control.isRinging && wasBuzzerRinging == false) {
                showNotification("¡Timbre Sonando!", "Alguien está en la puerta.", BUZZER_RINGING_ID)
                registerHistory("timbre/config/duration_history") // Ruta corregida
            }
            wasBuzzerRinging = control.isRinging
        }

        // Listener para el Sensor de Movimiento
        motionListener = db.collection("motion_sensor").document("config").addSnapshotListener { snapshot, e ->
            if (e != null || snapshot == null || !snapshot.exists()) return@addSnapshotListener
            val control = snapshot.toObject(MotionSensorControl::class.java) ?: return@addSnapshotListener

            // CORREGIDO: Registrar historial también al activar/desactivar
            if (wasMotionEnabled != null && control.enabled != wasMotionEnabled) {
                showNotification(if (control.enabled) "Sensor de Movimiento Activado" else "Sensor de Movimiento Desactivado", "El sensor ha cambiado de estado.", MOTION_STATUS_ID)
                registerHistory("motion_sensor/config/history")
            }
            wasMotionEnabled = control.enabled

            if (wasMotionDetecting != null && control.isDetecting && wasMotionDetecting == false) {
                showNotification("¡Movimiento Detectado!", "Se ha detectado actividad en el área.", MOTION_DETECTING_ID)
                registerHistory("motion_sensor/config/history")
            }
            wasMotionDetecting = control.isDetecting
        }
    }

    private fun registerHistory(path: String) {
        val db = FirebaseFirestore.getInstance()
        val record = hashMapOf("timestamp" to FieldValue.serverTimestamp())
        db.collection(path).add(record)
            .addOnSuccessListener { Log.d("FirestoreListener", "Registro exitoso en $path") }
            .addOnFailureListener { e -> Log.e("FirestoreListener", "Error al registrar en $path", e) }
    }

    private fun showNotification(title: String, text: String, id: Int) {
        val builder = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(text)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
        try {
            NotificationManagerCompat.from(this).notify(id, builder.build())
        } catch (e: SecurityException) {
            Log.e("FirestoreListener", "Error de permiso al notificar", e)
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startForeground(FOREGROUND_ID, createForegroundNotification())
        return START_STICKY
    }

    private fun createForegroundNotification(): Notification {
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Protección Activa")
            .setContentText("Escuchando el estado de los sensores.")
            .setSmallIcon(android.R.drawable.ic_popup_reminder)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    override fun onDestroy() {
        super.onDestroy()
        timbreListener?.remove()
        motionListener?.remove()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}