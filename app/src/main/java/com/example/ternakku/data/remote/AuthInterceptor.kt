package com.example.ternakku.data.remote

import okhttp3.Interceptor
import okhttp3.Response

// Menyisipkan header "Authorization: Bearer <token>" ke setiap request
// bila token tersedia. Middleware JWT di backend membaca header ini.
class AuthInterceptor(
    private val tokenProvider: () -> String?
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val builder = chain.request().newBuilder()
        val token = tokenProvider()
        if (!token.isNullOrBlank()) {
            builder.addHeader("Authorization", "Bearer $token")
        }
        return chain.proceed(builder.build())
    }
}