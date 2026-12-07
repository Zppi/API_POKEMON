package com.example.api.ui.components

import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.unit.Dp
import coil.compose.AsyncImage

@Composable
fun PokemonSprite(
    url: String?,
    contentDescription: String?,
    size: Dp,
    modifier: Modifier = Modifier
){
    val reemplazo = rememberVectorPainter(Icons.Filled.Star)
    AsyncImage(
        model = url,
        contentDescription = contentDescription,
        placeholder = reemplazo,
        error = reemplazo,
        fallback = reemplazo,
        modifier = modifier.size(size)
    )
}