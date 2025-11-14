package com.example.nicotimbreandroid2.Screens

import android.util.Log
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialException
import androidx.navigation.NavHostController
import com.example.nicotimbreandroid2.R
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

@Composable
fun AuthScreen(navController: NavHostController) {
    var isLoading by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    Column(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Filled.Home, //me recomienda firestore .Filled para seguridad
            contentDescription = "Logo Timbre",
            modifier = Modifier.size(80.dp),
            tint = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Bienvenido a tu Timbre Inteligente",
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(48.dp))

        if (isLoading) {
            CircularProgressIndicator()
        } else {
            //Boton para Iniciar Sesion con Google
            Button(
                onClick = {
                    coroutineScope.launch {
                        isLoading = true
                        try {
                            //poner desde la autenticacion de google firestore el id cliente web
                            val webClientId = context.getString(R.string.default_web_client_id)

                            val credentialManager = CredentialManager.create(context)
                            val googleIdOption = GetGoogleIdOption.Builder()
                                .setFilterByAuthorizedAccounts(false)
                                .setServerClientId(webClientId) //se usa el id puesto a mano
                                .build()

                            val request = GetCredentialRequest.Builder()
                                .addCredentialOption(googleIdOption)
                                .build()

                            //se obtiene la credencial y se ordenan los parametros que me dan error
                            val result = credentialManager.getCredential(context, request)
                            val credential = result.credential // Ahora sí se resuelve

                            if (credential is GoogleIdTokenCredential) {
                                val googleIdToken = credential.idToken
                                val firebaseCredential = GoogleAuthProvider.getCredential(googleIdToken, null)
                                Firebase.auth.signInWithCredential(firebaseCredential).await()
                                navController.navigate("home") { popUpTo(0) }
                            } else {
                                Log.e("AuthScreen", "La credencial recibida no es de Google.")
                            }

                        } catch (e: GetCredentialException) {
                            Log.e("AuthScreen", "Error al obtener la credencial de Google", e)
                        } finally {
                            isLoading = false
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Iniciar Sesion con Google")
            }

            Spacer(modifier = Modifier.height(16.dp))

            //boton para ir al inicio de sesion manual
            TextButton(onClick = {
                //evitar crasheo de app
                navController.navigate("login") { 
                    popUpTo("auth") { inclusive = true }
                }
            }) {
                Text("O iniciar sesion manualmente")
            }
        }
    }
}
