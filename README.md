<div align="center">

# Smart Stock & Food Waste Tracker

**Aplikasi desktop Java untuk mengelola persediaan bahan baku, memantau kedaluwarsa, dan mencatat bahan terbuang.**

![Java](https://img.shields.io/badge/Java-17%2B-orange?logo=openjdk&logoColor=white)
![Java Swing](https://img.shields.io/badge/UI-Java%20Swing-4B6EAF)
![Database](https://img.shields.io/badge/Database-MySQL%20%7C%20MariaDB-4479A1?logo=mysql&logoColor=white)
![JDBC](https://img.shields.io/badge/Data%20Access-JDBC-6A5ACD)
![Project](https://img.shields.io/badge/Project-Case%20Study-2E8B57)

</div>

## Identitas Mahasiswa

| Informasi | Detail |
|---|---|
| Nama | **NI PUTU AYU DIAN SULASTRI** |
| NIM | F1D02510021 |
| Mata kuliah | Pemrograman Berorientasi Objek |

## Tentang Proyek

Proyek ini merupakan studi kasus **Thread dan Database pada Java**. Aplikasi membantu usaha kuliner mengelola bahan baku per batch, menggunakan stok dengan prinsip **FEFO** (*First Expired, First Out*), dan memantau kerugian dari bahan yang terbuang.

## Fitur

- CRUD bahan baku, supplier, dan batch persediaan.
- Pencatatan pemakaian stok otomatis dengan urutan FEFO.
- Transaksi database menggunakan `commit` dan `rollback`.
- Dashboard stok menipis dan batch yang sudah atau segera kedaluwarsa.
- Laporan pemakaian dan waste, termasuk ekspor CSV.
- Operasi database berjalan di background thread agar UI tetap responsif.

## Penerapan Thread dan Database

```text
Klik tombol → tombol dinonaktifkan dan status proses ditampilkan
           → DAO berjalan di background thread
           → SwingUtilities.invokeLater() mengirim hasil ke EDT
           → UI diperbarui dan tombol diaktifkan kembali
```

DAO menggunakan JDBC `Connection`, `PreparedStatement`, dan `ResultSet`. Operasi yang melibatkan beberapa perubahan data memakai transaksi dengan `commit`/`rollback`.

## Screenshot Aplikasi

### Dashboard
<p align="center">
  <img src="FoodWasteTracker/src/SCREENSHOT%20TAMPILAN/DASHBOARD.jpeg" alt="Dashboard aplikasi" width="800">
</p>

### Bahan Baku
<p align="center">
  <img src="FoodWasteTracker/src/SCREENSHOT%20TAMPILAN/BAHAN%20BAKU.jpeg" alt="Halaman bahan baku" width="800">
</p>

### Barang Masuk
<p align="center">
  <img src="FoodWasteTracker/src/SCREENSHOT%20TAMPILAN/BARANG%20MASUK.jpeg" alt="Halaman barang masuk" width="800">
</p>

### Laporan Pemakaian
<p align="center">
  <img src="FoodWasteTracker/src/SCREENSHOT%20TAMPILAN/LAPORAN%20PEMAKAIAN.jpeg" alt="Laporan pemakaian" width="800">
</p>

### Laporan Waste
<p align="center">
  <img src="FoodWasteTracker/src/SCREENSHOT%20TAMPILAN/LAPORAN%20WASTE.jpeg" alt="Laporan waste" width="800">
</p>

## Menjalankan Aplikasi

1. Jalankan **MySQL** dari XAMPP.
2. Import `FoodWasteTracker/sql/schema.sql` melalui phpMyAdmin.
3. Salin `FoodWasteTracker/config.properties.example` menjadi `FoodWasteTracker/config.properties`, lalu sesuaikan kredensial database lokal.
4. Buka folder `FoodWasteTracker/` di VS Code, lalu pilih **Run FoodWasteTracker** di **Run and Debug**.

Untuk instruksi konfigurasi dan demonstrasi yang lebih lengkap, lihat [README proyek](FoodWasteTracker/README.md).

## Struktur Proyek

```text
FoodWasteTracker/
├── lib/                 # MySQL Connector/J
├── sql/                 # Skema dan data contoh
├── src/com/foodwaste/   # DAO, model, service, UI, dan utilitas
├── src/SCREENSHOT TAMPILAN/
├── config.properties.example
└── README.md            # Dokumentasi lengkap proyek
```
