# Toko Obat - Aplikasi Web Manajemen Apotek

Aplikasi web manajemen apotek yang dirancang untuk mengelola data master, pencatatan transaksi pembelian, penjualan obat, retur obat ke supplier, serta pelaporan keuangan dan stok secara komprehensif.

Aplikasi dibangun menggunakan **Java 21**, **Spring Boot 4.2.0**, **Spring Web MVC**, **Thymeleaf**, **Spring Data JPA (Hibernate)**, dan database **MySQL / MariaDB**.

---

## 1. Prasyarat Sistem

Sebelum menjalankan aplikasi, pastikan komputer Anda telah memenuhi prasyarat berikut:
- **Java Development Kit (JDK) 21** atau versi lebih baru (periksa dengan perintah: `java -version`)
- **MySQL / MariaDB Server** (misalnya melalui paket XAMPP atau instalasi standalone, berjalan di port default `3306`)
- **Maven Wrapper** (sudah tersedia di dalam proyek: `.\mvnw.cmd`)
- Koneksi internet aktif saat menjalankan aplikasi pertama kali untuk memuat Bootstrap 5 dan Bootstrap Icons melalui CDN.

---

## 2. Cara Menyiapkan Database

1. Pastikan layanan MySQL/MariaDB sudah aktif.
2. Buat database baru bernama `jwp_apotek`:
   ```sql
   CREATE DATABASE IF NOT EXISTS jwp_apotek;
   ```
3. Konfigurasi koneksi database berada di `src/main/resources/application.properties`:
   - URL: `jdbc:mysql://localhost:3306/jwp_apotek`
   - Username default: `root`
   - Password default: *(kosong)*
4. Eksekusi skrip tabel skema database apotek (tabel `obat`, `supplier`, `pelanggan`, `pembelian`, `detail_pembelian`, `penjualan`, `detail_penjualan`, `retur_obat`, `detail_retur`).
   > **Catatan Penting:** Pengaturan `spring.jpa.hibernate.ddl-auto=validate` digunakan agar Hibernate memvalidasi kecocokan entitas dengan skema fisik tabel tanpa memodifikasi skema secara otomatis.
5. Eksekusi skrip SQL pembuatan view database pelaporan yang terdokumentasi di file `docs/laporan-views.sql`:
   - `v_laporan_penjualan`
   - `v_laporan_pembelian`
   - `v_laporan_stok_kadaluarsa`
   - `v_laporan_laba`

---

## 3. Cara Menjalankan Aplikasi

Jalankan perintah berikut pada terminal PowerShell / Command Prompt dari direktori akar proyek:

```powershell
.\mvnw.cmd spring-boot:run
```

Setelah log konsol menampilkan `Tomcat started on port 8080`, buka browser web Anda dan akses:
```
http://localhost:8080/
```

### Menjalankan Unit Test

Untuk mengeksekusi seluruh pengujian otomatis logika bisnis:
```powershell
.\mvnw.cmd test
```

---

## 4. Struktur Package Proyek

Kode sumber aplikasi terorganisasi di bawah base package `com.tokoobat.tokoobat`:

```
src/main/java/com/tokoobat/tokoobat/
├── controller/         # Menangani HTTP request, pemetaan URL, validasi form, dan Post-Redirect-Get
│   ├── HomeController.java
│   ├── ObatController.java
│   ├── SupplierController.java
│   ├── PelangganController.java
│   ├── PembelianController.java
│   ├── PenjualanController.java
│   ├── ReturController.java
│   └── LaporanController.java
├── service/            # Logika bisnis transaksi (@Transactional), perhitungan laba, dan pembacaan view
│   ├── DashboardService.java
│   ├── ObatService.java
│   ├── SupplierService.java
│   ├── PelangganService.java
│   ├── PembelianService.java
│   ├── PenjualanService.java
│   ├── ReturService.java
│   └── LaporanService.java
├── repository/         # Akses data Spring Data JPA (query JOIN FETCH anti N+1)
│   ├── ObatRepository.java
│   ├── SupplierRepository.java
│   ├── PelangganRepository.java
│   ├── PembelianRepository.java
│   ├── PenjualanRepository.java
│   └── ReturRepository.java
├── model/              # JPA Entity murni (getter/setter manual tanpa dependensi Lombok)
│   ├── Obat.java
│   ├── Supplier.java
│   ├── Pelanggan.java
│   ├── Pembelian.java
│   ├── DetailPembelian.java
│   ├── Penjualan.java
│   ├── DetailPenjualan.java
│   ├── ReturObat.java
│   └── DetailRetur.java
└── dto/                # Data Transfer Object untuk form multi-baris dan transfer data laporan
    ├── PembelianForm.java & DetailPembelianItem.java
    ├── PenjualanForm.java & DetailPenjualanItem.java
    ├── ReturForm.java & DetailReturItem.java
    ├── LaporanPenjualanDto.java
    ├── LaporanPembelianDto.java
    ├── LaporanStokDto.java
    └── LaporanLabaDto.java

src/main/resources/
├── templates/          # Halaman antarmuka Thymeleaf HTML
│   ├── fragments/layout.html   # Template master layout, navbar, footer, & CSS cetak
│   ├── index.html              # Dashboard kartu ringkasan metrik
│   ├── error.html              # Penanganan halaman error ramah pengguna (404, 500)
│   ├── obat/                   # Tampilan daftar dan formulir obat
│   ├── supplier/               # Tampilan daftar dan formulir supplier
│   ├── pelanggan/              # Tampilan daftar dan formulir pelanggan
│   ├── pembelian/              # Formulir transaksi dinamis, daftar, dan rincian pembelian
│   ├── penjualan/              # Formulir transaksi dinamis, daftar, rincian, dan nota struk kasir
│   ├── retur/                  # Formulir transaksi dinamis, daftar, dan rincian retur obat
│   └── laporan/                # Laporan Penjualan, Pembelian, Stok & Kadaluarsa, dan Laba Bersih
└── application.properties # Konfigurasi datasource, JPA dialect MariaDB, dan open-in-view=false
```

