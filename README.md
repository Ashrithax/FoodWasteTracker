<div align="center">

# Smart Stock & Food Waste Tracker

**Aplikasi desktop untuk mengelola persediaan bahan baku, memantau kedaluwarsa, dan mencatat kerugian bahan terbuang.**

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

## Tentang Proyek

Proyek ini merupakan studi kasus mata kuliah **Pemrograman Berorientasi Objek** untuk menerapkan materi **Thread dan Database pada Java**. Aplikasi membantu usaha kuliner mengelola bahan baku per batch, menggunakan bahan berdasarkan prinsip **FEFO** (*First Expired, First Out*), serta memantau nilai kerugian dari bahan yang terbuang.

## Fitur Utama

- CRUD bahan baku, supplier, dan batch persediaan.
- Pencatatan pemakaian stok otomatis dengan urutan FEFO.
- Transaksi database dengan `commit` dan `rollback`.
- Dashboard untuk stok menipis dan batch yang sudah atau segera kedaluwarsa.
- Pencatatan batch kedaluwarsa sebagai waste.
- Laporan kerugian waste per bulan dan ekspor CSV.
- Operasi database berjalan di background thread agar antarmuka tetap responsif.

## Penerapan Materi

| Materi | Implementasi |
|---|---|
| JDBC Connector | JAR MySQL Connector/J berada di `FoodWasteTracker/lib/` dan didaftarkan sebagai Referenced Library di konfigurasi VS Code. |
| Koneksi database | `FoodWasteTracker/src/com/foodwaste/util/DBConnection.java` membuat koneksi JDBC dari `FoodWasteTracker/config.properties`. |
| DAO dan CRUD | `IngredientDAO`, `SupplierDAO`, `BatchDAO`, dan `UsageDAO` memisahkan operasi database dari UI. |
| `PreparedStatement` dan `ResultSet` | Query database menggunakan parameter, lalu membaca hasil melalui `ResultSet`. Resource ditutup menggunakan try-with-resources. |
| Transaksi | `UsageDAO.useStock()` dan `UsageDAO.writeOffExpired()` menerapkan `commit`/`rollback`. |
| Database pada thread lain | `FoodWasteTracker/src/com/foodwaste/util/Async.java` menjalankan operasi DAO pada thread `db-worker`. |
| Update GUI yang aman | Hasil thread background dikirim ke Swing Event Dispatch Thread dengan `SwingUtilities.invokeLater()`. |
| Status proses pada GUI | Tombol dinonaktifkan saat operasi berjalan, status seperti “Saving…” ditampilkan, lalu hasil atau error ditampilkan setelah proses selesai. |
| Thread terjadwal | `ExpiryScanner` memeriksa batch secara berkala menggunakan `ScheduledExecutorService`. |

### Alur Operasi Asinkron

```text
Pengguna klik tombol
        ↓
Tombol dinonaktifkan dan status proses ditampilkan
        ↓
Operasi DAO berjalan pada thread background
        ↓
SwingUtilities.invokeLater() mengirim hasil kembali ke EDT
        ↓
UI diperbarui dan tombol diaktifkan kembali
```

## Teknologi

- Java 17+
- Java Swing
- JDBC
- MySQL / MariaDB
- MySQL Connector/J
- XAMPP untuk server database lokal
- Visual Studio Code dan Extension Pack for Java (opsional)

## Struktur Direktori

```text
repository-root/
├── .vscode/
│   ├── launch.json
│   └── settings.json
├── FoodWasteTracker/
│   ├── .vscode/
│   │   ├── launch.json
│   │   └── settings.json
│   ├── lib/
│   │   └── mysql-connector-j-26.10.0.jar
│   ├── sql/
│   │   └── schema.sql
│   ├── src/
│   │   ├── com/foodwaste/
│   │   │   ├── dao/                 # DAO dan operasi database
│   │   │   ├── model/               # Model domain
│   │   │   ├── service/             # Pemindaian batch kedaluwarsa
│   │   │   ├── ui/                  # Antarmuka Java Swing
│   │   │   ├── util/                # Koneksi, thread, dan helper
│   │   │   ├── DaoDemo.java         # Demo FEFO dan rollback
│   │   │   └── Main.java            # Entry point aplikasi
│   │   └── SCREENSHOT TAMPILAN/     # Dokumentasi screenshot aplikasi
│   ├── config.properties.example
│   └── README.md
└── README.md
```

## Screenshot Aplikasi

### Dashboard
<p align="center">
  <img src="FoodWasteTracker/src/SCREENSHOT%20TAMPILAN/DASHBOARD.jpeg" alt="Dashboard" width="800">
</p>

