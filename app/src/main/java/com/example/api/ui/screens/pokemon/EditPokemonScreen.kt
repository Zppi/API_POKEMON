package com.example.api.ui.screens.pokemon

import android.widget.Button
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SuggestionChip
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
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

private val tiposRapidos = listOf(
    "fire", "water", "grass", "electric", "normal", "psychic", "ghost", "dragon"
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun EditPokemonScreen(
    id: Int,
    onBack: () -> Unit,
    vm: EditPokemonViewModel = viewModel(factory = EditPokemonViewModel.factory(id))
) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var confirmarSalir by remember { mutableStateOf(false) }

    LaunchedEffect(state.done) {
        if (state.done) {
            state.toast?.let { Toast.makeText(context, it, Toast.LENGTH_LONG).show() }
            onBack()
        }
    }

    BackHandler(enabled = state.hasChanges) { confirmarSalir = true }
    val intentarSalir = { if (state.hasChanges) confirmarSalir = true else onBack() }

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        topBar = {
            TopAppBar(
                title = { Text("Editar Pojkemon") },
                navigationIcon = {
                    IconButton(onClick = intentarSalir) {
                        Text("<-")
                    }
                }
            )
        }
    ) { padding ->
        Box(
            Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when {
                state.isLoading ->
                    CircularProgressIndicator(Modifier.align(Alignment.Center))

                state.loadError != null -> Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(state.loadError!!, color = MaterialTheme.colorScheme.error)
                    Button(onClick = vm::load) { Text("Reintentar") }
                }

                else -> Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .imePadding()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    OutlinedTextField(
                        value = state.nombre,
                        onValueChange = vm::onNombreChange,
                        label = {Text("Nombre")},
                        isError = state.fieldErrors["nombre"] != null,
                        supportingText = {
                            Text(state.fieldErrors["nombre"] ?: if (state.nombreChanged) "Modificado" else "")
                        },
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = state.tipo,
                        onValueChange = vm::onTipoChange,
                        label = {Text("Tipo")},
                        isError = state.fieldErrors["tipo"] != null,
                        supportingText = {
                            Text(state.fieldErrors["tipo"] ?: if(state.tipoChanged) "Modificado" else "")
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        tiposRapidos.forEach { t->
                            SuggestionChip(onClick = {vm.onTipoChange(t)}, label = {Text(t)})
                        }
                    }
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            val original = state.original?.nivel
                            Text(
                                if (state.nivelChanged) " Nivel: $original -> ${state.nivel}"
                                else "Nivel: ${state.nivel}",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Slider(
                                value = state.nivel.toFloat(),
                                onValueChange = {vm.onNivelChange(it.toInt())},
                                valueRange = 1f..100f,
                                steps = 98
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(onClick = {vm.addNivel(-1)}) {Text("-1") }
                                OutlinedButton(onClick = { vm.addNivel(1)}) { Text("+1") }
                                OutlinedButton(onClick = { vm.addNivel(5)}) { Text("+5") }
                            }
                            state.fieldErrors["nivel"]?.let {
                                Text(it, color = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                    state.errorMessage?.let {
                        Text(it, color = MaterialTheme.colorScheme.error)
                    }
                    Button(
                        onClick = vm::save,
                        enabled = state.hasChanges && !state.isSaving,
                        modifier = Modifier.fillMaxWidth().height(56.dp)
                    ){
                        if (state.isSaving) CircularProgressIndicator(Modifier.size(24.dp))
                        else Text("Guardar cambios")
                    }
                    if (state.hasChanges){
                        Text(
                            "${state.changesCount} camios sin guardar",
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        )
                    }
                }
            }
        }
    }

    if (confirmarSalir){
        AlertDialog(
            onDismissRequest = {confirmarSalir = false},
            title = {Text("Descartar cambios?")},
            text = {Text("Los cambios que hiciste no se guardaran")},
            confirmButton = {
                TextButton(onClick = {confirmarSalir = false; onBack()}) {Text("Descartar") }
            },
            dismissButton = {
                TextButton(onClick = {confirmarSalir = false}) {Text("Seguir editando") }
            }
        )
    }
}