package com.example.api.data.remote

import com.example.api.data.remote.dto.AuthResponse
import com.example.api.data.remote.dto.LoginRequest
import com.example.api.data.remote.dto.MessageResponse
import com.example.api.data.remote.dto.RegisterRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface PokePokeApiService{
    @POST("register")
    suspend fun register(@Body body: RegisterRequest) : Response<AuthResponse>

    @POST("login")
    suspend fun login(@Body body: LoginRequest): Response<AuthResponse>

    @POST("logout")
    suspend fun logout(): Response<MessageResponse>
}