# Jawaban pertanyaan evaluasi

## 1. Apa fungsi GIS pada aplikasi pemesanan makanan?

GIS menghubungkan data restoran dan pesanan dengan koordinat geografis. Peta memperlihatkan lokasi, Haversine mengurutkan restoran berdasarkan kedekatan, dan routing jaringan jalan membantu melihat perjalanan pengantaran.

## 2. Bagaimana aplikasi memperoleh lokasi pelanggan?

Android meminta izin lokasi saat fitur GPS dipakai. Jika disetujui, `LocationManager` mengambil posisi terakhir atau meminta pembaruan satu kali. Koordinat disimpan pada pesanan bila tersedia. Jika izin ditolak, pengguna tetap dapat menjelajahi katalog dan mengisi alamat secara manual.

## 3. Bagaimana restoran terdekat ditentukan?

Untuk setiap restoran, aplikasi menghitung jarak Haversine dari koordinat pengguna (atau titik referensi kampus bila GPS belum digunakan), lalu mengurutkan hasil dari jarak terkecil. Ini jarak garis lurus; rute jalan dihitung terpisah oleh OSRM.

## 4. Apa beda jarak garis lurus dan jarak jaringan jalan?

Jarak garis lurus adalah jarak geodesik antara dua koordinat. Jarak jaringan jalan mengikuti ruas jalan yang dapat dilalui, sehingga biasanya lebih panjang dan dipengaruhi jaringan yang dipetakan.

## 5. Bagaimana koordinat restoran disimpan?

SQLite lokal menyimpan latitude dan longitude sebagai nilai REAL pada tabel `restaurants`. Keduanya memakai derajat desimal WGS 84. Untuk backend spasial, pasangan tersebut dapat diubah menjadi `GEOGRAPHY(POINT,4326)` pada PostGIS.

## 6. Apa fungsi Google Maps SDK atau MapLibre?

SDK peta menyediakan peta dasar, kontrol zoom, marker, dan tampilan lokasi/rute. Project ini memilih Leaflet dengan tile OpenStreetMap agar tidak memerlukan kunci Google Maps. Tile tetap memerlukan internet.

## 7. Bagaimana aplikasi menangani koneksi internet terputus?

Data katalog, akun, keranjang selama sesi, dan pesanan tersimpan lokal sehingga alur inti tetap dapat dicoba. Tile peta dan routing OSRM tidak tersedia saat offline; aplikasi menampilkan titik dari data lokal atau pesan layanan rute tidak tersedia. Versi ini belum menyinkronkan pesanan ke restoran lain atau server.

## 8. Bagaimana posisi kurir ditampilkan secara dinamis?

Kurir membuka pesanan, memajukan status, lalu menekan **Kirim posisi GPS** setelah berpindah. Aplikasi meminta posisi GPS baru, menyimpan koordinat dan timestamp pada Delivery_Locations, lalu pelanggan menekan **Perbarui peta** untuk menghitung rute tersisa dari titik kurir terakhir. Lokasi tidak dikirim otomatis di latar belakang dan SQLite lokal tidak menyinkronkan perangkat berbeda.
