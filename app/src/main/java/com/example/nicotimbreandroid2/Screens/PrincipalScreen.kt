package com.example.nicotimbreandroid2.Screens

<<<<<<< Updated upstream
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
=======
import android.util.Log
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
>>>>>>> Stashed changes
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
<<<<<<< Updated upstream
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.nicotimbreandroid2.Composables.BottomBar
import com.example.nicotimbreandroid2.SensorFirebase.LeerFirebase
import com.example.nicotimbreandroid2.SensorFirebase.TimbreControl
import com.example.nicotimbreandroid2.SensorFirebase.escribirFirebase
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase

@Composable
fun PrincipalScreen(navController: NavHostController) {

    val (timbreData, isLoading, errorMessage) = LeerFirebase(
        collection = "timbre",
        document = "config",
        valueType = TimbreControl::class.java
    )
    var activationDurationState by remember { mutableStateOf("") }
    val focusManager = LocalFocusManager.current

    LaunchedEffect(timbreData) {
        if (timbreData != null && timbreData.activationDuration.toString() != activationDurationState) {
            activationDurationState = timbreData.activationDuration.toString()
        }
    }

    Scaffold(
        bottomBar = { BottomBar(navController) }
    ) { paddingValues ->
        Column(
            modifier = Modifier.padding(paddingValues).padding(16.dp)
        ) {
            // ... (código de título, loading, etc. sin cambios)
            Text("Control del Timbre Inteligente", style = MaterialTheme.typography.headlineSmall)
            Spacer(modifier = Modifier.height(24.dp))

            // --- Controles --- 
            // Switch y Slider (sin cambios)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Activar Timbre")
                Switch(
                    checked = timbreData?.enabled ?: false,
                    onCheckedChange = { isChecked ->
                         escribirFirebase("timbre", "config", mapOf("enabled" to isChecked))
                    }
                )
            }
            Spacer(modifier = Modifier.height(24.dp))
            Text("Rango de Detección: ${timbreData?.detectionRange ?: 100} cm")
            Slider(
                value = timbreData?.detectionRange?.toFloat() ?: 100f,
                onValueChange = { range ->
                    escribirFirebase("timbre", "config", mapOf("detectionRange" to range.toInt()))
                },
                valueRange = 10f..300f,
                steps = 28
            )
            Spacer(modifier = Modifier.height(24.dp))

            // --- Campo de Duración con NUEVA LÓGICA DE REGISTRO ---
            OutlinedTextField(
                value = activationDurationState,
                onValueChange = { activationDurationState = it },
                label = { Text("Duración de Activación (segundos)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier
                    .fillMaxWidth()
                    .onFocusChanged {
                        if (!it.isFocused) {
                            val duration = activationDurationState.toIntOrNull()
                            if (duration != null && duration != timbreData?.activationDuration) {
                                // 1. Actualiza el valor principal
                                escribirFirebase("timbre", "config", mapOf("activationDuration" to duration))

                                // 2. Crea un registro en la nueva subcolección
                                val record = hashMapOf(
                                    "newDuration" to duration,
                                    "timestamp" to FieldValue.serverTimestamp()
                                )
                                Firebase.firestore.collection("timbre/config/duration_history").add(record)
                            }
                        }
                    }
            )

            Spacer(modifier = Modifier.height(24.dp))
            
            // Card de estado (sin cambios)
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    val estado = if (timbreData?.isRinging == true) "SONANDO" else "En espera"
                    Text("Estado: $estado")
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("El historial se encuentra en la pestaña de la campana.")
                }
=======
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
fun PrincipalScreen(navController: NavHostController) {
    var isLoading by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    Column(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Filled.Home, // Usar .Filled para seguridad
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
            // Boton para Iniciar Sesion con Google
            Button(
                onClick = {
                    coroutineScope.launch {
                        isLoading = true
                        try {
                            val webClientId = context.getString(R.string.default_web_client_id)

                            val credentialManager = CredentialManager.create(context)
                            val googleIdOption = GetGoogleIdOption.Builder()
                                .setFilterByAuthorizedAccounts(false)
                                .setServerClientId(webClientId)
                                .build()

                            val request = GetCredentialRequest.Builder()
                                .addCredentialOption(googleIdOption)
                                .build()

                            val result = credentialManager.getCredential(context, request)
                            val credential = result.credential

                            if (credential is GoogleIdTokenCredential) {
                                val googleIdToken = credential.idToken
                                val firebaseCredential = GoogleAuthProvider.getCredential(googleIdToken, null)
                                Firebase.auth.signInWithCredential(firebaseCredential).await()
                                navController.navigate("home") { popUpTo(0) }
                            } else {
                                Log.e("PrincipalScreen", "La credencial recibida no es de Google.")
                            }

                        } catch (e: GetCredentialException) {
                            Log.e("PrincipalScreen", "Error al obtener la credencial de Google", e)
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
                navController.navigate("segunda") { 
                    popUpTo("principal") { inclusive = true }
                }
            }) {
                Text("O iniciar sesion manualmente")
>>>>>>> Stashed changes
            }
        }
    }
}
