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
        }
    }
}