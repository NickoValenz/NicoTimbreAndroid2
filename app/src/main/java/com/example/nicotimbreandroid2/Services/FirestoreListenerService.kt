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
import com.example.nicotimbreandroid2.SensorFirebase.TimbreControl
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration

class FirestoreListenerService : Service() {

    private var firestoreListener: ListenerRegistration? = null
    private var wasRingingPreviously = false
    private var wasEnabledPreviously: Boolean? = null // Nullable para el primer chequeo

    companion object {
        const val FOREGROUND_NOTIFICATION_ID = 1
        const val TIMBRE_NOTIFICATION_ID = 2
        const val SYSTEM_NOTIFICATION_ID = 3
        const val CHANNEL_ID = "TIMBRE_CHANNEL_ID"
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        setupFirestoreListener()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = "Alertas de Timbre"
            val descriptionText = "Notificaciones sobre el estado y activación del timbre."
            val importance = NotificationManager.IMPORTANCE_HIGH
            val channel = NotificationChannel(CHANNEL_ID, name, importance).apply {
                description = descriptionText
            }
            val notificationManager: NotificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun setupFirestoreListener() {
        val db = FirebaseFirestore.getInstance()
        val docRef = db.collection("timbre").document("config")

        firestoreListener = docRef.addSnapshotListener { snapshot, e ->
            if (e != null) { return@addSnapshotListener }

            if (snapshot != null && snapshot.exists()) {
                val timbreControl = snapshot.toObject(TimbreControl::class.java)

                // Lógica para el Timbre (isRinging)
                val isCurrentlyRinging = timbreControl?.isRinging ?: false
                if (isCurrentlyRinging && !wasRingingPreviously) {
                    showTimbreNotification()
                    registerActivation()
                }
                wasRingingPreviously = isCurrentlyRinging

                // Lógica para el Sistema (enabled)
                val isCurrentlyEnabled = timbreControl?.enabled ?: false
                if (wasEnabledPreviously != null && isCurrentlyEnabled != wasEnabledPreviously) {
                    showSystemStatusNotification(isCurrentlyEnabled)
                }
                wasEnabledPreviously = isCurrentlyEnabled
            }
        }
    }

    private fun registerActivation() {
        val db = FirebaseFirestore.getInstance()
        val activationData = hashMapOf("timestamp" to FieldValue.serverTimestamp())
        db.collection("timbre").document("config").collection("activations").add(activationData)
    }

    private fun showTimbreNotification() {
        val builder = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setContentTitle("¡Timbre Activado!")
            .setContentText("Alguien está en la puerta.")
            .setPriority(NotificationCompat.PRIORITY_HIGH)

        try {
            NotificationManagerCompat.from(this).notify(TIMBRE_NOTIFICATION_ID, builder.build())
        } catch (e: SecurityException) { Log.e("FirestoreListener", "Error de permiso", e) }
    }

    private fun showSystemStatusNotification(isEnabled: Boolean) {
        val title = if (isEnabled) "Sistema Activado" else "Sistema Desactivado"
        val message = if (isEnabled) "La protección del timbre está activa." else "La protección del timbre se ha detenido."

        val builder = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_lock)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)

        try {
            NotificationManagerCompat.from(this).notify(SYSTEM_NOTIFICATION_ID, builder.build())
        } catch (e: SecurityException) { Log.e("FirestoreListener", "Error de permiso", e) }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startForeground(FOREGROUND_NOTIFICATION_ID, createForegroundNotification())
        return START_STICKY
    }

    private fun createForegroundNotification(): Notification {
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_popup_reminder)
            .setContentTitle("Protección Activa")
            .setContentText("Escuchando el estado del timbre en segundo plano.")
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    override fun onDestroy() {
        super.onDestroy()
        firestoreListener?.remove()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
