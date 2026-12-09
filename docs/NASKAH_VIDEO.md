# Storyboard dan naskah video

Durasi saran 4–5 menit. Rekam layar emulator/perangkat setelah project dijalankan. Gunakan akun uji dan jangan tampilkan informasi pribadi.

| Waktu | Tampilan | Narasi |
| --- | --- | --- |
| 00:00–00:20 | Judul | “RasaRute membantu pengguna menemukan restoran di sekitar Bandung dan mengelola pengantaran makanan berbasis GIS.” |
| 00:20–00:50 | Daftar akun/masuk | “Pengguna mendaftar sebagai pelanggan atau kurir. Akun disimpan lokal dan password disimpan sebagai hash.” |
| 00:50–01:25 | Beranda | “Beranda menampilkan pencarian, kategori, rating, menu, dan rekomendasi berdasarkan jarak.” |
| 01:25–02:00 | Peta | “Peta menampilkan posisi pengguna dan sepuluh restoran. GPS dibaca setelah izin diberikan.” |
| 02:00–02:50 | Menu dan checkout | “Pelanggan memilih menu, mengatur jumlah, memasukkan alamat, dan membuat pesanan.” |
| 02:50–03:40 | Tampilan kurir | “Kurir memperbarui status dan mengirim GPS terbaru; pelanggan memuat ulang peta untuk melihat jarak yang tersisa.” |
| 03:40–04:20 | GIS | “Haversine membandingkan jarak garis lurus. OSRM menampilkan rute jalan jika internet dan layanannya tersedia.” |
| 04:20–04:40 | Penutup | “Aplikasi memakai SQLite, OpenStreetMap, GPS Android, dan pengolahan koordinat.” |

## Persiapan rekaman

- Jalankan aplikasi dan pastikan peta daring dapat dimuat.
- Siapkan satu akun pelanggan dan satu akun kurir.
- Atur lokasi emulator di Bandung dan berikan izin lokasi.
- Buat satu pesanan sebelum membuka akun kurir.
- Jangan menyebut pembayaran gateway atau pelacakan kontinu karena belum menjadi bagian implementasi.
