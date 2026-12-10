package com.example.ternakku.ui.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.data.model.Hewan
import com.example.ternakku.data.model.HewanStatus
import com.example.ternakku.ui.util.formatRupiah
import com.example.ternakku.viewmodel.AppViewModelProvider
import com.example.ternakku.viewmodel.AuthViewModel
import com.example.ternakku.viewmodel.HewanListViewModel
import androidx.compose.material3.LinearProgressIndicator

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onLoggedOut: () -> Unit,
    onHewanClick: (Int) -> Unit,
    onAddClick: () -> Unit,
    authViewModel: AuthViewModel = viewModel(factory = AppViewModelProvider.Factory),
    hewanViewModel: HewanListViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val username by authViewModel.username.collectAsStateWithLifecycle()
    val state by hewanViewModel.uiState.collectAsStateWithLifecycle()
    val focusManager = LocalFocusManager.current

    // Muat data setiap kali layar ini tampil (pertama kali dan saat kembali dari layar lain)
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        hewanViewModel.loadHewan()
    }

    // Token ditolak server (kedaluwarsa/tidak valid): hapus sesi, kembali ke Login
    LaunchedEffect(state.sessionExpired) {
        if (state.sessionExpired) authViewModel.logout(onLoggedOut)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("TernakKU") },
                actions = {
                    TextButton(onClick = { hewanViewModel.loadHewan() }) { Text("Muat ulang") }
                    TextButton(onClick = { authViewModel.logout(onLoggedOut) }) { Text("Keluar") }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(onClick = onAddClick) { Text("Tambah") }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            if (state.isLoading && state.hewanList.isNotEmpty()) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }
            Text(
                text = "Halo, ${username ?: "-"}",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )

            // Kolom pencarian hanya muncul bila sudah ada data untuk dicari
            if (state.hewanList.isNotEmpty()) {
                OutlinedTextField(
                    value = state.searchQuery,
                    onValueChange = hewanViewModel::onSearchChange,
                    label = { Text("Cari nama atau jenis") },
                    singleLine = true,
                    trailingIcon = {
                        if (state.searchQuery.isNotEmpty()) {
                            TextButton(onClick = { hewanViewModel.onSearchChange("") }) {
                                Text("Bersihkan")
                            }
                        }
                    },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                )

                if (state.searchQuery.isNotBlank()) {
                    Text(
                        text = "Ditemukan ${state.filteredList.size} dari ${state.hewanList.size} hewan",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                    )
                }
            }

            // Gagal memuat ulang, tapi data lama masih ditampilkan
            if (state.errorMessage != null && state.hewanList.isNotEmpty()) {
                Text(
                    text = state.errorMessage!!,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                when {
                    state.isLoading && state.hewanList.isEmpty() -> {
                        CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                    }
                    state.errorMessage != null && state.hewanList.isEmpty() -> {
                        Column(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = state.errorMessage!!,
                                color = MaterialTheme.colorScheme.error
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(onClick = { hewanViewModel.loadHewan() }) {
                                Text("Coba lagi")
                            }
                        }
                    }
                    state.hewanList.isEmpty() -> {
                        Text(
                            text = "Belum ada data hewan. Tekan Tambah untuk membuat.",
                            modifier = Modifier
                                .align(Alignment.Center)
                                .padding(24.dp)
                        )
                    }
                    else -> {
                        val shown = state.filteredList
                        if (shown.isEmpty()) {
                            Text(
                                text = "Tidak ada hewan yang cocok dengan \"${state.searchQuery.trim()}\"",
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .padding(24.dp)
                            )
                        } else {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(
                                    start = 16.dp, top = 16.dp, end = 16.dp, bottom = 88.dp
                                ),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(shown, key = { it.id }) { hewan ->
                                    HewanCard(hewan) { onHewanClick(hewan.id) }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HewanCard(hewan: Hewan, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = hewan.nama,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                val tersedia = hewan.status == HewanStatus.TERSEDIA
                Text(
                    text = if (tersedia) "Tersedia" else "Terjual",
                    color = if (tersedia) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.error
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text("Jenis: ${hewan.jenis}")
            Text("Lahir: ${hewan.tanggalLahir ?: "-"}")
            Text(
                text = formatRupiah(hewan.harga),
                style = MaterialTheme.typography.titleSmall
            )
        }
    }
}