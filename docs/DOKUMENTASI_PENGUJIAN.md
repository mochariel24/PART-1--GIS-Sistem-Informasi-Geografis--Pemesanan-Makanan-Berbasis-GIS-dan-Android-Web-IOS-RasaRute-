# Dokumentasi pengujian

Rencana uji manual. Isi hasil aktual setelah project dijalankan di emulator/perangkat; jangan tandai berhasil sebelum benar-benar diuji.

| ID | Skenario | Langkah | Hasil yang diharapkan | Hasil aktual |
| --- | --- | --- | --- | --- |
| T-01 | Registrasi pelanggan | Daftar dengan email baru | Akun tersimpan, masuk ke beranda | Belum dijalankan |
| T-02 | Email terdaftar | Daftar dengan email yang sama | Ditolak dengan pesan yang jelas | Belum dijalankan |
| T-03 | Login salah | Masukkan kata sandi salah | Login ditolak | Belum dijalankan |
| T-04 | Jumlah katalog | Buka beranda | Ada 10 restoran dan 30 menu | Belum dijalankan |
| T-05 | GPS diizinkan | Beri izin dan tekan GPS | Posisi perangkat menjadi titik pengguna | Belum dijalankan |
| T-06 | GPS ditolak | Tolak izin lalu buka peta | Aplikasi tetap berjalan dan meminta izin saat dibutuhkan | Belum dijalankan |
| T-07 | Urutan jarak | Bandingkan dengan titik kampus dan GPS | Haversine menghitung jarak dari titik aktif | Belum dijalankan |
| T-08 | Peta restoran | Buka Peta GIS | Peta memuat marker pengguna dan restoran | Belum dijalankan |
| T-09 | Keranjang | Tambah menu, ubah kuantitas | Subtotal/total diperbarui | Belum dijalankan |
| T-10 | Checkout tanpa alamat | Kirim keranjang dengan alamat kosong | Pesanan ditolak dengan panduan | Belum dijalankan |
| T-11 | Simpan pesanan | Isi alamat dan checkout | Header dan item pesanan tersimpan | Belum dijalankan |
| T-12 | Hak akses pelanggan | Masuk sebagai pelanggan | Hanya pesanan akun yang tampil | Belum dijalankan |
| T-13 | Hak akses kurir | Masuk sebagai kurir | Daftar pesanan dan kontrol kurir tampil | Belum dijalankan |
| T-14 | Perbarui status | Kurir memajukan status | Status tersimpan dan terlihat pelanggan | Belum dijalankan |
| T-15 | Lokasi kurir | Kurir membagikan GPS | Koordinat dan timestamp tersimpan | Belum dijalankan |
| T-16 | Rute jalan | Buka pelacakan saat internet aktif | Garis rute jalan tampil jika OSRM tersedia | Belum dijalankan |
| T-17 | Internet mati | Matikan internet setelah app dimuat | Katalog/checkout lokal tetap berjalan; peta/rute memberi pesan | Belum dijalankan |

## Verifikasi Haversine

`a = sin²(Δφ/2) + cos(φ1) cos(φ2) sin²(Δλ/2)`

`d = 2R atan2(√a, √(1−a))`, dengan `R = 6.371 km`.

Haversine menghasilkan jarak garis lurus. OSRM menghasilkan jarak pada jaringan jalan, sehingga nilainya dapat berbeda.
