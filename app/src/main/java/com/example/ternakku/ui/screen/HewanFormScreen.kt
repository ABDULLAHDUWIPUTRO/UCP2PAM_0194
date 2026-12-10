package com.example.ternakku.ui.screen

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.data.model.HewanStatus
import com.example.ternakku.viewmodel.AppViewModelProvider
import com.example.ternakku.viewmodel.AuthViewModel
import com.example.ternakku.viewmodel.HewanFormViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HewanFormScreen(
    onBack: () -> Unit,
    onSaved: () -> Unit,
    onLoggedOut: () -> Unit,
    formViewModel: HewanFormViewModel = viewModel(factory = AppViewModelProvider.Factory),
    authViewModel: AuthViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val state by formViewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(state.saveSuccess) {
        if (state.saveSuccess) onSaved()
    }

    // Token ditolak server: hapus sesi, kembali ke Login
    LaunchedEffect(state.sessionExpired) {
        if (state.sessionExpired) authViewModel.logout(onLoggedOut)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (state.isEdit) "Ubah Hewan" else "Tambah Hewan") },
                navigationIcon = { TextButton(onClick = onBack) { Text("Kembali") } }
            )
        }
    ) { innerPadding ->
        when {
            state.isLoadingData -> {
                Box(
                    modifier = Modifier
                        .padding(innerPadding)
                        .fillMaxSize()
                ) {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }
            }
            state.loadError != null -> {
                Box(
                    modifier = Modifier
                        .padding(innerPadding)
                        .fillMaxSize()
                ) {
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = state.loadError!!, color = MaterialTheme.colorScheme.error)
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(onClick = { formViewModel.loadExisting() }) { Text("Coba lagi") }
                    }
                }
            }
            else -> {
                Column(
                    modifier = Modifier
                        .padding(innerPadding)
                        .fillMaxSize()
                        .imePadding()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp)
                ) {
                    OutlinedTextField(
                        value = state.nama,
                        onValueChange = formViewModel::onNamaChange,
                        label = { Text("Nama") },
                        isError = state.namaError != null,
                        supportingText = { state.namaError?.let { Text(it) } },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = state.jenis,
                        onValueChange = formViewModel::onJenisChange,
                        label = { Text("Jenis (contoh: Sapi, Kambing)") },
                        isError = state.jenisError != null,
                        supportingText = { state.jenisError?.let { Text(it) } },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = state.tanggalLahir,
                        onValueChange = formViewModel::onTanggalChange,
                        label = { Text("Tanggal lahir (opsional)") },
                        placeholder = { Text("yyyy-MM-dd") },
                        isError = state.tanggalError != null,
                        supportingText = { state.tanggalError?.let { Text(it) } },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Next
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = state.harga,
                        onValueChange = formViewModel::onHargaChange,
                        label = { Text("Harga (Rp)") },
                        isError = state.hargaError != null,
                        supportingText = { state.hargaError?.let { Text(it) } },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Done
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Status", style = MaterialTheme.typography.titleSmall)

                    StatusOption(
                        label = "Tersedia",
                        selected = state.status == HewanStatus.TERSEDIA,
                        onSelect = { formViewModel.onStatusChange(HewanStatus.TERSEDIA) }
                    )
                    StatusOption(
                        label = "Terjual",
                        selected = state.status == HewanStatus.TERJUAL,
                        onSelect = { formViewModel.onStatusChange(HewanStatus.TERJUAL) }
                    )

                    state.errorMessage?.let { message ->
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(text = message, color = MaterialTheme.colorScheme.error)
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = { formViewModel.save() },
                        enabled = !state.isSaving,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (state.isSaving) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                        } else {
                            Text(if (state.isEdit) "Simpan Perubahan" else "Simpan")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatusOption(label: String, selected: Boolean, onSelect: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .selectable(selected = selected, onClick = onSelect, role = Role.RadioButton),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(selected = selected, onClick = null)
        Text(text = label, modifier = Modifier.padding(start = 8.dp, top = 8.dp, bottom = 8.dp))
    }
}