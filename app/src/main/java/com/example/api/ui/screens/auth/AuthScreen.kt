package com.example.api.ui.screens.auth

import androidx.compose.foundation.layout.Arrangement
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
    var mostarRegistro by rememberSaveable {mutableStateOf(false) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    if (mostarRegistro && !state.logueando){
        RegisterScreen(
            onBack = {mostarRegistro = false},
            onRegistered = {
                vm.onRegistrado()
                mostarRegistro = false
            }
        )
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (state.logueando) {
            Text("Sesion iniciada")
            Button(onClick = { vm.logout() }, enabled = !state.cargando) {
                Text("Cerrar sesion")
            }
        } else {
            OutlinedTextField(email, { email = it }, label = { Text("correo") })
            OutlinedTextField(
                password,
                { password = it },
                label = { Text("Contrasenia") },
                visualTransformation = PasswordVisualTransformation()
            )
            Button(
                onClick = {vm.login(email, password)},
                enabled = !state.cargando
            ) {
                Text("Entrar")
            }
            TextButton(onClick = {mostarRegistro = true}){
                Text("Crear cuenta")
            }
        }
        if (state.cargando) CircularProgressIndicator()
        state.mensaje?.let { Text(it) }
    }

}