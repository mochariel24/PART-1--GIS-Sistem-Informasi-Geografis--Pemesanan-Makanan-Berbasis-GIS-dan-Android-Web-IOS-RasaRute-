# Audit ketentuan tugas

Dokumen yang diaudit: `Tugas GIS berbasis Android (1).docx`. Isi wajib dibedakan dari tautan dan gambar inspirasi pada dokumen: delapan gambar hanya menunjukkan contoh gaya antarmuka; tidak ada ketentuan untuk menyalin merek atau desain pada gambar.

## Matriks ketentuan dan implementasi

| Ketentuan Word | Bukti pada project | Status |
| --- | --- | --- |
| Aplikasi Android pemesanan makanan sekitar kampus | Kotlin Android, WebView lokal, area data Bandung Utara/sekitar ITB | Dibuat |
| Login, registrasi, identitas, hak akses | Akun SQLite dengan hash kata sandi dan role pelanggan/kurir | Dibuat |
| Beranda: daftar, kategori, pencarian, rekomendasi | Katalog dan urutan jarak Haversine | Dibuat |
| Peta, GPS, marker restoran, jarak | Leaflet/OpenStreetMap, izin Android GPS, marker, Haversine | Dibuat; GPS perlu izin dan posisi perangkat |
| Minimal 10 restoran berkoordinat dan 20 menu | Seed 10 restoran dan 30 menu di MainActivity.kt | Dibuat |
| Foto menu | Sepuluh foto lokal digunakan pada 20 kartu menu; sumber di `REFERENSI_FOTO.md` | Dibuat; foto bersifat ilustrasi menu |
| Detail menu, keranjang, kuantitas, total, alamat | Halaman detail, keranjang, validasi, checkout | Dibuat |
| Pesanan dan status pengantaran | Transaksi SQLite, halaman pelacakan, status kurir | Dibuat |
| Estimasi jarak dan rute jalan | Haversine dan OSRM utama/cadangan | Dibuat; rute butuh internet |
| Posisi kurir | Kurir dapat menyimpan posisi GPS dan waktu | Dibuat; perlu izin/perangkat |
| Users, Restaurants, Foods, Orders, Order_Details, Couriers, Delivery_Locations | Tabel SQLite pada `FoodDatabase` | Dibuat |
| PostGIS Geography opsional | Koordinat lokal disimpan sebagai latitude/longitude SQLite | Alternatif lokal; PostGIS belum dipasang |
| Analisis, flowchart, ERD, laporan | Berkas di `docs/` | Dibuat |
| Desain Figma | Spesifikasi dan prototype HTML di `design/` | Prototype ada; file Figma perlu dibuat/import oleh pemilik tugas |
| Source Android Studio | Gradle Kotlin DSL, manifest, Kotlin, assets | Dibuat |
| APK | Android package | APK debug berhasil dibangun dan tanda tangannya terverifikasi di `release/RasaRute-debug.apk`. Emulator belum menjalankan aplikasi karena `emulator -accel-check` melaporkan akselerasi virtualisasi tidak tersedia; APK belum diuji pada ponsel fisik |
| Dokumentasi uji | `DOKUMENTASI_PENGUJIAN.md` | Disiapkan; uji perangkat belum dijalankan |
| Video | `NASKAH_VIDEO.md` | Storyboard siap; video perlu direkam pada emulator/perangkat |

## Pilihan teknis dan batasan

- Aplikasi Kotlin membuka UI lokal lewat Android WebView Asset Loader; tidak perlu hosting.
- SQLite lokal menyimpan akun, katalog, pesanan, detail, dan koordinat. Belum ada sinkronisasi multi-perangkat.
- Leaflet dan tile OpenStreetMap memerlukan internet. Katalog dan hitung Haversine tersedia lokal.
- Rute jalan memakai OSRM publik utama dan endpoint cadangan; layanan publik tidak menjamin ketersediaan.
- Pembayaran bayar saat diterima; tidak ada gateway pembayaran atau notifikasi push.
- Kurir membagikan GPS terbaru dengan tombol khusus. Pelanggan memuat titik terakhir untuk rute tersisa; pelacakan tidak berjalan otomatis dan SQLite lokal tidak menyinkronkan perangkat berbeda.

## Langkah yang diperlukan untuk APK dan pengumpulan

1. Jalankan `Jalankan-di-HP.cmd` dengan ponsel terhubung dan USB debugging aktif untuk memasang APK melalui ADB.
2. Untuk emulator, aktifkan virtualisasi CPU dan Windows Hypervisor Platform, restart Windows, lalu jalankan `Jalankan-Emulator.cmd`.
3. Jalankan skenario di `DOKUMENTASI_PENGUJIAN.md`, isi hasil aktual, dan rekam video sesuai storyboard.
4. Jika diperlukan berkas Figma, gunakan `design/FIGMA_SPEC.md` dan prototype sebagai acuan pembuatan frame.
