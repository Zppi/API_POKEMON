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

private val tiposPokemon = mapOf(
    "fire" to ("Fuego" to Color(0xFFF08030)),
    "water" to ("Agua" to Color(0xFF6890F0)),
    "grass" to ("Planta" to Color(0xFF78C850)),
    "electric" to ("Eléctrico" to Color(0xFFF8D030)),
    "poison" to ("Veneno" to Color(0xFFA040A0)),
    "normal" to ("Normal" to Color(0xFFA8A878)),
    "psychic" to ("Psíquico" to Color(0xFFF85888)),
    "ice" to ("Hielo" to Color(0xFF98D8D8)),
    "fighting" to ("Lucha" to Color(0xFFC03028)),
    "ground" to ("Tierra" to Color(0xFFE0C068)),
    "flying" to ("Volador" to Color(0xFFA890F0)),
    "bug" to ("Bicho" to Color(0xFFA8B820)),
    "rock" to ("Roca" to Color(0xFFB8A038)),
    "ghost" to ("Fantasma" to Color(0xFF705898)),
    "dragon" to ("Dragón" to Color(0xFF7038F8)),
    "dark" to ("Siniestro" to Color(0xFF705848)),
    "steel" to ("Acero" to Color(0xFFB8B8D0)),
    "fairy" to ("Hada" to Color(0xFFEE99AC))
)

@Composable
fun TypeChip(tipo: String, modifier: Modifier= Modifier){
    val conocido = tiposPokemon[tipo.lowercase()]
    val etiqueta = conocido?.first ?: tipo
    val color = conocido?.second ?: Color(0xFF9E9E9E)

    Surface(modifier = modifier, shape = RoundedCornerShape(8.dp), color = color) {
        Text(
            text = etiqueta,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}