package com.example.ternakku.viewmodel

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.ternakku.TernakApplication

// Pabrik ViewModel: mengambil repository dari AppContainer
object AppViewModelProvider {
    val Factory = viewModelFactory {
        initializer {
            MainViewModel(ternakApplication().container.authRepository)
        }
        initializer {
            AuthViewModel(ternakApplication().container.authRepository)
        }
        initializer {
            HewanListViewModel(ternakApplication().container.hewanRepository)
        }
        // ViewModel tambah/ubah/detail ditambahkan di langkah berikutnya
    }
}

fun CreationExtras.ternakApplication(): TernakApplication =
    this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as TernakApplication