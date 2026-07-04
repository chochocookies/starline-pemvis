# Starline — Smart Retail Management System (SRMS)
**Dokumentasi Lengkap Proyek**
Aplikasi desktop manajemen retail (toko/minimarket) berbasis **Java Swing**, dibangun dengan pola **MVC + DAO**, menggunakan **NetBeans Matisse GUI Builder** dan database **MySQL**. Mencakup transaksi penjualan & pembelian, manajemen stok dengan riwayat audit, data master, laporan, dan kontrol akses berbasis role.

---

## Preview Tampilan

### Dashboard
![Dashboard](docs/dashboard.PNG)
*Ringkasan bisnis: kartu summary (total barang, supplier, customer, penjualan hari ini, stok kritis), tabel transaksi terakhir, dan aktivitas terbaru. Tab yang tampil menyesuaikan role user yang login.*

### Penjualan (Kasir/POS)
![Penjualan](docs/penjualan.PNG)
*Layar kasir 3 panel: riwayat transaksi (kiri), pencarian barang & keranjang (tengah), ringkasan pembayaran (kanan).*

### Laporan
![Laporan](docs/laporan.PNG)
*Laporan Penjualan, Pembelian, Barang Terlaris, dan Stok Rendah — masing-masing bisa difilter per tanggal dan diekspor ke PDF.*

---

## Fitur Utama

