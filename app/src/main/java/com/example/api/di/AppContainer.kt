package com.example.api.di

import android.content.Context
import com.example.api.data.local.TokenManager
import com.example.api.data.remote.NetworkModule
import com.example.api.data.repository.AuthRepository
import com.example.api.data.repository.PokemonRepository
import com.example.api.data.repository.TrainerRepository

class AppContainer(context: Context){
    val tokenManager = TokenManager(context)
    private val api = NetworkModule.createApi(tokenManager)
    val authRepository = AuthRepository(api, tokenManager)

    val pokemonRepository = PokemonRepository(api)

    val trainerRepository = TrainerRepository(api)
}