package com.example.nicotimbreandroid2.NavController

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.nicotimbreandroid2.Composables.BottomBar
import com.example.nicotimbreandroid2.Screens.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NavController() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val bottomBarRoutes = setOf("home", "settings")
    //aqui veo cuales pantalla les pongo el TopBar
    val screensWithUpButton = setOf("control_panel", "activity_log", "motion_notifications")

    Scaffold(
        topBar = {
            if (currentRoute in screensWithUpButton) {
                TopAppBar(
                    title = {
                        val title = when (currentRoute) {
                            "control_panel" -> "Panel de Control"
                            "activity_log" -> "Registro de Actividad"
                            "motion_notifications" -> "Notificaciones"
                            else -> ""
                        }
                        Text(title)
                    },
                    navigationIcon = {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Volver"
                            )
                        }
                    }
                )
            }
        },
        bottomBar = {
            if (currentRoute in bottomBarRoutes) {
                BottomBar(navController = navController)
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "auth",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("auth") { AuthScreen(navController) }
            composable("login") { LoginScreen(navController) }
            composable("home") { HomeScreen(navController) }
            composable("settings") { SettingsScreen(navController) }
            composable("control_panel") { ControlPanelScreen(navController) }
            composable("activity_log") { DurationHistoryScreen(navController) }
            composable("motion_notifications") { MotionNotificationsScreen(navController) }
        }
    }
}