# Data Pasien

Aplikasi Android (Java) untuk mencatat data pasien di perangkat. Dibuat sebagai proyek akhir kuliah.

![Halaman buat akun, dashboard, dan daftar pasien dengan data contoh](docs/tampilan.png)

## Fitur

- Tambah, ubah, hapus, dan lihat data pasien. Data disimpan di SQLite di perangkat.
- Pencarian pasien berdasarkan nama.
- Akun dibuat saat aplikasi pertama dibuka. Password disimpan sebagai hash, dan sesi berakhir setelah 1 jam.
- Peta satelit (osmdroid dengan citra Esri) yang menampilkan lokasi pengguna.

## Menjalankan

1. Buka folder ini di Android Studio dan tunggu sinkronisasi Gradle.
2. Jalankan di emulator atau HP dengan Android 7.1 (API 25) atau lebih baru.

Atau dari terminal:

```bash
./gradlew assembleDebug
```

## Tes

```bash
./gradlew testDebugUnitTest
```

Tes berjalan di komputer dengan Robolectric, tanpa emulator.

## Struktur

| Berkas | Isi |
| --- | --- |
| `MainActivity`, `AkunManager` | Buat akun, login, dan sesi |
| `HalamanTerkunci` | Induk halaman yang butuh login |
| `DashboardActivity` | Menu utama |
| `DataPasienActivity`, `PasienAdapter` | Daftar dan form pasien |
| `DatabaseHelper` | Penyimpanan SQLite |
| `MapActivity` | Peta |

## Batasan

- Data tidak dienkripsi. Jangan dipakai untuk data pasien asli.
- Akun tersimpan di satu perangkat, jadi password yang lupa tidak bisa dipulihkan.
