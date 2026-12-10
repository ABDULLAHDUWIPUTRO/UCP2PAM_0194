package com.example.ternakku.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.data.model.HewanStatus
import com.example.ternakku.ui.util.formatRupiah
import com.example.ternakku.viewmodel.AppViewModelProvider
import com.example.ternakku.viewmodel.AuthViewModel
import com.example.ternakku.viewmodel.HewanDetailViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HewanDetailScreen(
    onBack: () -> Unit,
    onEdit: (Int) -> Unit,
    onDeleted: () -> Unit,
    onLoggedOut: () -> Unit,
    detailViewModel: HewanDetailViewModel = viewModel(factory = AppViewModelProvider.Factory),
    authViewModel: AuthViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val state by detailViewModel.uiState.collectAsStateWithLifecycle()
    var showConfirm by rememberSaveable { mutableStateOf(false) }

    // Muat data setiap kali layar tampil (pertama kali dan setelah kembali dari Ubah)
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        // Setelah dihapus, jangan muat ulang data yang sudah tidak ada
        if (!state.deleted) detailViewModel.loadDetail()
    }

    // Hapus berhasil: kembali ke Beranda
    LaunchedEffect(state.deleted) {
        if (state.deleted) onDeleted()
    }

    // Token ditolak server: hapus sesi, kembali ke Login
    LaunchedEffect(state.sessionExpired) {
        if (state.sessionExpired) authViewModel.logout(onLoggedOut)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detail Hewan") },
                navigationIcon = {
                    TextButton(onClick = onBack) { Text("Kembali") }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            val hewan = state.hewan
            when {
                state.isLoading && hewan == null -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }
                hewan == null -> {
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = state.errorMessage ?: "Data tidak ditemukan",
                            color = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(onClick = { detailViewModel.loadDetail() }) {
                            Text("Coba lagi")
                        }
                    }
                }
                else -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp)
                    ) {
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = hewan.nama,
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                DetailRow("Jenis", hewan.jenis)
                                DetailRow("Tanggal lahir", hewan.tanggalLahir ?: "-")
                                DetailRow("Harga", formatRupiah(hewan.harga))
                                DetailRow(
                                    "Status",
                                    if (hewan.status == HewanStatus.TERSEDIA) "Tersedia" else "Terjual"
                                )
                                DetailRow("ID", hewan.id.toString())
                            }
                        }

                        // Pesan bila muat ulang gagal, data lama tetap ditampilkan
                        state.errorMessage?.let {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(text = it, color = MaterialTheme.colorScheme.error)
                        }

                        // Pesan bila hapus gagal
                        state.deleteError?.let {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(text = it, color = MaterialTheme.colorScheme.error)
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Button(
                            onClick = { onEdit(hewan.id) },
                            enabled = !state.isDeleting,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Ubah")
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedButton(
                            onClick = { showConfirm = true },
                            enabled = !state.isDeleting,
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = MaterialTheme.colorScheme.error
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            if (state.isDeleting) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Text("Hapus")
                            }
                        }
                    }

                    if (showConfirm) {
                        AlertDialog(
                            onDismissRequest = { showConfirm = false },
                            title = { Text("Hapus hewan?") },
                            text = {
                                Text("Data \"${hewan.nama}\" akan dihapus permanen dan tidak bisa dikembalikan.")
                            },
                            confirmButton = {
                                TextButton(
                                    onClick = {
                                        showConfirm = false
                                        detailViewModel.deleteHewan()
                                    }
                                ) {
                                    Text("Hapus", color = MaterialTheme.colorScheme.error)
                                }
                            },
                            dismissButton = {
                                TextButton(onClick = { showConfirm = false }) { Text("Batal") }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium)
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium
        )
    }
}