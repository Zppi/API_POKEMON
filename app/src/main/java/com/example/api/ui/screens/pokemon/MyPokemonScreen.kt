package com.example.api.ui.screens.pokemon

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.api.ui.navigation.MyPokemon
import com.example.api.ui.screens.auth.AuthViewModel


@Composable
fun MyPokemonScreen(
    onLoggedOut: () -> Unit,
    vm: AuthViewModel = viewModel(factory = AuthViewModel.factory)
) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(state.mensaje) {
        if (state.mensaje == "Sesion cerrada") onLoggedOut()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Mi equipo")

        Button(onClick = vm::logout, enabled = !state.cargando) {
            Text("Cerrar sesion")
        }
    }
}
