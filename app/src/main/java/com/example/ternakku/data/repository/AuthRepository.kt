package com.example.ternakku.data.repository

import com.example.ternakku.data.local.TokenManager
import com.example.ternakku.data.model.LoginRequest
import com.example.ternakku.data.model.LoginResponse
import com.example.ternakku.data.model.RegisterRequest
import com.example.ternakku.data.model.RegisterResponse
import com.example.ternakku.data.remote.ApiService
import kotlinx.coroutines.flow.Flow

class AuthRepository(
    private val api: ApiService,
    private val tokenManager: TokenManager
) {
    val tokenFlow: Flow<String?> = tokenManager.tokenFlow
    val usernameFlow: Flow<String?> = tokenManager.usernameFlow

    suspend fun login(email: String, password: String): Resource<LoginResponse> {
        val result = safeApiCall(checkSession = false) {
            api.login(LoginRequest(email.trim(), password))
        }
        // Simpan sesi hanya bila login berhasil
        if (result is Resource.Success) {
            tokenManager.saveSession(result.data.token, result.data.user.username)
        }
        return result
    }

    suspend fun register(
        username: String,
        email: String,
        password: String
    ): Resource<RegisterResponse> = safeApiCall(checkSession = false) {
        api.register(RegisterRequest(username.trim(), email.trim(), password))
    }

    suspend fun logout() = tokenManager.clearSession()
}