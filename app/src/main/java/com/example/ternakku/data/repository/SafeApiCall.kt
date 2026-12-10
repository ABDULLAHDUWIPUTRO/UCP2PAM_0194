package com.example.ternakku.data.repository

import com.example.ternakku.data.model.ErrorResponse
import com.google.gson.Gson
import com.google.gson.JsonParseException
import kotlinx.coroutines.CancellationException
import retrofit2.Response
import java.io.IOException
import java.net.SocketTimeoutException

// Membungkus pemanggilan API: menangani sukses, error HTTP, dan masalah jaringan.
// checkSession = false dipakai untuk login/register, karena 401 di sana berarti
// "email/password salah", bukan "sesi habis".
suspend fun <T> safeApiCall(
    checkSession: Boolean = true,
    call: suspend () -> Response<T>
): Resource<T> {
    return try {
        val response = call()
        if (response.isSuccessful) {
            val body = response.body()
            if (body != null) Resource.Success(body)
            else Resource.Error("Respons dari server kosong")
        } else {
            val expired = checkSession && (response.code() == 401 || response.code() == 403)
            Resource.Error(parseErrorMessage(response), sessionExpired = expired)
        }
    } catch (e: CancellationException) {
        // Layar ditutup saat request berjalan: bukan error, teruskan pembatalannya
        throw e
    } catch (e: SocketTimeoutException) {
        // Harus di atas IOException karena turunannya
        Resource.Error("Server tidak merespons. Coba lagi beberapa saat.")
    } catch (e: IOException) {
        Resource.Error("Tidak dapat terhubung ke server. Pastikan backend sedang berjalan.")
    } catch (e: JsonParseException) {
        Resource.Error("Format respons server tidak dikenali")
    } catch (e: Exception) {
        Resource.Error(e.message ?: "Terjadi kesalahan yang tidak terduga")
    }
}

private fun <T> parseErrorMessage(response: Response<T>): String {
    val fallback = "Terjadi kesalahan (kode ${response.code()})"
    val raw = response.errorBody()?.string()
    if (raw.isNullOrBlank()) return fallback
    return try {
        val err = Gson().fromJson(raw, ErrorResponse::class.java)
        err.errors?.firstOrNull()?.msg ?: err.message ?: fallback
    } catch (e: Exception) {
        fallback
    }
}