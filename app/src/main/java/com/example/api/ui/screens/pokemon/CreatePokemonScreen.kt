package com.example.api.ui.screens.pokemon

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

private val tiposSugeridos = listOf(
    "fire", "water", "grass", "electric", "normal", "psychic", "ghost", "dragon"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreatePokemonScreen(
    onBack: () -> Unit,
    onSaved: (Int) -> Unit,
    vm: PokemonFormViewModel = viewModel(factory = PokemonFormViewModel.Factory)
) {
    val state by vm.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(state.savedPokemonId) {
        state.savedPokemonId?.let(onSaved)
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        topBar = {
            TopAppBar(
                title = { Text("Capturar Pokemon") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Text("Descartar")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .imePadding().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text(
                        state.nombre.ifBlank { "Nombre del pokemon" },
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text("Nivel ${state.nivel}")
                }
            }

            OutlinedTextField(
                value = state.nombre,
                onValueChange = vm::onNombreChange,
                label = {Text("Nombre")},
                isError = state.fieldErrors["nombre"] != null,
                supportingText = state.fieldErrors["nombre"]?.let { { Text(it)} },
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Text(
                "El sprite se completa automaticamente desde PokeAPI",
                style = MaterialTheme.typography.bodySmall
            )

            OutlinedTextField(
                value = state.tipo,
                onValueChange = vm::onTipoChange,
                label = {Text("Tipo (ej. grass p poison)")},
                isError = state.fieldErrors["tipo"] != null,
                supportingText = state.fieldErrors["tipo"]?.let { {Text(it)} },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                tiposSugeridos.forEach { tipo ->
                    SuggestionChip(
                        onClick = {vm.onTipoChange(tipo)},
                        label = { Text(tipo)}
                    )
                }
            }

            Text("Nivel ${state.nivel}", style = MaterialTheme.typography.titleMedium)
            Slider(
                value = state.nivel.toFloat(),
                onValueChange = {vm.onNivelChange(it.toInt())},
                valueRange = 1f..100f,
                steps = 98
            )
            state.fieldErrors["nivel"]?.let {
                Text(it, color = MaterialTheme.colorScheme.error)
            }

            state.errorMessage?.let {
                Text(it, color = MaterialTheme.colorScheme.error)
            }

            Button(
                onClick = vm::save,
                enabled = !state.isLoading,
                modifier = Modifier.fillMaxWidth().height(54.dp)
            ) {
                if (state.isLoading) CircularProgressIndicator(Modifier.height(24.dp))
                else Text("Capturar")
            }
        }
    }
}