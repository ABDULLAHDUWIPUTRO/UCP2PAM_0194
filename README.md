# UCP2PAM_0194 - TernakKU Mobile

Aplikasi mobile manajemen ternak (Kotlin, Jetpack Compose, MVVM, Navigation Compose).
Backend ada di branch `backend`.

## Progres
- [x] Langkah 2: Project Android Studio TernakKU dibuat dengan Jetpack Compose dan berhasil dijalankan di emulator.
- [x] Perbaikan: folder backend yang tidak sengaja ikut ter-commit dikeluarkan dari branch main.
- [x] Langkah 3: Dependency Retrofit, Coroutines, ViewModel, Navigation Compose, dan DataStore ditambahkan.
- [x] Langkah 4: Izin internet, konfigurasi alamat API, dan struktur package MVVM ditambahkan.
- [x] Langkah 5: Model data User, Hewan, dan respons API dibuat sesuai kontrak backend.
- [x] Langkah 6: ApiService (endpoint auth dan hewan), AuthInterceptor untuk token JWT, dan RetrofitClient dibuat.
- [x] Langkah 7: TokenManager dengan DataStore dibuat untuk menyimpan sesi login (token JWT).
- [x] Langkah 8: AuthRepository, HewanRepository, dan penanganan error API (Resource dan safeApiCall) dibuat.
- [x] Langkah 9: AppContainer, TernakApplication, ViewModelFactory, dan AuthViewModel (login dan register) dibuat.
- [x] Langkah 10: Layar Login dengan Jetpack Compose dibuat dan terhubung ke AuthViewModel (validasi, loading, pesan error).
- [x] Langkah 11: Layar Register dibuat dengan validasi lokal dan penanganan error dari backend.
- [x] Langkah 12: Navigation Compose (Login, Register, Beranda), auto-login dari token tersimpan, dan logout dasar.
- [x] Langkah 13: Layar daftar hewan (Read) dengan HewanListViewModel, status loading, error, dan data kosong.
- [x] Langkah 14: Layar detail hewan (Read by ID) dengan navigasi dari daftar.
- [x] Langkah 15: Layar tambah hewan (Create) dengan validasi formulir; daftar otomatis dimuat ulang saat kembali ke Beranda.
- [x] Langkah 16: Fitur ubah hewan (Update): formulir dipakai ulang dengan data lama terisi, serta tanggal lahir bisa dikosongkan.
- [x] Langkah 17: Fitur hapus hewan (Delete) dengan dialog konfirmasi dan penanganan error.
- [x] Langkah 18: Fitur Search: pencarian hewan berdasarkan nama atau jenis di daftar (disaring di aplikasi karena backend tidak punya endpoint pencarian).
- [x] Langkah 19: Penanganan error disempurnakan (timeout, respons tidak valid, token kedaluwarsa) dan indikator memuat ulang ditambahkan.