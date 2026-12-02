package com.example.api.data.remote

import com.example.api.data.local.TokenManager
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(private val tokenManager: TokenManager) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val token = runBlocking { tokenManager.getToken() }

        val request = chain.request().newBuilder().header("Accept", "application/json")
            .apply { if (token != null) header("Authorization", "Bearer $token") }.build()
        return chain.proceed(request)
    }
}