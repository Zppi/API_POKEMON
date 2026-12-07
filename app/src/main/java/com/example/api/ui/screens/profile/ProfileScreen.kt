package com.example.api.ui.screens.profile

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

private val regiones = listOf(
    "Kanto", "Johto", "Hoenn", "Sinnoh", "Unova", "Kalos", "Alola", "Galar", "Paldea"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    onSessionClosed: () -> Unit,
    vm: ProfileViewModel = viewModel(factory = ProfileViewModel.Factory)
) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    var expandido by remember { mutableStateOf(false) }
    var confirmarLogout by remember { mutableStateOf(false) }
    var confirmarEliminar by remember { mutableStateOf(false) }
    var textoEliminar by remember { mutableStateOf("") }

    LaunchedEffect(state.message) {
        state.message?.let { snackbarHostState.showSnackbar(it); vm.messageShown() }
    }

    LaunchedEffect(state.sessionClosed) {
        if (state.sessionClosed) {
            state.toast?.let { Toast.makeText(context, it, Toast.LENGTH_LONG).show() }
            onSessionClosed()
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        topBar = {
            TopAppBar(
                title = { Text("Mi perfil") },
                actions = { TextButton(onClick = { confirmarLogout = true }) { Text("Salir") } }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Box(
            Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when {
                state.isLoading -> CircularProgressIndicator(Modifier.align(Alignment.Center))

                state.loadError != null -> Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(state.loadError!!, color = MaterialTheme.colorScheme.error)
                    Button(onClick = vm::load) { Text("Reintentar") }
                    OutlinedButton(onClick = vm::logout) { Text("Cerrar sesion") }
                }

                else -> Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .imePadding()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    val total = state.trainer?.pokemon?.size ?: state.trainer?.pokemon_count ?: 0
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(64.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    state.trainer?.name?.firstOrNull()?.uppercase() ?: "?",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                            }
                        }
                        Column(
                            Modifier.padding(start = 16.dp)
                        ) {
                            Text(
                                state.trainer?.name.orEmpty(),
                                style = MaterialTheme.typography.titleLarge
                            )
                            Text(
                                "${state.trainer?.email.orEmpty()} · $total Pokémon",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                    OutlinedTextField(
                        value = state.name,
                        onValueChange = vm::onNameChange,
                        label = { Text("Nombre") },
                        isError = state.fieldErrors["name"] != null,
                        supportingText = {
                            Text(
                                state.fieldErrors["name"]
                                    ?: if (state.nameChanged) "Modificado" else ""
                            )
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Box {
                        OutlinedButton(
                            onClick = { expandido = true },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Region:  ${state.region}" + if (state.regionChanged) "(modificada)" else "")
                        }
                        DropdownMenu(
                            expanded = expandido,
                            onDismissRequest = { expandido = false }) {
                            regiones.forEach { r ->
                                DropdownMenuItem(
                                    text = { Text(r) },
                                    onClick = { vm.onRegionChange(r); expandido = false }
                                )
                            }
                        }
                    }
                    state.errorMessage?.let { Text(it, color = MaterialTheme.colorScheme.error) }

                    Button(
                        onClick = vm::save,
                        enabled = state.hasChanges && !state.isSaving,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                    ) {
                        if (state.isSaving) CircularProgressIndicator(Modifier.size(23.dp))
                        else Text("Guardar cambios")
                    }

                    OutlinedButton(
                        onClick = { confirmarLogout = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Cerrar sesion")
                    }

                    OutlinedCard(
                        modifier = Modifier.fillMaxWidth(), border = BorderStroke(
                            1.dp,
                            MaterialTheme.colorScheme.error
                        )
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            Text("Zona de peligro", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.titleMedium)
                            Text("Eliminar tu cuenta borra tambien todos tus Pokemon.", style = MaterialTheme.typography.bodySmall)
                            TextButton(onClick = { textoEliminar = ""; confirmarEliminar = true }) {
                                Text("Eliminar mi cuenta", color = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }
    }

    if (confirmarLogout){
        AlertDialog(
            onDismissRequest = {confirmarLogout = false},
            title = {Text("Cerrar sesion?")},
            confirmButton = {TextButton(onClick = {confirmarLogout = false; vm.logout()}) { Text("Cerrar sesion")}},
            dismissButton = {TextButton(onClick = {confirmarLogout = false}) { Text("Cancelar") }}
        )
    }

    if (confirmarEliminar) {
        AlertDialog(
            onDismissRequest = { confirmarEliminar = false },
            title = { Text("Eliminar cuenta") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Esta acción no se puede deshacer. Escribe ELIMINAR para confirmar.")
                    OutlinedTextField(value = textoEliminar, onValueChange = { textoEliminar = it }, singleLine = true)
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { confirmarEliminar = false; vm.deleteAccount() },
                    enabled = textoEliminar == "ELIMINAR"
                ) { Text("Eliminar", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { confirmarEliminar = false }) { Text("Cancelar") } }
        )
    }
}