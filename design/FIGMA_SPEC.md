# Spesifikasi desain UI/UX RasaRute

Dokumen ini menjadi acuan membuat frame Figma. Prototype HTML yang dapat diklik ada pada folder `prototype/`.

## Frame

- Mobile utama: Android 390 × 844 px, status/navigation bar Android disisakan.
- Desktop presentasi: 1440 × 1000 px.
- Buat frame: Masuk/Daftar, Beranda, Peta GIS, Daftar restoran, Detail restoran/menu, Keranjang/Checkout, Pesanan/Pelacakan, Panel Kurir.

## Visual

- Nama tampilan: **RasaRute**; tagline: **Rasa Bandung, dekat di kamu.**
- Palet: hijau hutan `#214E3E`, hijau tombol `#267253`, jingga `#F08151`, latar `#FBFBF8`, krem `#F4F1E8`, teks `#202922`.
- Font: Manrope untuk judul/logo; DM Sans untuk teks dan kontrol.
- Bentuk: kartu radius 14–18 px, kontrol 10–12 px, bayangan lembut, ruang putih yang lega.
- Navigasi mobile memakai bar bawah; layout lebar memakai sidebar.
- Peta memiliki legenda untuk lokasi pengguna dan restoran; warna marker harus berbeda.

## Komponen

- Tombol utama, tombol outline, field pencarian, kategori, chip rating/jarak, kartu restoran, kartu menu, pengatur jumlah, kartu status, empty state, toast, peta dengan marker, bottom navigation.
- Semua tombol interaktif minimal 44 × 44 px pada mobile.
- State penting: izin lokasi belum diberikan, GPS aktif, tidak ada hasil pencarian, keranjang kosong, pesanan baru, kurir sedang dalam perjalanan, jaringan peta tidak tersedia.

## Alur prototype

Masuk → Beranda → Detail restoran → Tambah menu → Keranjang → Isi alamat/GPS → Buat pesanan → Pelacakan. Cabang kurir: Daftar sebagai Kurir → Pesanan saya → Pilih pesanan → Update status/posisi.
