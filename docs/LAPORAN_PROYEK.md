# Laporan proyek

## Judul

Pengembangan Aplikasi Pemesanan Makanan Berbasis GIS dan Android — RasaRute.

## Ringkasan

RasaRute membantu pengguna menemukan restoran di sekitar Bandung Utara, membandingkan jarak, melihat menu, membuat pesanan, dan mengikuti status pengantaran. Aplikasi menghubungkan GPS perangkat, peta, koordinat restoran, Haversine, dan rute jalan.

## Metode dan rancangan

Kotlin menjadi shell aplikasi Android. UI responsif dimuat lokal memakai WebView Asset Loader. SQLite menyimpan akun, katalog, pesanan, dan lokasi. Leaflet/OpenStreetMap menggambar peta; Android Location Services menyediakan GPS; OSRM meminta geometri jalan. Diagram alur dan ERD tersedia pada [FLOWCHART.md](FLOWCHART.md) dan [ERD.md](ERD.md).

## Implementasi

Katalog memuat 10 titik restoran dan 30 menu, termasuk pilihan kuliner Bandung seperti cuanki, surabi oncom, seblak ceker, kupat tahu, lotek, dan colenak. Fitur mencakup role pelanggan/kurir, katalog, pencarian, pengurutan jarak, peta, keranjang, checkout, status, dan catatan lokasi kurir. Penulisan pesanan dan detailnya berjalan dalam transaksi SQLite.

## Pengujian

Rencana uji manual terdapat pada [DOKUMENTASI_PENGUJIAN.md](DOKUMENTASI_PENGUJIAN.md). Tambahkan versi Android, perangkat, tangkapan layar, dan hasil aktual setelah pengujian dilaksanakan.

## Kesimpulan

Project menerapkan GIS dalam pencarian makanan dan pengantaran. Haversine membandingkan jarak geografis; OSRM menambahkan rute jaringan jalan bila layanan tersedia. Penggunaan nyata membutuhkan verifikasi restoran, backend sinkronisasi, kebijakan privasi, pembayaran, dan layanan lokasi yang dikelola.

## Pengembangan berikutnya

- Backend API dan database PostgreSQL/PostGIS.
- Foto menu asli dan pengelolaan katalog restoran.
- Pembayaran digital dan notifikasi.
- Pembaruan lokasi kurir berkala dengan persetujuan.
- Uji perangkat dan evaluasi kemudahan penggunaan.
