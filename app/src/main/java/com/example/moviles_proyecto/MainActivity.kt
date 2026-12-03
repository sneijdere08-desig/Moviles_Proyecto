package com.example.moviles_proyecto

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.moviles_proyecto.ui.theme.Moviles_ProyectoTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Moviles_ProyectoTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    AppNavigation(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun AppNavigation(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val usuarioDao = remember { AppDatabase.getDatabase(context).usuarioDao() }
    val navController = rememberNavController()
    var usuarioActual by remember { mutableStateOf<Usuario?>(null) }

    NavHost(
        navController = navController,
        startDestination = "login",
        modifier = modifier
    ) {
        composable("login") {
            LoginScreen(
                usuarioDao = usuarioDao,
                onLoginSuccess = { usuario ->
                    usuarioActual = usuario
                    val destino = if (usuario.rol == "admin") "admin" else "home"
                    navController.navigate(destino) {
                        popUpTo("login") { inclusive = true }
                    }
                },
                onNavigateToRegistro = {
                    navController.navigate("registro")
                }
            )
        }

        composable("registro") {
            RegistroScreen(
                usuarioDao = usuarioDao,
                onRegistroSuccess = {
                    navController.popBackStack()
                }
            )
        }

        composable("home") {
            val usuario = usuarioActual
            if (usuario != null) {
                HomeScreen(
                    usuario = usuario,
                    onCerrarSesion = {
                        usuarioActual = null
                        navController.navigate("login") {
                            popUpTo("home") { inclusive = true }
                        }
                    }
                )
            }
        }

        composable("admin") {
            AdminScreen(
                usuarioDao = usuarioDao,
                onCerrarSesion = {
                    usuarioActual = null
                    navController.navigate("login") {
                        popUpTo("admin") { inclusive = true }
                    }
                }
            )
        }
    }
}

// =====================================================================
// PANTALLAS PROVISIONALES (Borrar cuando se suban
// sus archivos LoginScreen.kt, RegistroScreen.kt, HomeScreen.kt y AdminScreen.kt)
// =====================================================================

@Composable
fun LoginScreen(
    usuarioDao: UsuarioDao,
    onLoginSuccess: (Usuario) -> Unit,
    onNavigateToRegistro: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Pantalla Login (Provisional)")
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = {
            onLoginSuccess(Usuario(1, "Admin Prueba", "admin@app.com", "1234", "admin"))
        }) {
            Text("Simular Login Admin")
        }
        Spacer(modifier = Modifier.height(8.dp))
        Button(onClick = onNavigateToRegistro) {
            Text("Ir a Registro")
        }
    }
}

@Composable
fun RegistroScreen(
    usuarioDao: UsuarioDao,
    onRegistroSuccess: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Pantalla Registro (Provisional)")
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = onRegistroSuccess) {
            Text("Volver a Login")
        }
    }
}

@Composable
fun HomeScreen(
    usuario: Usuario,
    onCerrarSesion: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Bienvenido, ${usuario.nombre}")
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = onCerrarSesion) {
            Text("Cerrar Sesión")
        }
    }
}

@Composable
fun AdminScreen(
    usuarioDao: UsuarioDao,
    onCerrarSesion: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Panel de Administración (Provisional)")
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = onCerrarSesion) {
            Text("Cerrar Sesión")
        }
    }
}