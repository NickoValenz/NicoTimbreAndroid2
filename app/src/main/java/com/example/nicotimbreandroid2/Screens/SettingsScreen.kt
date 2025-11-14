package com.example.nicotimbreandroid2.Screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase

@Composable
fun SettingsScreen(navController: NavHostController) {
    // El Column ahora es el elemento raíz, y el padding lo gestiona el NavHost principal
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text("Ajustes", style = MaterialTheme.typography.headlineLarge)
        Spacer(modifier = Modifier.padding(16.dp))

        //opciones del menu con iconos seguros del set "Filled"
        SettingItem("Panel de Control", Icons.Filled.Tune) { navController.navigate("control_panel") }
        SettingItem("Registro de Actividad", Icons.AutoMirrored.Filled.List) { navController.navigate("activity_log") }
        SettingItem("Notificaciones de Movimiento", Icons.Filled.Notifications) { navController.navigate("motion_notifications") }

        Spacer(modifier = Modifier.weight(1f)) // Empuja el botón de logout hacia abajo

        //boton de Cerrar Sesion
        SettingItem("Cerrar Sesion", Icons.AutoMirrored.Filled.ExitToApp, isLogout = true) {
            Firebase.auth.signOut()
            //navega a la pantalla de autenticación inicial
            navController.navigate("auth") {
                popUpTo(0) // Limpia todo el historial de navegación anterior
            }
        }
    }
}

@Composable
private fun SettingItem(title: String, icon: ImageVector, isLogout: Boolean = false, onClick: () -> Unit) {
    val tintColor = if (isLogout) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = title, tint = tintColor)
            Spacer(modifier = Modifier.width(16.dp))
            Text(title, color = if (isLogout) tintColor else Color.Unspecified)
        }
    }
}