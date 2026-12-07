package com.example.api.ui.screens.pokemon

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.api.UiState
import com.example.api.ui.components.TypeChip

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PokemonDetailScreen(
    id: Int,
    onBack: () -> Unit,
    onEdit: (Int) -> Unit,
    onTrainerClick: (Int) -> Unit,
    vm: PokemonDetailViewModel = viewModel(factory = PokemonDetailViewModel.factory(id))
) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    val isOwner by vm.isOwner.collectAsStateWithLifecycle()
    val released by vm.released.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var confirmarLiberar by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { vm.messages.collect { snackbarHostState.showSnackbar(it) } }
    LaunchedEffect(released) { if (released) onBack() }

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        topBar = {
            TopAppBar(
                title = { Text("Detalle") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Text("<-")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Box(Modifier
            .fillMaxSize()
            .padding(padding)) {
            when (val s = state) {
                UiState.Loading -> CircularProgressIndicator(Modifier.align(Alignment.Center))

                is UiState.Error -> Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(s.message, color = MaterialTheme.colorScheme.error)
                    Button(onClick = vm::load) { Text("Reintentar") }
                }

                is UiState.Succes -> {
                    val p = s.data
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        AsyncImage(
                            model = p.sprite_url,
                            contentDescription = p.nombre,
                            modifier = Modifier.size(180.dp)
                        )
                        Text(p.nombre, style = MaterialTheme.typography.headlineMedium)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            p.tipos.forEach { TypeChip(it) }
                        }
                        Card(Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Nivel ${p.nivel}/ 100", style = MaterialTheme.typography.titleMedium)
                                LinearProgressIndicator(
                                    progress = {p.nivel/100f},
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                        p.trainer?.let { t->
                            Card(onClick = {onTrainerClick(t.id)}, modifier = Modifier.fillMaxWidth()) {
                                Column(Modifier.padding(16.dp)) {
                                    Text("Entrenador", style = MaterialTheme.typography.labelMedium)
                                    Text(t.name, style = MaterialTheme.typography.titleMedium)
                                    Text("Region: ${t.region}")
                                }
                            }
                        }

                        if (isOwner){
                            Button(onClick = {onEdit(p.id)}, modifier = Modifier.fillMaxWidth()) {
                                Text("Editar")
                            }
                            OutlinedButton(
                                onClick = {confirmarLiberar = true},
                                modifier = Modifier.fillMaxWidth()
                            ) { Text("Liberar")}
                        }
                    }

                    if (confirmarLiberar){
                        AlertDialog(
                            onDismissRequest = {confirmarLiberar = false},
                            title = { Text("Liberar a ${p.nombre} ?")},
                            text = {Text("Esta accion no se puede deshacer")},
                            confirmButton = {
                                TextButton(onClick = {confirmarLiberar = false; vm.release()}) {
                                    Text("Liberar")
                                }
                            },
                            dismissButton = {
                                TextButton(onClick = {confirmarLiberar = false}) {Text("Cancelar") }
                            }
                        )
                    }
                }
            }
        }
    }

}
