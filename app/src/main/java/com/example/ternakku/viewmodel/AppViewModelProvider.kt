package com.example.ternakku.viewmodel

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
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
        initializer {
            HewanDetailViewModel(
                this.createSavedStateHandle(),
                ternakApplication().container.hewanRepository
            )
        }
        initializer {
            HewanFormViewModel(
                this.createSavedStateHandle(),
                ternakApplication().container.hewanRepository
            )
        }
    }
}

fun CreationExtras.ternakApplication(): TernakApplication =
    this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as TernakApplication