- **Autentikasi & Registrasi** — login dengan password ter-hash (SHA-256), registrasi akun baru.
- **Dashboard** — ringkasan bisnis real-time dengan kartu statistik dan tabel aktivitas, tab menyesuaikan role.
- **Transaksi Penjualan (POS/Kasir)** — pencarian barang cepat (live search), keranjang multi-item, beberapa metode pembayaran, cetak struk (PDF).
- **Transaksi Pembelian** — input pembelian dari supplier, stok bertambah otomatis secara atomik.
- **Manajemen Stok** — monitoring status stok (HABIS/KRITIS/RENDAH/AMAN) seluruh barang, penyesuaian stok manual dengan **riwayat audit lengkap** (fitur baru — lihat [bagian khusus](#fitur-riwayat-penyesuaian-stok)).
- **Data Master** — CRUD Barang, Kategori, Supplier, Customer, Pegawai, dan User sistem.
- **Laporan & Export PDF** — laporan penjualan, pembelian, barang terlaris, dan stok rendah, dengan filter rentang tanggal dan preview cetak sebelum export.
- **Role-Based Access Control** — 4 level akses (ADMIN, KASIR, STAFF_GUDANG, SUPERVISOR) yang menentukan tab/menu apa saja yang terlihat.
- **UI konsisten** — tema terang (FlatLaf), header seragam di setiap halaman, icon SVG dengan kontras otomatis di background gelap maupun terang.

---
## Struktur Database

Database: `smart_retail_netbeans` (MySQL). Tabel inti yang dipakai aplikasi:

| Tabel / View | Keterangan |
|---|---|
| `users` | Akun sistem (username, password hash, nama, email, role, status aktif) |
| `barang` | Master produk (kode, PLU, barcode, nama, kategori, supplier, harga, stok, stok minimum, satuan) |
| `kategori` | Kategori barang |
| `supplier` | Data supplier |
| `customer` | Data customer (id=1 = "Umum/Walk-in", default & tidak bisa dihapus) |
| `pegawai` | Data pegawai/karyawan |
| `transaksi` | Header transaksi penjualan **dan** pembelian, dibedakan kolom `tipe` |
| `transaksi_detail` | Item per transaksi (barang, qty, harga saat transaksi) |
| `riwayat_stok` |  Jejak audit penyesuaian stok manual |
| `v_barang_terlaris`, `v_laporan_penjualan`, `v_laporan_pembelian`, `v_stok_rendah` | View SQL untuk mempercepat query laporan di `LaporanDAO` |

---

## 1. Identitas Proyek

| Atribut | Detail |
|---|---|
| Nama Aplikasi | Starline — Smart Retail Management System (SRMS) |
| Jenis | Aplikasi Desktop (Java Swing) |
| Studi Kasus | Sistem manajemen retail/toko: penjualan, pembelian, stok, dan laporan |
| IDE Pengembangan | Apache NetBeans 8.2 |
| Build Tool | Apache Maven |
| Bahasa | Java 8 |
| Basis Data | MySQL / MariaDB |
| Arsitektur | MVC (Model–View–Controller) dengan layer DAO terpisah |
| Tema Antarmuka | FlatLaf (Light) dengan ikon SVG custom |

---

## 2. Arsitektur Perangkat Lunak

Proyek ini disusun dengan pemisahan tanggung jawab empat lapis, agar mudah diuji dan dikembangkan lebih lanjut:

```
com.app.starline
├── config/         → DBConnection, SessionManager, AppConfig
├── controller/      → 1 controller per modul, menjembatani view ↔ dao
├── dao/             → akses SQL murni, transaksi atomik untuk operasi multi-tabel
├── model/           → POJO entitas
├── utils/           → helper lintas form (icon, currency, validasi, hash, role, dll)
├── view/
│   ├── auth/         → LoginForm, RegisterForm
│   ├── dashboard/     → DashboardForm
│   ├── master/        → BarangForm(+Dialog), KategoriForm, SupplierForm, CustomerForm, PegawaiForm, UserForm
│   ├── transaksi/      → PenjualanForm, PembelianForm, StokForm(+HistoryDialog)
│   ├── laporan/        → LaporanForm
│   └── component/      → RoundedButton, StatusBadge, SummaryCard, TableRenderer (komponen custom re-usable)
└── Main.java      → entry point aplikasi

**Prinsip kunci:** `view` tidak pernah memanggil SQL langsung — semua permintaan data melewati `controller` lalu `dao`. Ini memudahkan penggantian database atau penambahan unit test di masa depan tanpa menyentuh tampilan.

```

---

## 3. Cara Menjalankan Proyek

### 3.1 Prasyarat
- JDK 8 atau lebih baru
- Apache NetBeans 8.2 (atau versi lain yang mendukung Maven + GUI Builder/Matisse)
- XAMPP / MySQL Server / MariaDB aktif di `localhost:3306`
- Koneksi internet (untuk Maven mengunduh dependency saat build pertama kali)

### 3.2 Setup Database
1. Buka phpMyAdmin atau klien MySQL pilihan Anda.
2. Buat database baru bernama `smart_retail_netbeans`.
3. Import file `smart_retail_netbeans.sql` yang disertakan ke database tersebut.

### 3.3 Konfigurasi Koneksi
Buka `src/main/java/com/app/starline/config/DBConnection.java` dan sesuaikan bila perlu:
```java
private static final String HOST     = "localhost";
private static final String PORT     = "3306";
private static final String DB_NAME  = "smart_retail_netbeans";
private static final String USER     = "root";
private static final String PASSWORD = "";   // sesuaikan jika MySQL Anda berpassword
```

### 3.4 Build & Jalankan
1. Buka proyek di NetBeans (`File → Open Project`).
2. Klik kanan proyek → **Clean and Build** (Maven akan mengunduh seluruh dependency otomatis).
3. Jalankan `Main.java` (atau klik tombol Run pada proyek).

### 3.5 Akun Login Default
Sesuaikan dengan data pada `INSERT INTO users` di file SQL — pastikan minimal satu akun tiap role (ADMIN, KASIR, STAFF_GUDANG, SUPERVISOR) tersedia untuk demo akses bertingkat.

---

## 4. Dependency Pihak Ketiga

| Library | Versi | Fungsi |
|---|---|---|
| `mysql-connector-j` | 8.0.33 | Driver JDBC untuk koneksi ke MySQL/MariaDB |
| `flatlaf` | 3.4 | Look-and-feel modern pengganti tampilan Swing default |
| `flatlaf-extras` | 3.4 | Dukungan tambahan FlatLaf, termasuk rendering ikon SVG |
| `jsvg` | 1.2.0 | Parser SVG yang dipakai FlatLaf untuk menampilkan ikon `.svg` |
| `openpdf` | 1.3.30 | Pembuatan dokumen PDF untuk fitur ekspor laporan |

> Semua dependency diunduh otomatis oleh Maven dari Maven Central saat *Clean and Build* pertama kali. Pastikan koneksi internet aktif.

---

## 5. Skema Basis Data (Ringkasan)

| Tabel | Fungsi |
|---|---|
| `users` | Akun login + role (ADMIN, KASIR, STAFF_GUDANG, SUPERVISOR) |
| `barang` | Master data barang/produk (kode, nama, harga, stok, kategori, supplier) |
| `kategori` | Kategori barang |
| `supplier` | Data pemasok |
| `customer` | Data pelanggan + poin loyalitas |
| `pegawai` | Data kepegawaian (NIK, jabatan, status) |
| `transaksi` | Header transaksi (penjualan **dan** pembelian, dibedakan kolom `tipe`) |
| `transaksi_detail` | Rincian per-item dari setiap transaksi |
| `v_barang_terlaris` | VIEW: agregasi barang terlaris berdasarkan qty terjual |
| `v_laporan_penjualan` / `v_laporan_pembelian` | VIEW: data laporan siap pakai per transaksi |
| `v_stok_rendah` | VIEW: barang dengan stok ≤ stok minimum (untuk modul Stok & Laporan) |

---

## 6. Hak Akses Berdasarkan Role (RBAC)

Pengendalian akses dilakukan di `RoleUtil.java` dan diterapkan otomatis saat login (tab yang tidak diizinkan akan disembunyikan dari `JTabbedPane` utama).

| Modul / Tab | ADMIN | KASIR | STAFF_GUDANG | SUPERVISOR |
|---|---|---|---|---|
| Dashboard | ✅ | ✅ | ✅ | ✅ |
| Penjualan | ✅ | ✅ | ❌ | ✅ |
| Barang | ✅ | ❌ | ✅ | ✅ |
| Stok | ✅ | ❌ | ✅ | ✅ |
| Pembelian | ✅ | ❌ | ✅ | ✅ |
| Customer | ✅ | ✅ | ❌ | ✅ |
| Supplier | ✅ | ❌ | ✅ | ✅ |
| Kategori | ✅ | ❌ | ✅ | ✅ |
| Laporan | ✅ | ❌ | ❌ | ✅ |
| Pegawai | ✅ | ❌ | ❌ | ✅ |
| User | ✅ | ❌ | ❌ | ❌ |

---

## 7. Dokumentasi Setiap JForm

Setiap form di bawah ini dibuat menggunakan **NetBeans GUI Builder (Matisse)** dengan `GroupLayout`, sehingga seluruh tata letak tetap dapat di-*drag-and-drop* dan diedit visual di NetBeans Form Editor.

### 7.1 `LoginForm`
**Lokasi:** `view/auth/LoginForm.java` (+ `.form`)
**Fungsi:** Gerbang masuk aplikasi. Memvalidasi kombinasi username/password terhadap tabel `users`, lalu menyimpan sesi (`SessionManager`) sebelum membuka `DashboardForm`.
**Komponen utama:** `txtUsername`, `txtPassword` (JPasswordField), `btnLogin`, `lblError` (pesan kesalahan dinamis).
**Alur:** Input → `LoginController.login()` → `UserDAO` query → jika valid, role disimpan ke sesi → buka Dashboard sesuai hak akses.

### 7.2 `RegisterForm`
**Lokasi:** `view/auth/RegisterForm.java` (+ `.form`)
**Fungsi:** Pendaftaran akun baru (opsional, biasanya untuk demo/testing).
**Komponen utama:** `txtUsername`, `txtNamaLengkap`, `txtEmail`, `txtPassword`, `txtConfirmPassword` (dengan tombol *show/hide password* `btnShowPass`/`btnShowConfirmPass`), `cmbRole`, `btnRegister`.
**Validasi:** Username unik, password & konfirmasi password harus cocok, semua field wajib diisi.

### 7.3 `DashboardForm`
**Lokasi:** `view/dashboard/DashboardForm.java` (+ `.form`)
**Fungsi:** Layar utama setelah login. Menjadi **container** dari seluruh modul lain melalui `JTabbedPane` — setiap modul (Penjualan, Barang, dst.) dimuat sebagai tab terpisah secara dinamis sesuai hak akses role yang login.
**Komponen utama:**
- 5 kartu ringkasan (`cardBarang`, `cardSupplier`, `cardCustomer`, `cardPenjualan`, `cardStokMin`) — masing-masing dengan ikon, warna aksen, dan latar soft pastel.
- Tabel **Transaksi Terakhir** (`tblTrxTerakhir`) — 10 transaksi terbaru dengan badge status (SELESAI/BATAL/PENDING) berikon dan berwarna.
- Tabel **Aktivitas Terbaru** (`tblAktivitas`) — gabungan aktivitas penjualan & pembelian terbaru dengan badge tipe berikon.
- Badge role pengguna (`lblRoleBadge`) — warna berbeda untuk tiap role.
**Fitur khusus:** Setiap tab modul memiliki ikon SVG sendiri (`setIconAt`); akses tab difilter otomatis lewat `applyRoleVisibility()`.

### 7.4 `BarangForm`
**Lokasi:** `view/master/BarangForm.java` (+ `.form`)
**Fungsi:** CRUD master data barang/produk.
**Field input:** `txtKodeBarang` (auto-generate), `txtNamaBarang`, `txtBarcode`, `txtPlu`, `cmbKategori`, `cmbSupplier`, `txtHargaBeli`, `txtHargaJual`, `txtStok`, `txtStokMinimum`, `txtSatuan`, `txtDeskripsi`.
**Tabel:** `tblBarang` — daftar seluruh barang dengan live search (`txtCari`).
**Fitur khusus:** Live search real-time (debounce) pada `txtCari`; validasi kode barang unik; auto-generate kode format `BRG-XXXX`.

### 7.5 `CustomerForm`
**Lokasi:** `view/master/CustomerForm.java` (+ `.form`)
**Fungsi:** CRUD data pelanggan.
**Field input:** `txtKodeCustomer` (auto-generate), `txtNamaCustomer`, `txtTelepon`, `txtEmail`, `txtAlamat`, `txtPoin`.
**Tabel:** `tblCustomer` dengan live search (nama, kode, telepon, email).

### 7.6 `SupplierForm`
**Lokasi:** `view/master/SupplierForm.java` (+ `.form`)
**Fungsi:** CRUD data pemasok/supplier.
**Field input:** `txtKodeSupplier`, `txtNamaSupplier`, `txtTelepon`, `txtEmail`, `txtAlamat`, `txtContactPerson`, `chkAktif` (status aktif/nonaktif).
**Tabel:** `tblSupplier` dengan live search.

### 7.7 `KategoriForm`
**Lokasi:** `view/master/KategoriForm.java` (+ `.form`)
**Fungsi:** CRUD kategori barang (form paling sederhana — dua field saja).
**Field input:** `txtNamaKategori`, `txtDeskripsi`.
**Tabel:** `tblKategori` dengan live search.

### 7.8 `PegawaiForm`
**Lokasi:** `view/master/PegawaiForm.java` (+ `.form`)
**Fungsi:** CRUD data kepegawaian.
**Field input:** `txtNik` (auto-generate), `txtNama`, `txtJabatan`, `txtTelepon`, `txtEmail`, `txtAlamat`, `txtTglMasuk`, `cmbStatus` (Aktif/Cuti/Resign).
**Tabel:** `tblPegawai` dengan live search.

### 7.9 `UserForm`
**Lokasi:** `view/master/UserForm.java` (+ `.form`)
**Fungsi:** CRUD akun pengguna sistem (akses paling terbatas — hanya ADMIN).
**Field input:** `txtUsername`, `txtNamaLengkap`, `txtEmail`, `txtPassword`, `cmbRole` (KASIR/STAFF_GUDANG/SUPERVISOR/ADMIN), `chkAktif`, `btnResetPassword`.
**Tabel:** `tblUser` dengan live search (password **tidak** pernah ikut ditampilkan/dicari, demi keamanan).

### 7.10 `PenjualanForm`
**Lokasi:** `view/transaksi/PenjualanForm.java` (+ `.form`)
**Fungsi:** Transaksi kasir (Point of Sale).
**Komponen utama:** `txtCariBarang` (dengan **dropdown live search autocomplete** — mengetik nama/kode barang langsung menampilkan saran, klik/Enter untuk masuk keranjang), `tblKeranjang` (qty dapat diedit langsung di tabel), `cmbCustomer`, pilihan metode bayar (`rbTunai`/`rbKartu`/`rbTransfer`), `txtBayar`, `txtDiskon`, `lblKembalian` (kalkulasi otomatis), `btnProses`.
**Alur transaksi:** Tambah item ke keranjang → pilih metode bayar → input jumlah bayar → `btnProses` memanggil `TransaksiDAO.insertPenjualan()` yang menjalankan **transaksi SQL atomik** (insert header + detail + potong stok barang sekaligus; jika satu langkah gagal, semua dibatalkan/rollback).

### 7.11 `PembelianForm`
**Lokasi:** `view/transaksi/PembelianForm.java` (+ `.form`)
**Fungsi:** Pencatatan pembelian/restock barang dari supplier.
**Komponen utama:** `txtCariBarang` (dropdown live search yang otomatis mengisi harga beli default dari master lalu memindahkan fokus ke `txtQtyBeli`), `txtHargaBeli`, `txtQtyBeli`, `tblItem`, `cmbSupplier`, metode bayar, `btnProses`.
**Alur transaksi:** Sama prinsipnya dengan Penjualan — transaksi atomik yang menambah stok barang sekaligus mencatat header+detail pembelian.

### 7.12 `StokForm`
**Lokasi:** `view/transaksi/StokForm.java` (+ `.form`)
**Fungsi:** Monitoring & penyesuaian stok kritis (barang dengan stok ≤ stok minimum, diambil dari VIEW `v_stok_rendah`).
**Tabel:** `tblStok` — kolom Stok, Stok Min, dan Kekurangan dapat **diurutkan** (sortable) dengan klik header; default terurut dari kekurangan terbesar.
**Field input:** `txtStokBaru` untuk penyesuaian manual stok barang terpilih.
**Catatan desain:** Form ini *sengaja* hanya menampilkan barang stok kritis (bukan seluruh barang) — bila tidak ada barang kritis, ditampilkan pesan positif "semua stok masih aman".

### 7.13 `LaporanForm`
**Lokasi:** `view/laporan/LaporanForm.java` (+ `.form` — lihat detail lengkap di Bagian 8)
**Fungsi:** Pusat laporan dengan 4 sub-tab, masing-masing memiliki filter tanggal dan tombol **Export PDF**.

---

## 8. Dokumentasi Modul Laporan (Report)

Modul Laporan terdiri dari **4 sub-tab** di dalam satu `JTabbedPane` (`tabPane`), masing-masing menampilkan data dari VIEW database terkait dan dapat diekspor ke PDF secara independen.

### 8.1 Tab "Penjualan"
- **Sumber data:** VIEW `v_laporan_penjualan`
- **Filter:** Rentang tanggal (`txtDariPenjualan` s/d `txtSampaiPenjualan`)
- **Kolom tabel (`tblPenjualan`):** No. Transaksi, Tanggal, Kasir, Customer, Item, Total, Diskon, Grand Total, Metode, Status
- **Ringkasan:** Total transaksi & total omzet periode terpilih (`lblRingkasanPenjualan`)

### 8.2 Tab "Pembelian"
- **Sumber data:** VIEW `v_laporan_pembelian`
- **Filter:** Rentang tanggal (`txtDariPembelian` s/d `txtSampaiPembelian`)
- **Kolom tabel (`tblPembelian`):** No. Pembelian, Tanggal, Petugas, Supplier, Item, Grand Total, Status
- **Ringkasan:** Total pembelian & total nilai periode terpilih (`lblRingkasanPembelian`)

### 8.3 Tab "Barang Terlaris"
- **Sumber data:** VIEW `v_barang_terlaris`
- **Kolom tabel (`tblTerlaris`):** #, Kode, Nama Barang, Kategori, Total Qty, Total Omzet
- **Urutan:** Berdasarkan total quantity terjual (descending)

### 8.4 Tab "Stok Rendah"
- **Sumber data:** VIEW `v_stok_rendah`
- **Kolom tabel (`tblStokRendah`):** Kode, Nama Barang, Kategori, Stok, Stok Min, Kekurangan, Satuan
- **Urutan:** Berdasarkan kekurangan terbesar (paling kritis di atas)

### 8.5 Mekanisme Export PDF
Setiap tab memiliki tombol **"Export PDF"** yang memanggil `PdfReportUtil.exportTable()` — utility berbasis library **OpenPDF** (pengganti JasperReports yang lebih ringan, satu dependency, kompatibel Java 8). Proses ekspor:
1. Pengguna memilih lokasi & nama file via `JFileChooser`.
2. `PdfReportUtil` membaca data langsung dari `JTable` yang sedang tampil (termasuk filter yang aktif).
3. PDF dibangun dengan header judul, sub-judul (periode/filter), tabel data terformat dengan warna selang-seling, dan baris ringkasan di bagian bawah.
4. Setelah berhasil, pengguna ditanya apakah ingin langsung membuka file PDF tersebut.

---

## 9. Fitur Unggulan untuk Demo

Berikut fitur yang disarankan untuk ditunjukkan saat presentasi/showcase:

1. **Role-Based Access Control** — login dengan 4 akun berbeda role, tunjukkan tab yang muncul berbeda-beda.
2. **Live Search di semua modul master** — ketik di kotak pencarian, tabel langsung terfilter tanpa klik tombol.
3. **Live Search Autocomplete di Penjualan/Pembelian** — ketik nama barang, dropdown saran muncul otomatis.
4. **Transaksi Atomik** — proses penjualan/pembelian mengubah header, detail, dan stok barang dalam satu transaksi SQL (all-or-nothing).
5. **Dashboard real-time** — kartu ringkasan dan tabel aktivitas terbaru yang ter-update otomatis.
6. **Export Laporan ke PDF** — tunjukkan laporan penjualan/pembelian/terlaris/stok rendah diekspor jadi dokumen PDF profesional.
7. **Sortable table** di modul Stok — klik header kolom untuk mengurutkan barang paling kritis.

---

## 10. Struktur Folder Lengkap

```
starline-82/
├── pom.xml                          # Konfigurasi Maven (dependency, repository)
├── src/main/java/com/app/starline/
│   ├── Main.java                    # Entry point aplikasi
│   ├── Starline.java                # Inisialisasi tampilan/LookAndFeel
│   ├── config/                      # DBConnection, SessionManager, AppConfig
│   ├── controller/                  # Logika bisnis tiap modul
│   ├── dao/                         # Akses database tiap modul
│   ├── model/                       # POJO tiap entitas/tabel
│   ├── utils/                       # IconUtil, LiveSearchUtil, PdfReportUtil, dll.
│   └── view/
│       ├── auth/                    # LoginForm, RegisterForm
│       ├── dashboard/                # DashboardForm
│       ├── master/                   # BarangForm, CustomerForm, SupplierForm, dst.
│       ├── transaksi/                # PenjualanForm, PembelianForm, StokForm
│       ├── laporan/                  # LaporanForm
│       └── component/                # Komponen UI kustom (TableRenderer, dll.)
└── src/main/resources/
    └── icons/                       # Seluruh ikon SVG aplikasi
```

---
