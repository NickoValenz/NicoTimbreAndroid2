package com.example.nicotimbreandroid2.Composables

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState

@Composable
fun BottomBar(navController: NavHostController) {

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    NavigationBar {
        // -- Item de Home --
        NavigationBarItem(
            icon = { Icon(Icons.Filled.Home, contentDescription = "Home") },
            label = { Text("Home") },
            selected = currentDestination?.route == "home",
            onClick = {
                navController.navigate("home") {
                    // Vuelve al inicio del grafo para no apilar pantallas
                    popUpTo(navController.graph.findStartDestination().id) {
                        saveState = true // Guarda el estado de la pantalla de la que sales
                    }
                    // Evita crear una nueva instancia si ya está en la pila
                    launchSingleTop = true
                    // Restaura el estado si vuelves a una pantalla previamente seleccionada
                    restoreState = true
                }
            }
        )

        // -- Item de Settings --
        NavigationBarItem(
            icon = { Icon(Icons.Filled.Settings, contentDescription = "Configuraciones") },
            label = { Text("Configuraciones") },
            selected = currentDestination?.route == "settings",
            onClick = {
                navController.navigate("settings") {
                    popUpTo(navController.graph.findStartDestination().id) {
                        saveState = true
                    }
                    launchSingleTop = true
                    restoreState = true
                }
            }
        )
    }
}
