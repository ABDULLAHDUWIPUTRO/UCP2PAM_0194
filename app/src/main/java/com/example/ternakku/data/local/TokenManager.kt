package com.example.ternakku.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking

// Satu instance DataStore per aplikasi
private val Context.dataStore by preferencesDataStore(name = "ternakku_prefs")

class TokenManager(context: Context) {

    private val appContext = context.applicationContext

    companion object {
        private val TOKEN_KEY = stringPreferencesKey("jwt_token")
        private val USERNAME_KEY = stringPreferencesKey("username")
    }

    // Flow: UI bisa memantau perubahan token (misal untuk auto-login)
    val tokenFlow: Flow<String?> = appContext.dataStore.data.map { it[TOKEN_KEY] }
    val usernameFlow: Flow<String?> = appContext.dataStore.data.map { it[USERNAME_KEY] }

    suspend fun getToken(): String? = tokenFlow.first()

    // Dipakai AuthInterceptor, yang berjalan di thread jaringan (bukan thread utama)
    fun getTokenBlocking(): String? = runBlocking { getToken() }

    suspend fun saveSession(token: String, username: String) {
        appContext.dataStore.edit { prefs ->
            prefs[TOKEN_KEY] = token
            prefs[USERNAME_KEY] = username
        }
    }

    suspend fun clearSession() {
        appContext.dataStore.edit { it.clear() }
    }
}