---

## 5. Daftar Fitur Utama

1. **Dashboard Ringkasan Eksekutif**
   - Menampilkan 4 kartu ringkasan berbasis query agregat efisien (`COUNT` dan `SUM`):
     - Jumlah varian jenis obat
     - Jumlah obat dengan stok menipis ($\le 10$)
     - Jumlah obat yang sudah kedaluwarsa
     - Total pendapatan penjualan hari ini
2. **Manajemen Master Data (CRUD)**
   - **Obat**: Input ID manual unik, nama, kategori, satuan, harga beli, harga jual, stok, tanggal kedaluwarsa. Dilengkapi peringatan jika harga jual lebih rendah dari harga beli, badge visual stok menipis dan kedaluwarsa, serta proteksi penghapusan data berelasi transaksi.
   - **Supplier**: Kode supplier unik, nama, nomor telepon (validasi digit/tanda plus), dan alamat.
   - **Pelanggan**: Kode pelanggan unik, nama, nomor telepon, dan alamat.
3. **Transaksi Pembelian Obat**
   - Penomoran faktur otomatis per hari dengan format `BL-yyyyMMdd-NNN`.
   - Formulir multi-baris dinamis (tambah/hapus baris menggunakan vanilla JavaScript tanpa pustaka eksternal).
   - Penambahan stok otomatis saat pembelian berhasil disimpan.
   - Pembaruan harga beli obat secara otomatis mengikuti harga beli terbaru dari faktur terkait.
   - Validasi ketat anti-duplikasi obat pada faktur yang sama.
4. **Transaksi Penjualan Obat**
   - Penomoran faktur otomatis per hari dengan format `JL-yyyyMMdd-NNN`.
   - Formulir kasir interaktif dengan dropdown obat yang menyajikan sisa stok dan menandai obat yang habis/kedaluwarsa.
   - Snapshot harga beli dan harga jual diambil langsung dari database saat transaksi (tidak bergantung nilai input browser).
   - Perhitungan otomatis subtotal, laba bersih per item, total bayar, dan total akumulasi laba di server.
   - Proteksi stok konkuren menggunakan penguncian baris pesimistik (`@Lock(LockModeType.PESSIMISTIC_WRITE)` / `SELECT ... FOR UPDATE`) untuk mencegah stok bernilai negatif akibat pembelian bersamaan.
   - Penolakan otomatis transaksi jika obat telah kedaluwarsa atau stok tidak mencukupi.
   - Halaman cetak nota transaksi kasir tanpa menampilkan informasi margin keuntungan apotek kepada pembeli.
5. **Transaksi Retur Obat ke Supplier**
   - Penomoran retur otomatis berformat `RT-yyyyMMdd-NNN`.
   - Pengembalian obat mengurangi stok apotek dengan mekanisme penguncian pesimistik yang konsisten.
   - Validasi ketat yang menolak retur jika kuantitas melebihi stok fisik yang tersedia di apotek.
6. **Laporan & Analisis Data**
   - **Laporan Penjualan**: Filter rentang tanggal, rincian per faktur dan item, total penjualan.
   - **Laporan Pembelian**: Filter rentang tanggal, rincian pengadaan supplier, total pengeluaran.
   - **Laporan Stok & Kadaluarsa**: Pemantauan status obat dengan filter fleksibel (*Semua*, *Hanya Kadaluarsa*, *Kadaluarsa dalam 90 Hari*).
   - **Laporan Laba Bersih**: Analisis pergerakan margin keuntungan per item obat beserta 3 kartu ringkasan total (Total Pendapatan, Total Modal HPP, Total Laba Bersih).
   - **Cetak Siap Pakai**: Tombol "Cetak" dengan aturan `@media print` yang menyembunyikan navigasi dan filter.
   - **Ekspor CSV Mandiri**: Menghasilkan file CSV berekstensi `.csv` berstandar UTF-8 dengan BOM (`\uFEFF`) sehingga langsung terbuka rapi di Microsoft Excel.
