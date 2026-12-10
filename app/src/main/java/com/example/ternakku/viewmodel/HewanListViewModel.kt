package com.example.ternakku.viewmodel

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

data class HewanListUiState(
    val isLoading: Boolean = false,
    val hewanList: List<Hewan> = emptyList(),
    val errorMessage: String? = null,
    val sessionExpired: Boolean = false, // true bila server menolak token (401/403)
    val searchQuery: String = ""
) {
    // Daftar yang tampil: disaring berdasarkan nama atau jenis (tanpa peduli huruf besar/kecil)
    val filteredList: List<Hewan>
        get() {
            val q = searchQuery.trim()
            return if (q.isEmpty()) {
                hewanList
            } else {
                hewanList.filter {
                    it.nama.contains(q, ignoreCase = true) ||
                            it.jenis.contains(q, ignoreCase = true)
                }
            }
        }
}

class HewanListViewModel(private val repository: HewanRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(HewanListUiState(isLoading = true))
    val uiState: StateFlow<HewanListUiState> = _uiState.asStateFlow()

    // Dipanggil dari layar setiap kali tampil
    fun loadHewan() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = repository.getAll()) {
                is Resource.Success -> _uiState.update {
                    it.copy(isLoading = false, hewanList = result.data)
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

    fun onSearchChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }
}