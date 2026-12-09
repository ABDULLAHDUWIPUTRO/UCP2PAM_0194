package com.example.ternakku

import android.content.Context
import com.example.ternakku.data.local.TokenManager
import com.example.ternakku.data.remote.ApiService
import com.example.ternakku.data.remote.RetrofitClient
import com.example.ternakku.data.repository.AuthRepository
import com.example.ternakku.data.repository.HewanRepository

// Tempat merakit semua dependensi aplikasi (injeksi manual, satu instance saja)
class AppContainer(context: Context) {

    val tokenManager = TokenManager(context)

    private val apiService: ApiService =
        RetrofitClient.createApiService { tokenManager.getTokenBlocking() }

    val authRepository = AuthRepository(apiService, tokenManager)
    val hewanRepository = HewanRepository(apiService)
}