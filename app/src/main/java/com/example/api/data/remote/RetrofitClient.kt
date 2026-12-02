package com.example.api.data.remote

import com.example.api.data.local.TokenManager
import kotlinx.coroutines.runBlocking
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import com.example.api.BuildConfig

object RetrofitClient {
    private val BASE_URL: String = BuildConfig.BASE_URL

    fun create(session: TokenManager): PokeApiService {
        val client = OkHttpClient.Builder()
            .addInterceptor { chain ->
                val request = chain.request().newBuilder()
                    .header("Accept", "application/json")
                val token = runBlocking { session.getToken() }
                token?.let { request.header("Authorization", "Bearer $it") }
                chain.proceed(request.build())
            }
            .build()

        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(PokeApiService::class.java)
    }
}