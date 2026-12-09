# Analisis kebutuhan

## Latar belakang dan tujuan

RasaRute membantu mahasiswa menemukan penjual makanan di sekitar kampus, membandingkan jarak, memesan menu, dan melihat status pengantaran. Sistem menghubungkan lokasi restoran dan pelanggan, analisis jarak, peta, dan alur pesanan.

## Aktor

| Aktor | Hak akses |
| --- | --- |
| Pelanggan | Daftar/masuk, melihat peta dan menu, mengelola keranjang, membuat pesanan, memantau status dan kurir. |
| Kurir | Daftar/masuk, melihat pesanan, memperbarui status, membagikan koordinat GPS pada pesanan. |

## Kebutuhan fungsional

- FR-01 Akun menyimpan nama, email, hash kata sandi, dan role.
- FR-02 Katalog memuat minimal 10 restoran berkoordinat dan 20 menu berharga; implementasi menyediakan 30 menu.
- FR-03 Sistem menyediakan kategori, pencarian, rating, dan urutan restoran berdasarkan jarak.
- FR-04 Sistem meminta izin lokasi sebelum mengambil GPS.
- FR-05 Peta menampilkan pengguna dan restoran; pelacakan memakai posisi kurir terakhir yang dibagikan untuk menghitung rute tersisa ke tujuan.
- FR-06 Jarak garis lurus dihitung dengan Haversine; OSRM menyediakan rute jalan ketika jaringan tersedia.
- FR-07 Pelanggan memilih menu/kuantitas, memasukkan alamat, dan membuat pesanan.
- FR-08 Total adalah jumlah harga dikali kuantitas ditambah ongkir perkiraan.
- FR-09 Kurir mengubah status: diterima, disiapkan, dalam perjalanan, selesai.
- FR-10 Koordinat pengantaran dicatat beserta waktu.

## Kebutuhan nonfungsional

- UI responsif untuk sentuhan Android.
- Data inti tersimpan pada SQLite perangkat.
- Password disimpan sebagai PBKDF2-HMAC-SHA256 dengan salt acak.
- WebView memuat aset UI lokal melalui Android WebView Asset Loader.
- Peta, tile, dan routing daring bergantung pada internet.
- Koordinat mengikuti WGS 84, latitude/longitude derajat desimal. Posisi kurir disimpan saat tombol GPS ditekan, bukan dilacak otomatis di latar belakang.

## Batasan

- Data restoran/menu perlu dikonfirmasi sebelum transaksi nyata.
- Checkout belum terhubung ke payment gateway atau push notification.
- SQLite lokal belum menyinkronkan beberapa perangkat.
- Haversine mengukur garis lurus; OSRM memakai jaringan jalan tetapi bukan data lalu lintas langsung.
- Titik kurir dicatat saat tombol berbagi GPS ditekan. Pelanggan perlu menekan Perbarui peta untuk membaca titik terbaru; SQLite lokal tidak menyinkronkan perangkat berbeda.
