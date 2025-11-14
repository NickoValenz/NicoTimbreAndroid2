package com.example.nicotimbreandroid2.NavController

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.nicotimbreandroid2.Screens.DurationHistoryScreen
import com.example.nicotimbreandroid2.Screens.LoginScreen
import com.example.nicotimbreandroid2.Screens.PrincipalScreen

@Composable
fun NavController(){
    val navController = rememberNavController()
<<<<<<< Updated upstream
    NavHost(navController, startDestination = "login"){
        composable("login"){
            LoginScreen(navController)
        }
        composable("principal") {
            PrincipalScreen(navController)
        }
        // La ruta "notificaciones" ahora muestra la nueva pantalla de historial de duración
        composable("notificaciones"){
            DurationHistoryScreen(navController)
=======
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val bottomBarRoutes = setOf("home", "settings")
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
            startDestination = "principal", // Ruta inicial actualizada
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("principal") { PrincipalScreen(navController) }
            composable("segunda") { SegundaScreen(navController) }
            composable("home") { HomeScreen(navController) }
            composable("settings") { SettingsScreen(navController) }
            composable("control_panel") { ControlPanelScreen(navController) }
            composable("activity_log") { DurationHistoryScreen(navController) }
            composable("motion_notifications") { MotionNotificationsScreen(navController) }
>>>>>>> Stashed changes
        }
    }
}