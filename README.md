# Movera — Aplikasi Mobile Android (Kotlin)

Aplikasi mobile dua role (pengguna & admin) yang menampilkan
daftar film/serial dari API publik TVMaze, dengan login,
registrasi, dan panel admin untuk mengelola pengumuman &
pengguna.

## Fitur Sesuai Soal

### Activity Login & Registrasi
- Login pengguna (username + password) dengan validasi berbeda:
  - isian tidak lengkap
  - username tidak terdaftar di database
  - password salah
- Tombol **Register** → halaman Registrasi
- Tombol **Admin** → halaman Login Admin
- Registrasi: nama lengkap, username, password, konfirmasi
  password (semua wajib, username unik, password ≥ 6, konfirmasi
  sama)
- Setelah registrasi → notifikasi **"Registrasi Berhasil"** →
  kembali ke halaman Login

### Activity Utama (pengguna)
- Kiri atas: **"Hello, [nama lengkap pengguna]"**
- Kanan atas: **tombol Logout** → kembali ke Login, tidak bisa
  kembali via tombol Back
- List pengumuman/berita (judul, isi, tanggal) dari admin,
  urut terbaru
- List **100 serial** via RecyclerView: poster, judul, tahun
  rilis, rating. Ambil beberapa halaman jika API membatasi
  250/halaman
- Indikator loading & pesan error yang jelas
  (mis. tidak ada koneksi internet)

### Activity Login Admin & Admin
- Login admin (username + password) dengan validasi
- Akun admin tidak perlu registrasi (sudah di seed manual
  di database, kredensialnya dicantumkan di laporan)
- Setelah login → **Activity Admin** menampilkan list nama &
  username seluruh pengguna + tombol Logout
- Admin dapat menghapus akun pengguna (dengan dialog konfirmasi)
- Admin dapat membuat pengumuman (judul + isi; tanggal
  tersimpan otomatis) & menghapusnya (dengan dialog konfirmasi)
- Perubahan langsung tampil di Activity Utama pengguna

### Database
- Data pengguna, admin, dan pengumuman disimpan di
  **Firebase Realtime Database** (REST API tanpa API key)
- Data film/serial hanya diambil dari TVMaze API (tidak
  disimpan di DB)
- Struktur database tercantum di `database-structure.md`

## Sumber Data

- Serial TV: [TVmaze public API](https://www.tvmaze.com) —
  `https://api.tvmaze.com/shows?page=0`
  Dicantumkan di aplikasi sebagai **"Data dari TVmaze"**.
- Poster: URL `image.medium` dari JSON respons TVMaze,
  dimuat via library [Coil](https://coil-kt.github.io/coil/).

## Identitas Mahasiswa

- Nama & NIM: lihat `AppConfig.kt` (placeholder, silakan
  ganti dengan nama & NIM Anda sebelum submit laporan)

## Kredensial Admin

| field    | nilai      |
|----------|------------|
| username | `admin`    |
| password | `admin123` |

Seed sekali (lihat `database-structure.md`).

## Menjalankan Aplikasi

1. Buka project di Android Studio (Ladybug / 2024.x)
2. Buat project di [console.firebase.google.com](https://console.firebase.google.com)
   - Buat **Realtime Database** (bukan Firestore), mode test
3. Salin URL database (`https://<project>.firebaseio.com`)
4. Edit `app/src/main/java/com/.../api/Api.kt`:
   ```kotlin
   const val FIREBASE_URL = "https://<PROJECT-ANDA>.firebaseio.com"
   ```
5. Seed akun admin (sekali saja):
   ```bash
   curl -X PUT \
     'https://<PROJECT>.firebaseio.com/admins/admin.json' \
     -H 'Content-Type: application/json' \
     -d '{"username":"admin","nama":"Administrator Movera","password":"admin123","createdAt":1700000000000}'
   ```
6. (Opsional) Edit `AppConfig.kt` dengan nama & NIM Anda
7. Build & Run. Izinkan akses internet saat runtime

## Struktur Package

```
com.nim31230021nim31230018.movera/
├── AppConfig.kt                    // Nama, NIM, sumber data
├── SessionManager.kt               // Sesi login (SharedPreferences)
├── login.kt                        // Activity Login pengguna
├── register.kt                     // Activity Registrasi
├── loginAdmin.kt                   // Activity Login Admin
├── adminDashboard.kt               // Activity Admin
├── main.kt                         // Activity Utama
├── dashboard.kt                    // (legacy, tidak dipakai)
├── adapter/
│   ├── AnnouncementAdapter.kt      // Adapter list pengumuman di Activity Utama
│   ├── AnnouncementAdminAdapter.kt // Adapter list + hapus (admin)
│   ├── ShowAdapter.kt              // Adapter list serial
│   └── UserAdapter.kt              // Adapter list pengguna (admin)
├── api/
│   ├── Api.kt                      // Konstanta URL Firebase & TVMaze
│   ├── TvmazeClient.kt             // Volley client + pagination (sync/blocking)
│   ├── FirebaseClient.kt           // Volley client + exception (sync/blocking)
│   └── FirebaseRepository.kt       // CRUD Firebase REST
└── model/
    ├── User.kt
    ├── Admin.kt
    ├── Announcement.kt
    └── Show.kt                     // Model JSON TVMaze
```

## Dependencies

- `androidx.appcompat`, `androidx.core`, `material`, `constraintlayout`
- `androidx.recyclerview` (RecyclerView)
- `com.android.volley:volley` (HTTP client untuk TVMaze & Firebase REST)
- `com.google.code.gson:gson` (parsing JSON manual untuk Firebase)
- `kotlinx-coroutines-android` (konkurensi suspend untuk Activity)
- `coil` (image loader untuk poster serial)

## Catatan

- Semua panggilan HTTP (Volley) bersifat **blocking** di dalam
  coroutine `Dispatchers.IO`. Jangan panggil dari main thread.
- `MoveraApp` (class `Application`) menginisialisasi `RequestQueue`
  Volley untuk semua Activity.
- `FirebaseException` dibungkus untuk semua operasi Firebase
  sehingga pesan error yang ditampilkan di UI selalu ramah
  ("Gagal koneksi ke server…", "Server menolak…").
- Tombol Back setelah logout tidak akan membuka kembali
  Activity Utama karena `SessionManager.requireUser()` gagal
  dan `main` langsung di-`finish()` → `goLoginAndFinish()`
  memakai `FLAG_ACTIVITY_CLEAR_TASK`.
