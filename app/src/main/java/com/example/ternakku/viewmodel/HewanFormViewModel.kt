package com.example.ternakku.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.model.HewanRequest
import com.example.ternakku.data.model.HewanStatus
import com.example.ternakku.data.repository.HewanRepository
import com.example.ternakku.data.repository.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class HewanFormUiState(
    val nama: String = "",
    val jenis: String = "",
    val tanggalLahir: String = "",
    val harga: String = "",
    val status: String = HewanStatus.TERSEDIA,
    val namaError: String? = null,
    val jenisError: String? = null,
    val tanggalError: String? = null,
    val hargaError: String? = null,
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val saveSuccess: Boolean = false,
    val sessionExpired: Boolean = false
)

class HewanFormViewModel(private val repository: HewanRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(HewanFormUiState())
    val uiState: StateFlow<HewanFormUiState> = _uiState.asStateFlow()

    fun onNamaChange(value: String) =
        _uiState.update { it.copy(nama = value, namaError = null, errorMessage = null) }

    fun onJenisChange(value: String) =
        _uiState.update { it.copy(jenis = value, jenisError = null, errorMessage = null) }

    fun onTanggalChange(value: String) =
        _uiState.update { it.copy(tanggalLahir = value, tanggalError = null, errorMessage = null) }

    // Harga hanya menerima angka
    fun onHargaChange(value: String) =
        _uiState.update {
            it.copy(harga = value.filter { c -> c.isDigit() }.take(10), hargaError = null, errorMessage = null)
        }

    fun onStatusChange(value: String) =
        _uiState.update { it.copy(status = value) }

    fun save() {
        val s = _uiState.value

        val namaError = if (s.nama.isBlank()) "Nama wajib diisi" else null
        val jenisError = if (s.jenis.isBlank()) "Jenis wajib diisi" else null
        val tanggalError = validateTanggal(s.tanggalLahir)
        val hargaInt = s.harga.toIntOrNull()
        val hargaError = when {
            s.harga.isBlank() -> "Harga wajib diisi"
            hargaInt == null -> "Harga terlalu besar"
            hargaInt <= 0 -> "Harga harus lebih dari 0"
            else -> null
        }

        if (namaError != null || jenisError != null || tanggalError != null || hargaError != null) {
            _uiState.update {
                it.copy(
                    namaError = namaError,
                    jenisError = jenisError,
                    tanggalError = tanggalError,
                    hargaError = hargaError
                )
            }
            return
        }

        val request = HewanRequest(
            nama = s.nama.trim(),
            jenis = s.jenis.trim(),
            tanggalLahir = s.tanggalLahir.trim().ifBlank { null },
            harga = hargaInt!!,
            status = s.status
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null) }
            when (val result = repository.create(request)) {
                is Resource.Success ->
                    _uiState.update { it.copy(isSaving = false, saveSuccess = true) }
                is Resource.Error ->
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            errorMessage = result.message,
                            sessionExpired = result.sessionExpired
                        )
                    }
            }
        }
    }

    // Tanggal boleh kosong; bila diisi harus yyyy-MM-dd, valid, dan tidak di masa depan
    private fun validateTanggal(value: String): String? {
        val text = value.trim()
        if (text.isEmpty()) return null
        if (!Regex("""\d{4}-\d{2}-\d{2}""").matches(text)) {
            return "Format tanggal harus yyyy-MM-dd, contoh 2024-05-20"
        }
        val format = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }
        val date = try {
            format.parse(text)
        } catch (e: Exception) {
            null
        } ?: return "Tanggal tidak valid"
        if (date.after(Date())) return "Tanggal lahir tidak boleh di masa depan"
        return null
    }
}