package com.example.api.ui.screens.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun AuthApp(vm: AuthViewModel = viewModel(factory = AuthViewModel.factory)) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    var mostarRegistro by rememberSaveable { mutableStateOf(false) }

    when {
        state.cargando && !state.logueando -> {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }

        state.logueando -> {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Sesion iniciada")
                Button(onClick = { vm.logout() }, enabled = !state.cargando) {
                    Text("Cerrar sesion")
                }
                if (state.cargando) CircularProgressIndicator()
                state.mensaje?.let { Text(it) }
            }
        }

        mostarRegistro -> RegisterScreen(
            onBack = { mostarRegistro = false },
            onRegistered = {
                vm.onRegistrado()
                mostarRegistro = false
            }
        )

        else -> LoginScreen(
            onLoggedIn = { vm.onLoggedIn() },
            onRegisterClick = { mostarRegistro = true }
        )
    }
}