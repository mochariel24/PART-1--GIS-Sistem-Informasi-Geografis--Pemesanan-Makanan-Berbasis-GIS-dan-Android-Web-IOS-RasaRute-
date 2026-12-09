# Flowchart sistem

```mermaid
flowchart TD
    A([Buka aplikasi]) --> B{Sudah punya akun?}
    B -- Belum --> C[Isi nama, email, kata sandi, dan role]
    C --> D[Simpan akun ke SQLite]
    B -- Sudah --> E[Masuk]
    D --> E
    E --> F{Role akun}
    F -- Pelanggan --> G[Beranda: cari restoran dan menu]
    G --> H{Aktifkan GPS?}
    H -- Ya --> I[Android Location Services]
    H -- Nanti --> J[Gunakan titik kampus]
    I --> K[Hitung Haversine dan urutkan restoran]
    J --> K
    K --> L[Pilih restoran dan menu]
    L --> M[Atur keranjang]
    M --> N[Isi alamat dan konfirmasi]
    N --> O[Transaksi SQLite: Orders + Order_Details]
    O --> P[Lihat status dan peta pengantaran]
    F -- Kurir --> Q[Pilih pesanan]
    Q --> R[Perbarui status]
    R --> S[Bagikan koordinat GPS]
    S --> T[Simpan Delivery_Locations dan waktu]
    T --> P
    P --> U([Selesai])
```

Alur ringkas: `Pelanggan → restoran terdekat → menu → keranjang → alamat/koordinat → pesanan tersimpan → kurir → status/lokasi → pelanggan melihat hasil.`
