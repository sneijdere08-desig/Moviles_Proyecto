package com.example.moviles_proyecto

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminScreen(
    usuarioDao: UsuarioDao,
    onCerrarSesion: () -> Unit
) {
    val usuarios by usuarioDao.obtenerTodos().collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()

    var mostrarDialogoCrear by remember { mutableStateOf(false) }
    var usuarioAEditar by remember { mutableStateOf<Usuario?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Panel de Administración") },
                actions = {
                    TextButton(onClick = onCerrarSesion) {
                        Text("Salir")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { mostrarDialogoCrear = true }) {
                Text(
                    text = "+ Nuevo",
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }
    ) { paddingValues ->
        if (usuarios.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Text("No hay usuarios registrados")
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 12.dp)
            ) {
                items(usuarios, key = { it.id }) { usuario ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = usuario.nombre,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = usuario.correo,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Text(
                                    text = "Rol: ${usuario.rol}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Row {
                                TextButton(onClick = { usuarioAEditar = usuario }) {
                                    Text("Editar")
                                }
                                TextButton(onClick = {
                                    scope.launch { usuarioDao.eliminar(usuario) }
                                }) {
                                    Text(
                                        text = "Eliminar",
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (mostrarDialogoCrear) {
        DialogoUsuario(
            titulo = "Nuevo Usuario",
            usuarioInicial = null,
            onDismiss = { mostrarDialogoCrear = false },
            onConfirm = { nombre, correo, password, rol ->
                scope.launch {
                    usuarioDao.insertar(
                        Usuario(
                            nombre = nombre,
                            correo = correo,
                            password = password,
                            rol = rol
                        )
                    )
                    mostrarDialogoCrear = false
                }
            }
        )
    }

    usuarioAEditar?.let { usuario ->
        DialogoUsuario(
            titulo = "Editar Usuario",
            usuarioInicial = usuario,
            onDismiss = { usuarioAEditar = null },
            onConfirm = { nombre, correo, password, rol ->
                scope.launch {
                    usuarioDao.actualizar(
                        usuario.copy(
                            nombre = nombre,
                            correo = correo,
                            password = password,
                            rol = rol
                        )
                    )
                    usuarioAEditar = null
                }
            }
        )
    }
}

@Composable
private fun DialogoUsuario(
    titulo: String,
    usuarioInicial: Usuario?,
    onDismiss: () -> Unit,
    onConfirm: (String, String, String, String) -> Unit
) {
    var nombre by remember { mutableStateOf(usuarioInicial?.nombre ?: "") }
    var correo by remember { mutableStateOf(usuarioInicial?.correo ?: "") }
    var password by remember { mutableStateOf(usuarioInicial?.password ?: "") }
    var rol by remember { mutableStateOf(usuarioInicial?.rol ?: "user") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(titulo) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    label = { Text("Nombre") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = correo,
                    onValueChange = { correo = it },
                    label = { Text("Correo") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Contraseña") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Rol:")
                    FilterChip(
                        selected = rol == "user",
                        onClick = { rol = "user" },
                        label = { Text("user") }
                    )
                    FilterChip(
                        selected = rol == "admin",
                        onClick = { rol = "admin" },
                        label = { Text("admin") }
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (nombre.isNotBlank() && correo.isNotBlank() && password.isNotBlank()) {
                        onConfirm(nombre.trim(), correo.trim(), password.trim(), rol)
                    }
                }
            ) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}