### Bahan Baku
<p align="center">
  <img src="FoodWasteTracker/src/SCREENSHOT%20TAMPILAN/BAHAN%20BAKU.jpeg" alt="Bahan Baku" width="800">
</p>

### Barang Masuk
<p align="center">
  <img src="FoodWasteTracker/src/SCREENSHOT%20TAMPILAN/BARANG%20MASUK.jpeg" alt="Barang Masuk" width="800">
</p>

### Laporan Pemakaian
<p align="center">
  <img src="FoodWasteTracker/src/SCREENSHOT%20TAMPILAN/LAPORAN%20PEMAKAIAN.jpeg" alt="Laporan Pemakaian" width="800">
</p>

### Laporan Waste
<p align="center">
  <img src="FoodWasteTracker/src/SCREENSHOT%20TAMPILAN/LAPORAN%20WASTE.jpeg" alt="Laporan Waste" width="800">
</p>

## Persiapan Database

1. Buka **XAMPP Control Panel**, lalu klik **Start** pada baris **MySQL**.
2. Buka phpMyAdmin di `http://localhost/phpmyadmin`.
3. Pilih tab **Import**, pilih `FoodWasteTracker/sql/schema.sql`, lalu jalankan import.
4. Import schema hanya untuk membuat atau mengatur ulang database contoh. **Schema menghapus dan membuat ulang tabel**, sehingga data yang sudah ada akan hilang jika di-import ulang.

## Menyiapkan MySQL Connector/J

JAR Connector/J disimpan di dalam folder project:

```text
FoodWasteTracker/lib/mysql-connector-j-26.10.0.jar
```

Konfigurasi `FoodWasteTracker/.vscode/settings.json` mendaftarkan `lib/**/*.jar` sebagai library Java. Di VS Code, pastikan JAR terlihat pada **JAVA PROJECTS → Referenced Libraries**. Jika belum terlihat, refresh Java project atau tambahkan JAR dari folder `FoodWasteTracker/lib/` melalui panel tersebut.

## Konfigurasi Koneksi

Salin `FoodWasteTracker/config.properties.example` menjadi `FoodWasteTracker/config.properties`. Sesuaikan username dan password dengan konfigurasi MySQL lokal:

```properties
db.url=jdbc:mysql://127.0.0.1:3306/foodwaste_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Makassar
db.user=root
db.password=
demo.delay.ms=1200
```

Konfigurasi XAMPP standar biasanya memakai user `root` tanpa password. Jika server lokal menggunakan password, isi nilai `db.password` sesuai konfigurasi tersebut. File `config.properties` diabaikan oleh Git agar konfigurasi lokal tidak ikut dipublikasikan.

`demo.delay.ms` adalah jeda simulasi supaya status proses terlihat saat demonstrasi. Ubah menjadi `0` untuk menonaktifkannya.

## Menjalankan Aplikasi

### Visual Studio Code

1. Buka folder project `FoodWasteTracker/` yang berisi `src/`, `lib/`, `sql/`, dan `.vscode/`.
2. Jalankan MySQL dari XAMPP dan pastikan `config.properties` sudah tersedia.
3. Buka **Run and Debug**, lalu pilih **Run FoodWasteTracker**.

### Windows PowerShell

Jalankan perintah dari folder project:

```powershell
Set-Location .\FoodWasteTracker
$files = Get-ChildItem -Path .\src -Recurse -Filter *.java | ForEach-Object { $_.FullName }
javac -encoding UTF-8 -cp ".\lib\*" -d .\out $files
java -cp ".\out;.\lib\*" com.foodwaste.Main
```

Untuk menjalankan demonstrasi konsol:

```powershell
Set-Location .\FoodWasteTracker
java -cp ".\out;.\lib\*" com.foodwaste.DaoDemo
```

### Linux / macOS

```bash
cd FoodWasteTracker
javac -encoding UTF-8 -cp "lib/*" -d out $(find src -name "*.java")
java -cp "out:lib/*" com.foodwaste.Main
```

## Skenario Demonstrasi

1. Buka **Dashboard** dan amati ringkasan batch expired, batch yang segera expired, serta stok menipis.
2. Di tab **Pemakaian**, catat penggunaan 12 kg Ayam dengan alasan `COOKING`; sistem menggunakan batch berdasarkan urutan FEFO.
3. Coba catat pemakaian melebihi stok yang tersedia. Transaksi harus dibatalkan dan stok tidak berubah.
4. Catat batch yang kedaluwarsa sebagai waste, kemudian periksa hasilnya pada **Laporan Waste**.
5. Ekspor laporan ke CSV.

Database contoh dapat dipulihkan dengan mengimpor ulang `FoodWasteTracker/sql/schema.sql`. Proses ini akan menghapus data demo sebelumnya.
