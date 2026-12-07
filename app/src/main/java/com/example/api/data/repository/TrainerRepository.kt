package com.example.api.data.repository

import com.example.api.data.remote.PokeApiService
import com.example.api.data.remote.dto.UpdateTrainerRequest
import com.example.api.data.safeApiCall

class TrainerRepository(private val api: PokeApiService){
    suspend fun getTrainers(page: Int= 1) = safeApiCall { api.getTrainers(page) }

    suspend fun getTrainer(id: Int) = safeApiCall { api.getTrainer(id).data }

    suspend fun update(id: Int, body: UpdateTrainerRequest)=
        safeApiCall { api.updateTrainer(id,body).data }

    suspend fun delete(id: Int) = safeApiCall { api.deleteTrainer(id) }
}