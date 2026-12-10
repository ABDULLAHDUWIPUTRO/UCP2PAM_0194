# TernakKU - Aplikasi Manajemen Peternakan (Mobile)

Tugas **UCP 2 Pengembangan Aplikasi Mobile** (UMY, Teknologi Informasi).

| | |
|---|---|
| Nama | Abdullah Duwiputro |
| NIM | 20240140194 |
| Repository | https://github.com/ABDULLAHDUWIPUTRO/UCP2PAM_0194 |


## Deskripsi

TernakKU adalah aplikasi Android untuk mengelola data katalog hewan ternak. Aplikasi terhubung ke RESTful API (Node.js, Express, MySQL) yang diamankan dengan JSON Web Token (JWT). Semua fitur pengelolaan data hanya bisa dijalankan oleh pengguna yang sudah login.

## Struktur Branch

| Branch | Isi |
|---|---|
| `main` | Source code aplikasi mobile (Kotlin, Jetpack Compose) |
| `backend` | Source code RESTful API (Node.js, Express, Sequelize, MySQL) |

## Fitur

- Registrasi dan login (autentikasi dengan JWT)
- Login otomatis bila token masih tersimpan, dan logout
- **CRUDS** data hewan:
    - **C**reate: tambah hewan dengan validasi formulir
    - **R**ead: daftar hewan dan detail hewan
    - **U**pdate: ubah data hewan
    - **D**elete: hapus hewan dengan dialog konfirmasi
    - **S**earch: cari berdasarkan nama atau jenis
- Penanganan error: server mati, timeout, salah password, validasi form, dan sesi habis (kembali ke layar login)

## Teknologi

- Kotlin dan Jetpack Compose (Material 3)
- Arsitektur **MVVM** (Model, View, ViewModel)
- **Navigation Compose**
- Retrofit, OkHttp, dan Gson untuk koneksi API
- Kotlin Coroutines dan StateFlow
- DataStore Preferences untuk menyimpan token JWT

## Arsitektur dan Struktur Kode

```
app/src/main/java/com/example/ternakku/
├── MainActivity.kt
├── TernakApplication.kt
├── AppContainer.kt                 # perakitan dependensi
├── data/
│   ├── model/                      # data class request/response
│   ├── remote/                     # ApiService, RetrofitClient, AuthInterceptor
│   ├── local/                      # TokenManager (DataStore)
│   └── repository/                 # AuthRepository, HewanRepository, safeApiCall
├── viewmodel/                      # logika dan state tiap layar
└── ui/
    ├── navigation/                 # Routes dan AppNavHost
    ├── screen/                     # Login, Register, Home, Detail, Form
    ├── theme/
    └── util/
```

Alur data: **Screen (View)** memantau `StateFlow` dari **ViewModel**, ViewModel memanggil **Repository**, Repository memanggil **ApiService** (Retrofit), dan hasilnya dibungkus `Resource.Success` atau `Resource.Error`.

## Alur Keamanan (JWT)

1. Pengguna login, server mengembalikan `token`.
2. Token disimpan di DataStore (`TokenManager`).
3. `AuthInterceptor` menambahkan header `Authorization: Bearer <token>` ke setiap request.
4. Middleware di backend memeriksa token. Tanpa token server menjawab 401, token tidak valid atau kedaluwarsa dijawab 403, dan aplikasi menghapus sesi lalu kembali ke layar Login.

## Endpoint yang Digunakan

Base URL: `http://10.0.2.2:3000/api/v1/` (alamat laptop dari emulator Android)

| Method | Endpoint | Keterangan | Token |
|---|---|---|---|
| POST | `/auth/register` | Daftar akun | Tidak |
| POST | `/auth/login` | Login, mengembalikan token | Tidak |
| GET | `/hewan` | Semua hewan | Ya |
| GET | `/hewan/:id` | Detail hewan | Ya |
| POST | `/hewan` | Tambah hewan | Ya |
| PUT | `/hewan/:id` | Ubah hewan | Ya |
| DELETE | `/hewan/:id` | Hapus hewan | Ya |

