package com.example.api.data.remote

import com.example.api.BuildConfig
import com.example.api.data.local.TokenManager
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object NetworkModule {
    private val BASE_URL: String = BuildConfig.BASE_URL

    fun createApi(tokenManager: TokenManager): PokeApiService {
        val client =
            OkHttpClient.Builder().addInterceptor(AuthInterceptor(tokenManager)).connectTimeout(
                15, TimeUnit.SECONDS).readTimeout(15, TimeUnit.SECONDS).build()

        return Retrofit.Builder().baseUrl(BASE_URL).client(client).addConverterFactory(
            GsonConverterFactory.create()).build().create(PokeApiService::class.java)
    }
}