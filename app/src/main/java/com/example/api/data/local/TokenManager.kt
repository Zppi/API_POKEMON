package com.example.api.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import androidx.datastore.preferences.core.intPreferencesKey
private val Context.dataStore by preferencesDataStore(name = "sesion")

class TokenManager(context: Context) {
    private val dataStore = context.applicationContext.dataStore
    private val tokenKey = stringPreferencesKey("token")

    private val trainerIdKey = intPreferencesKey("trainer_id")

    suspend fun getTrainerId(): Int? =
        dataStore.data.map { it[trainerIdKey] }.first()


    suspend fun saveSession(token: String, trainerId: Int){
        dataStore.edit {
            it[tokenKey] = token
            it[trainerIdKey] = trainerId
        }
    }

    suspend fun getToken(): String? =
        dataStore.data.map { it[tokenKey] }.first()

    suspend fun saveToken(token: String) {
        dataStore.edit { it[tokenKey] = token }
    }

    suspend fun clear() {
        dataStore.edit { it.clear() }
    }
}