## Cara Menjalankan

**Prasyarat:** Android Studio, Node.js, dan MySQL (Laragon).

**1. Backend (branch `backend`)**
```bash
git clone -b backend https://github.com/ABDULLAHDUWIPUTRO/UCP2PAM_0194.git ternak-backend
cd ternak-backend
npm install
npm run dev
```
Sebelumnya jalankan MySQL dan buat database kosong bernama `ternak`. Server berjalan di `http://localhost:3000`.

Bila `npm run dev` gagal karena modul `bcrypt`, jalankan `npm install-scripts approve bcrypt` lalu `npm rebuild bcrypt`.

**2. Aplikasi (branch `main`)**
1. Buka folder project ini di Android Studio dan tunggu Gradle sync selesai.
2. Jalankan emulator, lalu klik **Run**.
3. Daftar akun baru dari aplikasi, kemudian login.

Bila memakai HP fisik, ubah `BASE_URL` di `data/remote/ApiConfig.kt` menjadi IP laptop (misalnya `http://192.168.x.x:3000/api/v1/`), dengan HP dan laptop di Wi-Fi yang sama.

## Pengujian

| Skenario | Hasil yang diharapkan |
|---|---|
| Login dengan kolom kosong atau format email salah | Pesan validasi muncul, tanpa request ke server |
| Login dengan password salah | Pesan "Password salah" dari server |
| Akses data hewan tanpa token (Postman) | Ditolak 401 |
| Tambah, ubah, hapus hewan | Daftar dan database ikut berubah |
| Cari hewan berdasarkan nama atau jenis | Daftar tersaring, tidak peka huruf besar/kecil |
| Server dimatikan | Pesan error ramah, aplikasi tidak crash |
| Token tidak valid | Otomatis kembali ke layar Login |
| Tutup lalu buka aplikasi setelah login | Langsung masuk ke Beranda |

## Catatan dan Keterbatasan

- **Search dilakukan di aplikasi** karena backend tidak menyediakan endpoint pencarian. Cocok untuk data berjumlah kecil sampai menengah.
- Backend tidak memvalidasi input hewan, sehingga validasi formulir dilakukan di aplikasi.
- Hanya ada satu jenis pengguna (tanpa admin), dan data hewan dipakai bersama oleh semua akun.
- Aplikasi memakai HTTP (`usesCleartextTraffic`) untuk keperluan pengembangan lokal. Pada produksi gunakan HTTPS.
- Token disimpan di DataStore tanpa enkripsi tambahan.

## Progres Pengerjaan

- [x] Langkah 1: Source code backend ditambahkan dan diuji lewat Postman (branch `backend`)
- [x] Langkah 2: Project Android Studio dengan Jetpack Compose
- [x] Langkah 3: Dependency Retrofit, Coroutines, ViewModel, Navigation Compose, DataStore
- [x] Langkah 4: Izin internet, alamat API, struktur package MVVM
- [x] Langkah 5: Model data
- [x] Langkah 6: ApiService, interceptor token JWT, RetrofitClient
- [x] Langkah 7: TokenManager (DataStore)
- [x] Langkah 8: Repository dan penanganan error API
- [x] Langkah 9: AppContainer, ViewModelFactory, AuthViewModel
- [x] Langkah 10: Layar Login
- [x] Langkah 11: Layar Register
- [x] Langkah 12: Navigation Compose dan auto-login
- [x] Langkah 13: Daftar hewan (Read)
- [x] Langkah 14: Detail hewan (Read by ID)
- [x] Langkah 15: Tambah hewan (Create)
- [x] Langkah 16: Ubah hewan (Update)
- [x] Langkah 17: Hapus hewan (Delete)
- [x] Langkah 18: Pencarian hewan (Search)
- [x] Langkah 19: Penyempurnaan penanganan error dan indikator memuat ulang
- [x] Langkah 20: README final dan uji menyeluruh