package com.example.api.data.remote

import com.example.api.data.remote.dto.AuthResponse
import com.example.api.data.remote.dto.LoginRequest
import com.example.api.data.remote.dto.MessageResponse
import com.example.api.data.remote.dto.RegisterRequest
import retrofit2.http.Body
import retrofit2.http.POST

interface PokeApiService{
    @POST("register")
    suspend fun register(@Body body: RegisterRequest) : AuthResponse

    @POST("login")
    suspend fun login(@Body body: LoginRequest): AuthResponse

    @POST("logout")
    suspend fun logout(): MessageResponse
}