package com.example.ternakku.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.model.Hewan
import com.example.ternakku.data.repository.HewanRepository
import com.example.ternakku.data.repository.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HewanDetailUiState(
    val isLoading: Boolean = true,
    val hewan: Hewan? = null,
    val errorMessage: String? = null,
    val isDeleting: Boolean = false,
    val deleted: Boolean = false,
    val deleteError: String? = null,
    val sessionExpired: Boolean = false
)

class HewanDetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: HewanRepository
) : ViewModel() {

    // "id" berasal dari argumen route: detail/{id}
    private val hewanId: Int = checkNotNull(savedStateHandle.get<Int>("id"))

    private val _uiState = MutableStateFlow(HewanDetailUiState())
    val uiState: StateFlow<HewanDetailUiState> = _uiState.asStateFlow()

    // Dipanggil dari layar setiap kali tampil (tanpa init), supaya data selalu segar
    fun loadDetail() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = repository.getById(hewanId)) {
                is Resource.Success -> _uiState.update {
                    it.copy(isLoading = false, hewan = result.data)
                }
                is Resource.Error -> _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = result.message,
                        sessionExpired = result.sessionExpired
                    )
                }
            }
        }
    }

    fun deleteHewan() {
        if (_uiState.value.isDeleting) return
        viewModelScope.launch {
            _uiState.update { it.copy(isDeleting = true, deleteError = null) }
            when (val result = repository.delete(hewanId)) {
                is Resource.Success -> _uiState.update {
                    it.copy(isDeleting = false, deleted = true)
                }
                is Resource.Error -> _uiState.update {
                    it.copy(
                        isDeleting = false,
                        deleteError = result.message,
                        sessionExpired = result.sessionExpired
                    )
                }
            }
        }
    }
}