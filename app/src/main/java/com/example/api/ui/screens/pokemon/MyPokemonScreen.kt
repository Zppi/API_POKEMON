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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.api.UiState
import com.example.api.data.remote.dto.PokemonDto
import com.example.api.ui.components.TypeChip
import com.example.api.ui.screens.auth.AuthViewModel


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyPokemonScreen(
    onPokemonClick: (Int) -> Unit,
    onAddClick: () -> Unit,
    onLoggedOut: () -> Unit,
    vm: PokemonListViewModel = viewModel(factory = PokemonListViewModel.Factory),
    authVm: AuthViewModel = viewModel(factory = AuthViewModel.factory)
) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    val authState by authVm.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        vm.messages.collect { snackbarHostState.showSnackbar(it) }
    }
    LaunchedEffect(authState.mensaje) {
        if (authState.mensaje == "Sesion cerrada") onLoggedOut()
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        topBar = {
            TopAppBar(
                title = { Text("Mi equipo") },
                actions = {
                    TextButton(onClick = authVm::logout) { Text("Salir") }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddClick) {
                Text("Capturar pokemon")
            }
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

                is UiState.Succes ->
                    if (s.data.isEmpty()) {
                        Text(
                            "Aun no tienes pokemones, captura el primero",
                            modifier = Modifier
                                .align(Alignment.Center)
                                .padding(24.dp)
                        )
                    }else{
                        LazyColumn(
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(s.data, key = {it.id}){ pokemon ->
                                PokemonCard(
                                    pokemon = pokemon,
                                    onClick = {onPokemonClick(pokemon.id)},
                                    onRelease = {vm.release(pokemon)}
                                )
                            }
                        }
                    }
            }
        }
    }
}

@Composable
private fun PokemonCard(pokemon: PokemonDto, onClick: () -> Unit, onRelease: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = pokemon.sprite_url,
                contentDescription = pokemon.nombre,
                modifier = Modifier.size(72.dp)
            )
            Column(Modifier
                .weight(1f)
                .padding(horizontal = 12.dp)) {
                Text(pokemon.nombre, style = MaterialTheme.typography.titleMedium)
                Text("Nivel ${pokemon.nivel}", style = MaterialTheme.typography.titleMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    pokemon.tipos.forEach { TypeChip(it) }
                }
            }
            TextButton(onClick = onRelease) { Text("Liberar") }
        }
    }
}
