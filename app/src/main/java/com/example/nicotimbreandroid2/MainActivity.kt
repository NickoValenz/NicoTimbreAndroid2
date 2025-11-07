package com.example.nicotimbreandroid2

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import com.example.nicotimbreandroid2.NavController.NavController
import com.example.nicotimbreandroid2.Services.FirestoreListenerService
import com.example.nicotimbreandroid2.ui.theme.NicoTimbreAndroid2Theme

class MainActivity : ComponentActivity() {

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            Log.d("MainActivity", "Permiso de notificación CONCEDIDO.")
            startFirestoreListenerService()
        } else {
            Log.d("MainActivity", "Permiso de notificación DENEGADO.")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        askNotificationPermissionAndStartService()

        setContent {
            NicoTimbreAndroid2Theme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    NavController()
                }
            }
        }
    }

    private fun askNotificationPermissionAndStartService() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            when {
                ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED -> {
                    Log.d("MainActivity", "El permiso ya estaba concedido. Iniciando servicio.")
                    startFirestoreListenerService()
                }
                else -> {
                    Log.d("MainActivity", "Solicitando permiso de notificación.")
                    requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }
        } else {
            Log.d("MainActivity", "Versión de Android inferior a 13. Iniciando servicio directamente.")
            startFirestoreListenerService()
        }
    }

    private fun startFirestoreListenerService() {
        val intent = Intent(this, FirestoreListenerService::class.java)
        // Usamos startForegroundService para ser compatibles con Android 8+
        ContextCompat.startForegroundService(this, intent)
        Log.d("MainActivity", "Llamada a startForegroundService realizada.")
    }
}
