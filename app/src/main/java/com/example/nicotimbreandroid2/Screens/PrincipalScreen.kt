package com.example.nicotimbreandroid2.Screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController

/**
 * Esta pantalla ha sido reemplazada por HomeScreen y ControlPanelScreen.
 * Se mantiene como placeholder para no romper la navegación existente, pero será eliminada.
 */
@Composable
fun PrincipalScreen(navController: NavHostController) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("Pantalla Principal (obsoleta)")
    }
}