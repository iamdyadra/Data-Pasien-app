# Data Pasien

Aplikasi Android (Java) untuk mencatat data pasien di perangkat. Dibuat sebagai proyek akhir kuliah.

## Fitur

- Tambah, ubah, hapus, dan lihat data pasien. Data disimpan di SQLite di perangkat.
- Pemeriksaan isian, misalnya jenis kelamin dan tanggal lahir.
- Peta satelit (osmdroid dengan citra Esri) yang menampilkan lokasi pengguna.

## Menjalankan

1. Buka folder ini di Android Studio dan tunggu sinkronisasi Gradle.
2. Jalankan di emulator atau HP dengan Android 7.1 (API 25) atau lebih baru.

Atau dari terminal:

```bash
./gradlew assembleDebug
```

Login contoh: `admin` / `admin`.

## Struktur

| Berkas | Isi |
| --- | --- |
| `MainActivity` | Login |
| `DashboardActivity` | Menu utama |
| `DataPasienActivity`, `PasienAdapter` | Daftar dan form pasien |
| `DatabaseHelper` | Penyimpanan SQLite |
| `MapActivity` | Peta |

## Batasan

- Akun login ditulis langsung di kode, jadi ini contoh dan bukan pengaman sungguhan.
- Data tidak dienkripsi. Jangan dipakai untuk data pasien asli.
