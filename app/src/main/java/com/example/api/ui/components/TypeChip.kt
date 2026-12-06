package com.example.api.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val typeColors = mapOf(
    "normal" to Color(0xFFA8A77A), "fire" to Color(0xFFEE8130),
    "water" to Color(0xFF6390F0), "electric" to Color(0xFFF7D02C),
    "grass" to Color(0xFF7AC74C), "ice" to Color(0xFF96D9D6),
    "fighting" to Color(0xFFC22E28), "poison" to Color(0xFFA33EA1),
    "ground" to Color(0xFFE2BF65), "flying" to Color(0xFFA98FF3),
    "psychic" to Color(0xFFF95587), "bug" to Color(0xFFA6B91A),
    "rock" to Color(0xFFB6A136), "ghost" to Color(0xFF735797),
    "dragon" to Color(0xFF6F35FC), "dark" to Color(0xFF705746),
    "steel" to Color(0xFFB7B7CE), "fairy" to Color(0xFFD685AD)
)

@Composable
fun TypeChip(tipo: String, modifier: Modifier= Modifier){
    val color = typeColors[tipo.lowercase()] ?: Color.Gray
    Surface(modifier = modifier, shape = RoundedCornerShape(50), color = color) {
        Text(
            text = tipo.replaceFirstChar { it.uppercase() },
            style = MaterialTheme.typography.labelSmall,
            color = Color.White,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}