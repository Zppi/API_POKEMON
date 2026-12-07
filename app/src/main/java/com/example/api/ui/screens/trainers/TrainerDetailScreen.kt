package com.example.api.ui.screens.trainers

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.api.UiState
import com.example.api.data.remote.dto.TrainerDto

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrainerDetailScreen(
    id: Int,
    onBack: () -> Unit,
    onPokemonClick: (Int) -> Unit,
    onEditProfile: () -> Unit,
    vm: TrainerDetailViewModel = viewModel(factory = TrainerDetailViewModel.factory(id))
) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    val isMe by vm.isMe.collectAsStateWithLifecycle()

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        topBar = {
            TopAppBar(
                title = { Text((state as? UiState.Succes)?.data?.name ?: "Entrenador") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Atras")
                    }
                }
            )
        }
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

                is UiState.Succes -> TrainerContent(s.data, isMe, onPokemonClick, onEditProfile)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TrainerContent(
    trainer: TrainerDto,
    isMe: Boolean,
    onPokemonClick: (Int) -> Unit,
    onEditProfile: () -> Unit
) {
    val equipo = trainer.pokemon.orEmpty()
    val desde = trainer.created_at?.takeIf { it.length >= 7 }
        ?.let { "${it.substring(5, 7)}/${it.substring(0, 4)}" }

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(88.dp)
                ) {
                    Box(contentAlignment = Alignment.Center){
                        Text(
                            trainer.name.firstOrNull()?.uppercase() ?: "?",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
                Text(trainer.name, style = MaterialTheme.typography.headlineSmall)
                AssistChip(onClick = {}, label = {Text(trainer.region)})

                Card(Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("${equipo.size}", style = MaterialTheme.typography.titleLarge)
                            Text("Pokemon", style = MaterialTheme.typography.bodySmall)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(desde ?: "-", style = MaterialTheme.typography.titleLarge)
                            Text("Entrenador desde", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }

                if (isMe){
                    FilledTonalButton(onClick = onEditProfile, modifier = Modifier.fillMaxWidth()) {
                        Text("Editar perfil")
                    }
                }
            }
        }

        if(equipo.isEmpty()){
            item(span = { GridItemSpan(maxLineSpan)}){
                Text(
                    "Este entrenador aun no tiene pokemon",
                    modifier = Modifier.fillMaxWidth().padding(24.dp)
                )
            }
        }else {
            items(equipo, key = {it.id}){ p->
                ElevatedCard(onClick = {onPokemonClick(p.id)}) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        AsyncImage(
                            model = p.sprite_url,
                            contentDescription = p.nombre,
                            modifier = Modifier.size(96.dp)
                        )
                        Text(p.nombre, style = MaterialTheme.typography.titleMedium)
                        Text("Nv ${p.nivel}", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}