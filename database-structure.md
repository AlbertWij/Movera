# Struktur Database Movera

## Firebase Realtime Database (REST API)

Aplikasi Movera menyimpan data pengguna, admin, dan pengumuman/berita
di Firebase Realtime Database (bukan MySQL & bukan Firestore).
Koneksi menggunakan REST API publik Firebase:

```
GET      https://<PROJECT>.firebaseio.com/<path>.json   (baca)
PUT      https://<PROJECT>.firebaseio.com/<path>.json   (tulis)
DELETE   https://<PROJECT>.firebaseio.com/<path>.json   (hapus)
```

Klien di sisi Android:
- `FirebaseClient.kt` (OkHttp)
- `FirebaseRepository.kt` (CRUD per node)
- `Api.kt` (konstanta URL Firebase & path node)

> Catatan: URL Firebase yang asli tidak ikut ter-commit
> (di-gitignore), tetapi strukturnya tetap valid.
> Ganti konstanta `FIREBASE_URL` di `Api.kt` dengan URL
> project Anda saat menyiapkan laporan / deployment.

---

## Struktur Node

```
/users/{username}
    username : String     // identik dengan key, redundan untuk kemudahan baca
    nama     : String     // nama lengkap (dari form Registrasi)
    password : String     // plain text untuk demo
    createdAt: Long       // timestamp milidetik

/admins/{username}
    username : String
    nama     : String
    password : String
    createdAt: Long

/announcements/{pushId}
    id       : String     // UUID (untuk referensi & tampilan)
    judul    : String
    isi      : String
    date     : String     // format "d MMM yyyy" (untuk tampilan)
    createdAt: Long       // timestamp milidetik (untuk urut terbaru)
```

Semua operasi CRUD:
- **Users**      → register, login, list (admin), delete (admin)
- **Admins**     → login admin
- **Announcements**→ list, create (admin), delete (admin)

---

## Akun Admin (Seed Manual)

Akun admin **tidak melalui Registrasi**. Sudah tersimpan di
database sejak awal melalui seed manual (konsol Firebase atau
`curl`). Kredensialnya wajib dicantumkan di laporan:

| field    | nilai                     |
|----------|---------------------------|
| username | `admin`                   |
| password | `admin123`                |

Seed sekali saja:

```bash
curl -X PUT \
  'https://<PROJECT>.firebaseio.com/admins/admin.json' \
  -H 'Content-Type: application/json' \
  -d '{"username":"admin","nama":"Administrator Movera","password":"admin123","createdAt":1700000000000}'
```

---

## Aturan Database (Development)

Untuk demo / testing, pakai aturan terbuka:

```json
{
  "rules": {
    ".read":  true,
    ".write": true
  }
}
```

Untuk produksi, ganti dengan aturan security rules
(misal `.write` hanya diizinkan admin, `.read` publik untuk
announcements & users yang valid). Dokumentasi Firebase:
https://firebase.google.com/docs/database/security

---

## Data Film / Serial (API Publik)

Film & serial TV **tidak** disimpan di Firebase.
Dilakukan langsung dari TVMaze public API (tanpa API key):

```
GET https://api.tvmaze.com/shows?page=0     -> 250 item
GET https://api.tvmaze.com/shows?page=1     -> 250 item
...
```

Aplikasi mengambil halaman pertama (`page=0`) lalu
memotong ke 100 item pertama. Jika ke depan butuh lebih
dari 250, loop beberapa halaman hingga tercapai
(lihat `TvmazeClient.fetchShows()`).

Poster dimuat via URL `image.medium` (JPG langsung dari
CDN TVMaze) menggunakan library **Coil**.

Sumber data: **TVmaze** — dicantumkan di aplikasi sebagai
"Data dari TVmaze (api.tvmaze.com)".
