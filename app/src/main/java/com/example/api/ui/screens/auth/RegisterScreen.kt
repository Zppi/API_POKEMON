package com.example.api.ui.screens.auth

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

private val regiones = listOf(
    "Kanto", "Johto", "Hoenn", "Sinnoh", "Unova", "Kalos", "Alola", "Galar", "Paldea"
)

@Composable
fun RegisterScreen(
    onBack: () -> Unit,
    onRegistered: () -> Unit,
    vm: RegisterViewModel = viewModel(factory = RegisterViewModel.Factory)
) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    var expandido by remember { mutableStateOf(false) }

    LaunchedEffect(state.isRegistered) {
        if (state.isRegistered) onRegistered()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(24.dp)
    ) {
        Text("Crear cuenta", style = MaterialTheme.typography.headlineSmall)

        Campo(state.name, vm::onNameChange, "Nombre", state.fielErros["name"])
        Campo(state.email, vm::onEmailChange, "Correo", state.fielErros["email"])
        Campo(
            state.password,
            vm::onPasswordChange,
            "contra",
            state.fielErros["password"],
            esPassword = true
        )

        Campo(
            state.passwordConfirmation,
            vm::onConfirmatioChange,
            "Confirmar contra",
            state.fielErros["password_confirmation"],
            esPassword = true
        )

        Box{
            OutlinedButton(onClick = {expandido=true}) {
                Text("Region: " + state.region)
            }
            DropdownMenu(expanded = expandido, onDismissRequest = {expandido = false}) {
                regiones.forEach { r->
                    DropdownMenuItem(
                        text = {Text(r)},
                        onClick = {
                            vm.onRegionChange(r)
                            expandido = false
                        }
                    )
                }
            }
        }
        Button(onClick = vm::register, enabled = !state.isLoading) {
            Text("Crear cuenta")
        }
        TextButton(onClick = onBack) {Text("Ya tengo cuenta") }

        if(state.isLoading) CircularProgressIndicator()
        state.errorMessage?.let {
            Text(it, color = MaterialTheme.colorScheme.error)
        }
    }
}

@Composable
private fun Campo(
    valor: String,
    onChange: (String) -> Unit,
    etiqueta: String,
    error: String?,
    esPassword: Boolean = false
) {
    OutlinedTextField(
        value = valor,
        onValueChange = onChange,
        label = { Text(etiqueta) },
        isError = error != null,
        supportingText = error?.let { { Text(it) } },
        visualTransformation = if (esPassword) PasswordVisualTransformation()
        else VisualTransformation.None,
        singleLine = true
    )
}