package com.example.ternakku.data.model

import com.google.gson.annotations.SerializedName

// Nilai status yang diterima backend (ENUM di tabel Hewans)
object HewanStatus {
    const val TERSEDIA = "tersedia"
    const val TERJUAL = "terjual"
}

data class Hewan(
    val id: Int,
    val nama: String,
    val jenis: String,
    @SerializedName("tanggal_lahir")
    val tanggalLahir: String? = null,
    val harga: Int,
    val status: String,
    val createdAt: String? = null,
    val updatedAt: String? = null
)

// Body untuk POST (tambah) dan PUT (ubah)
data class HewanRequest(
    val nama: String,
    val jenis: String,
    @SerializedName("tanggal_lahir")
    val tanggalLahir: String? = null,
    val harga: Int,
    val status: String
)

// ===== Response =====

data class HewanListResponse(
    val success: Boolean,
    val message: String,
    val data: List<Hewan>
)

data class HewanResponse(
    val success: Boolean,
    val message: String,
    val data: Hewan
)

// Dipakai untuk respons DELETE
data class MessageResponse(
    val success: Boolean? = null,
    val message: String
)