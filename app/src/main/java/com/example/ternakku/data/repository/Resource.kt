package com.example.ternakku.data.repository

// Pembungkus hasil: sukses membawa data, error membawa pesan
sealed class Resource<out T> {
    data class Success<T>(val data: T) : Resource<T>()
    data class Error(
        val message: String,
        val sessionExpired: Boolean = false // true bila token ditolak server (401/403)
    ) : Resource<Nothing>()
}

inline fun <T, R> Resource<T>.map(transform: (T) -> R): Resource<R> = when (this) {
    is Resource.Success -> Resource.Success(transform(data))
    is Resource.Error -> this
}