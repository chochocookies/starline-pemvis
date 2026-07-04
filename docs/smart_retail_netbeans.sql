-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Generation Time: Jul 03, 2026 at 02:18 PM
-- Server version: 10.4.32-MariaDB
-- PHP Version: 8.2.12

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `smart_retail_netbeans`
--

-- --------------------------------------------------------

--
-- Table structure for table `barang`
--

CREATE TABLE `barang` (
  `id` int(11) NOT NULL,
  `kode_barang` varchar(30) DEFAULT NULL,
  `plu` varchar(20) DEFAULT NULL,
  `barcode` varchar(30) DEFAULT NULL,
  `modis` varchar(30) DEFAULT NULL,
  `nama_barang` varchar(200) NOT NULL,
  `kategori_id` int(11) DEFAULT NULL,
  `supplier_id` int(11) DEFAULT NULL,
  `harga_beli` decimal(15,2) DEFAULT 0.00,
  `harga_jual` decimal(15,2) DEFAULT 0.00,
  `stok` int(11) DEFAULT 0,
  `stok_minimum` int(11) DEFAULT 5,
  `satuan` varchar(20) DEFAULT 'pcs',
  `deskripsi` text DEFAULT NULL,
  `image_url` varchar(500) DEFAULT NULL,
  `created_at` datetime DEFAULT current_timestamp(),
  `updated_at` datetime DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `barang`
--

INSERT INTO `barang` (`id`, `kode_barang`, `plu`, `barcode`, `modis`, `nama_barang`, `kategori_id`, `supplier_id`, `harga_beli`, `harga_jual`, `stok`, `stok_minimum`, `satuan`, `deskripsi`, `image_url`, `created_at`, `updated_at`) VALUES
(1, 'BRG-001', '20046106', '8992907952334', 'ACRCAKE02222', 'SARI ROTI SANDWICH KEJU', 1, 1, 5500.00, 7500.00, 68, 10, 'pcs', NULL, 'https://www.klikindomaret.com/search?keyword=20046106', '2026-04-16 10:06:45', '2026-04-24 19:26:21'),
(2, 'BRG-002', '20046107', '8992907952341', 'ACRCAKE02222', 'SARI ROTI SANDWICH BLUEBERRY', 1, 1, 5500.00, 7500.00, 36, 10, 'pcs', NULL, 'https://www.klikindomaret.com/search?keyword=20046107', '2026-04-16 10:06:45', '2026-04-16 10:06:45'),
(3, 'BRG-003', '10018154', '8992907141004', 'BSMP3DX96627', 'SARI ROTI TAWAR CHIP 275G', 1, 1, 12000.00, 15500.00, 35, 10, 'pcs', NULL, 'https://www.klikindomaret.com/search?keyword=10018154', '2026-04-16 10:06:45', '2026-04-16 10:06:45'),
(4, 'BRG-004', '20109047', '8992907996178', NULL, 'SARI ROTI TAWAR MILKY SOFTS', 1, 1, 12000.00, 15000.00, 26, 10, 'pcs', '', NULL, '2026-04-16 10:06:45', '2026-07-01 09:08:42'),
(5, 'BRG-005', '10000771', '711844150034', 'ALLFEST38022', 'ABC SQUASH LECI 450ML', 2, 6, 14000.00, 18500.00, 43, 12, 'btl', NULL, 'https://www.klikindomaret.com/search?keyword=10000771', '2026-04-16 10:06:45', '2026-07-01 08:40:27'),
(6, 'BRG-006', '20046841', '8997025060022', NULL, 'BIG COLA BOTOL 3.1L edit', 6, 2, 10000.00, 13500.00, 50, 8, 'btl', '', NULL, '2026-04-16 10:06:45', '2026-07-01 20:19:01'),
(8, 'BRG-008', '10000107', '8997225200037', 'CLB06U03942', 'GREEN SANDS ORIGINAL 330ML', 6, 2, 7000.00, 9500.00, 35, 10, 'kaleng', NULL, 'https://www.klikindomaret.com/search?keyword=10000107', '2026-04-16 10:06:45', '2026-04-16 10:06:45'),
(9, 'BRG-009', '20068089', '8997225200013', 'CLB06U03942', 'GREEN SANDS LEMON GRAPE 250', 6, 2, 6500.00, 9000.00, 18, 10, 'btl', NULL, 'https://www.klikindomaret.com/search?keyword=20068089', '2026-04-16 10:06:45', '2026-07-03 19:11:44'),
(10, 'BRG-010', '10005600', '8993296301116', 'BFD06DX02467', 'KUNCI BIRU TEPUNG TAPIOKA 1KG', 3, 3, 9500.00, 12000.00, 47, 15, 'kg', NULL, 'https://www.klikindomaret.com/search?keyword=10005600', '2026-04-16 10:06:45', '2026-04-16 10:06:45'),
(11, 'BRG-011', '10005599', '8993296201119', NULL, 'SEGITIGA BIRU TEPUNG 1KG', 3, 3, 9500.00, 13000.00, 45, 15, 'kg', '', NULL, '2026-04-16 10:06:45', '2026-07-01 09:09:00'),
(12, 'BRG-012', '20025365', '8993417227714', 'BKC2DX34074', 'SLEEK BABY DETERJEN 450ML', 4, 4, 22000.00, 28000.00, 8, 6, 'btl', NULL, 'https://www.klikindomaret.com/search?keyword=20025365', '2026-04-16 10:06:45', '2026-07-01 11:08:37'),
(13, 'BRG-013', '20121414', '8998866104982', 'BKC2DX34074', 'KODOMO BABY POWDER MILD 300G', 4, 4, 18000.00, 24000.00, 11, 5, 'pcs', NULL, 'https://www.klikindomaret.com/search?keyword=20121414', '2026-04-16 10:06:45', '2026-06-30 09:50:19'),
(14, 'BRG-014', '20097104', '8998866201988', 'BRE02U02368', 'NEO COFFEE MACCHIATO 6+3X20G', 5, 5, 18000.00, 24000.00, 20, 8, 'box', NULL, 'https://www.klikindomaret.com/search?keyword=20097104', '2026-04-16 10:06:45', '2026-04-16 10:06:45'),
(15, 'BRG-015', '20109015', '8998866202022', 'BRE02U02368', 'NEO COFFEE TIRAMISU 6+3X20G', 5, 5, 18000.00, 24000.00, 18, 8, 'box', NULL, 'https://www.klikindomaret.com/search?keyword=20109015', '2026-04-16 10:06:45', '2026-05-07 10:07:04'),
(16, 'BRG-016', '20095606', '8995163400380', 'ALLFEST143304', 'SUNCO KACANG TANAH KUPAS 1KG', 10, 4, 22000.00, 28000.00, 27, 10, 'kg', NULL, 'https://www.klikindomaret.com/search?keyword=20095606', '2026-04-16 10:06:45', '2026-04-29 09:29:15'),
(17, 'BRG-017', '20061582', '8993365150010', 'AMW01U02426', 'MADU TJ JAYA BEE JERUK 100G', 11, 9, 38000.00, 48000.00, 22, 6, 'btl', NULL, 'https://www.klikindomaret.com/search?keyword=20061582', '2026-04-16 10:06:45', '2026-04-28 11:35:10'),
(18, 'BRG-018', '20122949', '8992858518917', 'AMW01U02426', 'CEREBROFORT SUPER GOLD ORG 100', 11, 5, 28000.00, 35000.00, 15, 5, 'box', NULL, 'https://www.klikindomaret.com/search?keyword=20122949', '2026-04-16 10:06:45', '2026-04-16 10:06:45'),
(19, 'BRG-019', '20130785', '8999168211606', 'BWSHM104821', 'JUARA ROKOK RASA JAMBU 12S', 8, 7, 15000.00, 18000.00, 38, 15, 'bks', NULL, 'https://www.klikindomaret.com/search?keyword=20130785', '2026-04-16 10:06:45', '2026-06-29 16:06:47'),
(20, 'BRG-020', '20095302', '8997168212135', 'BWSHM104821', 'JUARA ROKOK RASA TEH 12S', 8, 7, 15000.00, 18000.00, 23, 15, 'bks', NULL, 'https://www.klikindomaret.com/search?keyword=20095302', '2026-04-16 10:06:45', '2026-06-29 16:06:47'),
(21, 'BRG-021', '20031411', '8999321031411', 'CLEAN01U', 'RINSO ANTI NODA DETERJEN 900G', 7, 10, 16000.00, 22000.00, 12, 5, 'pcs', NULL, 'https://www.klikindomaret.com/search?keyword=20031411', '2026-04-16 10:06:45', '2026-05-07 10:07:04'),
(22, 'BRG-022', '20052288', '8993411052288', 'CLEAN02W', 'WIPOL PEMBERSIH LANTAI 780ML', 7, 11, 16000.00, 22000.00, 22, 8, 'btl', NULL, 'https://www.klikindomaret.com/search?keyword=20052288', '2026-04-16 10:06:45', '2026-04-16 10:06:45'),
(23, 'BRG-023', '10002233', '8999999002233', 'CARE01U', 'CLEAR MEN SAMPO 160ML', 12, 10, 14000.00, 19500.00, 20, 8, 'btl', NULL, 'https://www.klikindomaret.com/search?keyword=10002233', '2026-04-16 10:06:45', '2026-07-01 11:58:44'),
(24, 'BRG-024', '10002244', '8999999002244', 'CARE02U', 'DOVE BODY WASH 900ML', 12, 10, 35000.00, 45000.00, 20, 6, 'btl', NULL, 'https://www.klikindomaret.com/search?keyword=10002244', '2026-04-16 10:06:45', '2026-04-16 10:06:46'),
(25, 'BRG-025', '10003301', '8886007001305', 'DRINK01S', 'TEH BOTOL SOSRO 450ML', 2, 8, 4500.00, 6500.00, 57, 20, 'btl', NULL, 'https://www.klikindomaret.com/search?keyword=10003301', '2026-04-16 10:06:45', '2026-04-16 10:06:46'),
(26, 'BRG-026', '10003302', '8886007003309', 'DRINK02S', 'JOY TEH MELATI 350ML', 2, 8, 3500.00, 5000.00, 40, 15, 'btl', NULL, 'https://www.klikindomaret.com/search?keyword=10003302', '2026-04-16 10:06:45', '2026-07-01 11:09:47'),
(27, 'BRG-027', '20041001', '8990099041001', 'NOODLE01I', 'INDOMIE GORENG 85G', 10, 3, 2800.00, 3800.00, 59, 30, 'pcs', NULL, 'https://www.klikindomaret.com/search?keyword=20041001', '2026-04-16 10:06:45', '2026-07-01 20:24:29'),
(28, 'BRG-028', '20041002', '8990099041002', 'NOODLE02I', 'INDOMIE REBUS SOTO 75G', 10, 3, 2800.00, 3800.00, 80, 30, 'pcs', NULL, 'https://www.klikindomaret.com/search?keyword=20041002', '2026-04-16 10:06:45', '2026-04-16 10:06:46'),
(29, 'BRG-029', '10009901', '8999999099012', 'CARE03U', 'PEPSODENT PASTA GIGI 190G', 12, 10, 13000.00, 18000.00, 35, 10, 'pcs', NULL, 'https://www.klikindomaret.com/search?keyword=10009901', '2026-04-16 10:06:45', '2026-04-16 10:06:46'),
(30, 'BRG-030', '10009902', '8998901099020', 'DRINK03I', 'POCARI SWEAT 500ML', 9, 3, 7000.00, 10000.00, 33, 8, 'btl', NULL, 'https://www.klikindomaret.com/search?keyword=10009902', '2026-04-16 10:06:45', '2026-06-10 20:50:23'),
(33, 'BRG-0031', '10000001', '0000009999999', NULL, 'Good Day', 14, 9, 5000.00, 6500.00, 1, 5, 'pcs', '', NULL, '2026-07-01 20:20:33', '2026-07-03 15:27:58');

-- --------------------------------------------------------

--
-- Table structure for table `customer`
--

CREATE TABLE `customer` (
  `id` int(11) NOT NULL,
  `kode_customer` varchar(20) DEFAULT NULL,
  `nama_customer` varchar(150) NOT NULL,
  `telepon` varchar(25) DEFAULT NULL,
  `email` varchar(100) DEFAULT NULL,
  `alamat` text DEFAULT NULL,
  `poin` int(11) DEFAULT 0,
  `created_at` datetime DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `customer`
--

INSERT INTO `customer` (`id`, `kode_customer`, `nama_customer`, `telepon`, `email`, `alamat`, `poin`, `created_at`) VALUES
(1, 'CST-000', 'Umum / Walk-in', '-', NULL, 'Pembelian langsung tanpa data customer', 0, '2026-04-16 10:06:45'),
(2, 'CST-001', 'Rina Kusuma Dewi', '0812-3456-7890', 'rina@gmail.com', 'Jl. Melati No.5, Cipete, Jakarta Selatan', 250, '2026-04-16 10:06:45'),
(3, 'CST-002', 'Hendra Wijaya', '0878-9012-3456', 'hendra@yahoo.com', 'Jl. Kenanga No.12, Depok', 180, '2026-04-16 10:06:45'),
(4, 'CST-003', 'Susi Susanti', '0856-7890-1234', 'susi@email.com', 'Jl. Mawar Raya No.3, Bogor', 420, '2026-04-16 10:06:45'),
(5, 'CST-004', 'H. Darto Wahyono', '0813-2345-6789', NULL, 'Pasar Minggu, Jakarta Selatan', 90, '2026-04-16 10:06:45'),
(6, 'CST-005', 'Warung Sembako Bu Yanti', '0821-9876-5432', NULL, 'Jl. Raya Ciputat No.88, Tangerang Selatan', 670, '2026-04-16 10:06:45'),
(7, 'CST-006', 'Toko Berkah Jaya', '0877-1234-5678', 'berkah@tokoberkah.com', 'Jl. Pahlawan No.22, Bekasi Barat', 1200, '2026-04-16 10:06:45'),
(8, 'CST-007', 'Ibu Hartini', '0812-9876-1234', NULL, 'Komp. Permata Hijau Blok D-3, Jakarta', 55, '2026-04-16 10:06:45'),
(9, 'CST-008', 'budi', '0210210212', 'budi@mail', '', 10, '2026-04-28 14:30:03'),
(10, 'CST-011', 'joni', '021', '-', '-', 0, '2026-06-10 20:53:36'),
(12, 'CST-009', 'heti', '0221021', 'heti@mail.com', '', 0, '2026-07-01 20:18:16');

-- --------------------------------------------------------

--
-- Table structure for table `kategori`
--

CREATE TABLE `kategori` (
  `id` int(11) NOT NULL,
  `nama_kategori` varchar(100) NOT NULL,
  `deskripsi` text DEFAULT NULL,
  `created_at` datetime DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `kategori`
--

INSERT INTO `kategori` (`id`, `nama_kategori`, `deskripsi`, `created_at`) VALUES
(1, 'Roti & Kue', 'Roti tawar, kue, snack bakery, pastry', '2026-04-16 10:06:44'),
(2, 'Minuman', 'Minuman segar, jus, teh, kopi, susu kemasan', '2026-04-16 10:06:44'),
(3, 'Bumbu & Tepung', 'Tepung terigu, bumbu masak, rempah, saus', '2026-04-16 10:06:44'),
(4, 'Perawatan Bayi', 'Deterjen bayi, bedak, minyak telon, susu formula', '2026-04-16 10:06:44'),
(5, 'Kopi & Cokelat', 'Kopi sachet, cokelat minum, sereal, oat', '2026-04-16 10:06:44'),
(6, 'Minuman Berkarbonasi', 'Soda, cola, minuman ringan kaleng/botol', '2026-04-16 10:06:44'),
(7, 'Kebersihan Rumah', 'Sabun cuci, deterjen, pembersih lantai, pewangi', '2026-04-16 10:06:44'),
(8, 'Rokok', 'Rokok berbagai merek dan jenis', '2026-04-16 10:06:44'),
(9, 'Minuman Isotonik', 'Minuman elektrolit, sports drink, isotonic', '2026-04-16 10:06:44'),
(10, 'Makanan Kering', 'Kacang, kerupuk, snack, mi instan, kondimen', '2026-04-16 10:06:44'),
(11, 'Madu & Suplemen', 'Madu asli, vitamin, suplemen herbal, jamu', '2026-04-16 10:06:44'),
(12, 'Perawatan Diri', 'Sampo, sabun mandi, pasta gigi, deodoran', '2026-04-16 10:06:44'),
(13, 'Mainan Anak', 'Mainan anak dan alat tulis', '2026-05-04 08:58:14'),
(14, 'beverage', 'ini adalah produk minuman', '2026-06-10 20:52:54');

-- --------------------------------------------------------

--
-- Table structure for table `pegawai`
--

CREATE TABLE `pegawai` (
  `id` int(11) NOT NULL,
  `nik` varchar(20) DEFAULT NULL,
  `nama` varchar(150) NOT NULL,
  `jabatan` varchar(100) DEFAULT NULL,
  `telepon` varchar(25) DEFAULT NULL,
  `email` varchar(100) DEFAULT NULL,
  `alamat` text DEFAULT NULL,
  `tgl_masuk` date DEFAULT NULL,
  `status` enum('AKTIF','CUTI','RESIGN') DEFAULT 'AKTIF',
  `created_at` datetime DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `pegawai`
--

INSERT INTO `pegawai` (`id`, `nik`, `nama`, `jabatan`, `telepon`, `email`, `alamat`, `tgl_masuk`, `status`, `created_at`) VALUES
(1, 'NIK-001', 'Budi Santoso', 'Kasir', '0812-3456-7890', 'budi@srms.com', 'Jl. Melati No.3, Pancoran, Jakarta', '2022-03-01', 'AKTIF', '2026-04-16 10:06:45'),
(2, 'NIK-002', 'Siti Rahayu', 'Kasir', '0856-1234-5678', 'siti@srms.com', 'Jl. Anggrek No.7, Lenteng Agung, Depok', '2022-05-15', 'AKTIF', '2026-04-16 10:06:45'),
(3, 'NIK-003', 'Dede Supriadi', 'Staff Gudang', '0821-9876-5432', 'dede@srms.com', 'Jl. Dahlia Blok C-12, Bekasi Timur', '2021-06-10', 'AKTIF', '2026-04-16 10:06:45'),
(4, 'NIK-004', 'Rini Mulyani', 'Supervisor', '0877-4567-8901', 'rini@srms.com', 'Jl. Flamboyan No.5, Cilandak, Jakarta', '2020-01-10', 'AKTIF', '2026-04-16 10:06:45'),
(5, 'NIK-005', 'Ahmad Supriadi', 'Administrator', '0813-2345-6789', 'admin@srms.com', 'Jl. Orchid Residence No.2, Jakarta Sel.', '2019-08-20', 'AKTIF', '2026-04-16 10:06:45'),
(6, 'NIK-006', 'Yusuf Prasetyo', 'Kasir', '0812-1111-2222', 'yusuf@srms.com', 'Jl. Kemuning No.9, Beji, Depok', '2023-09-01', 'CUTI', '2026-04-16 10:06:45'),
(7, 'NIK-007', 'Eko Subagjo', 'Kasir', '0811-2233-4455', '', '', '2026-01-01', 'AKTIF', '2026-07-01 11:14:13');

-- --------------------------------------------------------

--
-- Table structure for table `riwayat_stok`
--

CREATE TABLE `riwayat_stok` (
  `id` int(11) NOT NULL,
  `barang_id` int(11) NOT NULL,
  `user_id` int(11) NOT NULL,
  `stok_sebelum` int(11) NOT NULL,
  `stok_sesudah` int(11) NOT NULL,
  `selisih` int(11) NOT NULL,
  `alasan` varchar(255) NOT NULL,
  `tanggal` datetime NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `riwayat_stok`
--

INSERT INTO `riwayat_stok` (`id`, `barang_id`, `user_id`, `stok_sebelum`, `stok_sesudah`, `selisih`, `alasan`, `tanggal`) VALUES
(1, 33, 1, 0, 1, 1, 'Tukar barang', '2026-07-03 15:27:58');

-- --------------------------------------------------------

--
-- Table structure for table `supplier`
--

CREATE TABLE `supplier` (
  `id` int(11) NOT NULL,
  `kode_supplier` varchar(20) DEFAULT NULL,
  `nama_supplier` varchar(150) NOT NULL,
  `alamat` text DEFAULT NULL,
  `telepon` varchar(25) DEFAULT NULL,
  `email` varchar(100) DEFAULT NULL,
  `contact_person` varchar(100) DEFAULT NULL,
  `aktif` tinyint(1) DEFAULT 1,
  `created_at` datetime DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `supplier`
--

INSERT INTO `supplier` (`id`, `kode_supplier`, `nama_supplier`, `alamat`, `telepon`, `email`, `contact_person`, `aktif`, `created_at`) VALUES
(1, 'SUP-001', 'PT. Nippon Indosari Corpindo (Sari Roti)', 'Jl. Industri Raya No.1, Cikarang, Bekasi', '021-8390-6999', 'order@sariroti.com', 'Rina Dewi', 1, '2026-04-16 10:06:44'),
(2, 'SUP-002', 'PT. Coca-Cola Europacific Partners Indonesia', 'Jl. Sultan Iskandar Muda No.43, Jakarta Selatan', '021-7884-6800', 'trade@ccep.com', 'Hendra W', 1, '2026-04-16 10:06:44'),
(3, 'SUP-003', 'PT. Indofood Sukses Makmur / Bogasari', 'Jl. Jend. Sudirman Kav.76-78, Jakarta', '021-5795-8822', 'order@bogasari.com', 'Agus S', 1, '2026-04-16 10:06:44'),
(4, 'SUP-004', 'PT. Kino Indonesia', 'Jl. Jalur Sutera Barat No.9, Alam Sutera, Tangerang', '021-5890-2525', 'order@kino.co.id', 'Dewi K', 1, '2026-04-16 10:06:44'),
(5, 'SUP-005', 'PT. Mayora Indah (Neo Coffee)', 'Jl. Tomang Raya No.21-23, Jakarta Barat', '021-5655-3833', 'order@mayora.co.id', 'Budi M', 1, '2026-04-16 10:06:44'),
(6, 'SUP-006', 'PT. ABC President Indonesia', 'Jl. Jembatan Tiga No.1, Pluit, Jakarta Utara', '021-6670-0600', 'order@abcpresident.com', 'Edi P', 1, '2026-04-16 10:06:44'),
(7, 'SUP-007', 'PT. Juara Rokok Indonesia', 'Jl. Magelang Km.12, Sleman, Yogyakarta', '0274-895-123', 'order@juararokok.co.id', 'Wahyu A', 1, '2026-04-16 10:06:44'),
(8, 'SUP-008', 'PT. Sinar Sosro', 'Jl. Raya Sultan Agung Km.28, Bekasi', '021-8834-4555', 'order@sosro.com', 'Tuti S', 1, '2026-04-16 10:06:44'),
(9, 'SUP-009', 'CV. Lembah Hijau Multifarm (Madu TJ)', 'Jl. Solo Km.8, Berbah, Sleman, Yogyakarta', '0274-882-112', 'order@madutj.com', 'Jarwanto', 1, '2026-04-16 10:06:44'),
(10, 'SUP-010', 'PT. Unilever Indonesia', 'Jl. BSD Boulevard Barat Blok B-7, Serpong, Tangerang', '021-2995-1000', 'order@unilever.co.id', 'Maya R', 1, '2026-04-16 10:06:44'),
(11, 'SUP-011', 'PT. Wings Surya', 'Jl. Raya Krikilan No.434, Driyorejo, Gresik', '031-7508-111', 'order@wingscorp.com', 'Slamet W', 1, '2026-04-16 10:06:44'),
(12, 'SUP-012', 'Tambah Supplier', 'Jalan Tambah', '021123321', 'tambahs@sample.com', 'tambah eko', 1, '2026-06-23 17:57:35'),
(13, 'SUP-013', 'zayyan', 'jalan raya Ganceng', '021123321456', 'zayyan@mail.com', '081122334455', 1, '2026-07-01 20:22:37');

-- --------------------------------------------------------

--
-- Table structure for table `transaksi`
--

CREATE TABLE `transaksi` (
  `id` int(11) NOT NULL,
  `no_transaksi` varchar(30) NOT NULL,
  `tipe` enum('PENJUALAN','PEMBELIAN') NOT NULL,
  `user_id` int(11) DEFAULT NULL,
  `customer_id` int(11) DEFAULT 1,
  `supplier_id` int(11) DEFAULT NULL,
  `tanggal` datetime DEFAULT current_timestamp(),
  `total_harga` decimal(15,2) DEFAULT 0.00,
  `diskon` decimal(15,2) DEFAULT 0.00,
  `pajak` decimal(15,2) DEFAULT 0.00,
  `grand_total` decimal(15,2) DEFAULT 0.00,
  `bayar` decimal(15,2) DEFAULT 0.00,
  `kembalian` decimal(15,2) DEFAULT 0.00,
  `metode` enum('TUNAI','KARTU','TRANSFER') DEFAULT 'TUNAI',
  `status` enum('SELESAI','BATAL','PENDING') DEFAULT 'SELESAI',
  `catatan` text DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `transaksi`
--

INSERT INTO `transaksi` (`id`, `no_transaksi`, `tipe`, `user_id`, `customer_id`, `supplier_id`, `tanggal`, `total_harga`, `diskon`, `pajak`, `grand_total`, `bayar`, `kembalian`, `metode`, `status`, `catatan`) VALUES
(1, 'TRX-20250401-0001', 'PENJUALAN', 2, 2, NULL, '2025-04-01 09:12:00', 31500.00, 0.00, 0.00, 31500.00, 50000.00, 18500.00, 'TUNAI', 'SELESAI', NULL),
(2, 'TRX-20250401-0002', 'PENJUALAN', 2, 1, NULL, '2025-04-01 10:45:00', 55000.00, 0.00, 0.00, 55000.00, 55000.00, 0.00, 'KARTU', 'SELESAI', NULL),
(3, 'TRX-20250401-0003', 'PENJUALAN', 3, 3, NULL, '2025-04-01 13:20:00', 96000.00, 6000.00, 0.00, 90000.00, 90000.00, 0.00, 'TRANSFER', 'SELESAI', NULL),
(4, 'TRX-20250402-0001', 'PENJUALAN', 2, 4, NULL, '2025-04-02 09:30:00', 72000.00, 0.00, 0.00, 72000.00, 100000.00, 28000.00, 'TUNAI', 'SELESAI', NULL),
(5, 'TRX-20250402-0002', 'PENJUALAN', 3, 5, NULL, '2025-04-02 11:15:00', 186000.00, 10000.00, 0.00, 176000.00, 200000.00, 24000.00, 'TUNAI', 'SELESAI', NULL),
(6, 'TRX-20250403-0001', 'PENJUALAN', 2, 1, NULL, '2025-04-03 08:55:00', 45500.00, 0.00, 0.00, 45500.00, 50000.00, 4500.00, 'TUNAI', 'SELESAI', NULL),
(7, 'TRX-20250403-0002', 'PENJUALAN', 2, 6, NULL, '2025-04-03 14:30:00', 380000.00, 20000.00, 0.00, 360000.00, 360000.00, 0.00, 'TRANSFER', 'SELESAI', NULL),
(8, 'TRX-20250404-0001', 'PENJUALAN', 3, 7, NULL, '2025-04-04 10:00:00', 264000.00, 0.00, 0.00, 264000.00, 264000.00, 0.00, 'KARTU', 'SELESAI', NULL),
(9, 'TRX-20250404-0002', 'PENJUALAN', 2, 8, NULL, '2025-04-04 15:45:00', 57500.00, 0.00, 0.00, 57500.00, 60000.00, 2500.00, 'TUNAI', 'SELESAI', NULL),
(10, 'TRX-20250405-0001', 'PENJUALAN', 3, 2, NULL, '2025-04-05 09:20:00', 83000.00, 3000.00, 0.00, 80000.00, 80000.00, 0.00, 'TRANSFER', 'SELESAI', NULL),
(11, 'PBL-20250401-0001', 'PEMBELIAN', 4, 1, 1, '2025-04-01 07:30:00', 190000.00, 0.00, 0.00, 190000.00, 190000.00, 0.00, 'TRANSFER', 'SELESAI', NULL),
(12, 'PBL-20250401-0002', 'PEMBELIAN', 4, 1, 10, '2025-04-01 08:00:00', 320000.00, 0.00, 0.00, 320000.00, 320000.00, 0.00, 'TRANSFER', 'SELESAI', NULL),
(13, 'PBL-20250403-0001', 'PEMBELIAN', 4, 1, 3, '2025-04-03 07:15:00', 570000.00, 0.00, 0.00, 570000.00, 570000.00, 0.00, 'TRANSFER', 'SELESAI', NULL),
(14, 'PBL-20250404-0001', 'PEMBELIAN', 4, 1, 7, '2025-04-04 06:45:00', 450000.00, 0.00, 0.00, 450000.00, 450000.00, 0.00, 'TUNAI', 'SELESAI', NULL),
(15, 'PBL-20250405-0001', 'PEMBELIAN', 4, 1, 2, '2025-04-05 07:00:00', 280000.00, 0.00, 0.00, 280000.00, 280000.00, 0.00, 'TRANSFER', 'SELESAI', NULL),
(19, 'PBL-20260428-0001', 'PEMBELIAN', 1, 1, 2, '2026-04-28 11:35:10', 86000.00, 0.00, 0.00, 86000.00, 86000.00, 0.00, NULL, 'SELESAI', NULL),
(20, 'TRX-20260428-0001', 'PENJUALAN', 1, 1, NULL, '2026-04-28 11:41:31', 3800.00, 0.00, 0.00, 3800.00, 10000.00, 6200.00, 'TUNAI', 'SELESAI', NULL),
(21, 'TRX-20260429-0001', 'PENJUALAN', 1, 1, NULL, '2026-04-29 09:29:15', 28000.00, 0.00, 0.00, 28000.00, 30000.00, 2000.00, 'TUNAI', 'SELESAI', NULL),
(22, 'PO-20260507-0001', 'PEMBELIAN', 1, 1, NULL, '2026-05-07 09:33:59', 68000.00, 0.00, 0.00, 68000.00, 0.00, 0.00, 'TRANSFER', 'SELESAI', 'Auto-generated dari Analitik — 2 produk stok rendah'),
(23, 'PO-20260507-0002', 'PEMBELIAN', 1, 1, NULL, '2026-05-07 09:38:29', 68000.00, 0.00, 0.00, 68000.00, 0.00, 0.00, 'TRANSFER', 'BATAL', 'Auto-generated dari Analitik — 2 produk stok rendah'),
(24, 'PO-20260507-0003', 'PEMBELIAN', 1, 1, NULL, '2026-05-07 10:06:40', 68000.00, 0.00, 0.00, 68000.00, 0.00, 0.00, 'TRANSFER', 'SELESAI', 'Auto-generated dari Analitik — 2 produk stok rendah'),
(25, 'TRX-20260622-0001', 'PENJUALAN', 1, 1, NULL, '2026-06-22 15:37:43', 18500.00, 0.00, 0.00, 18500.00, 20000.00, 1500.00, 'TUNAI', 'SELESAI', ''),
(26, 'TRX-20260623-0001', 'PENJUALAN', 1, 1, NULL, '2026-06-23 17:54:47', 92500.00, 0.00, 0.00, 92500.00, 100000.00, 7500.00, 'TUNAI', 'SELESAI', ''),
(27, 'PBL-20260623-0001', 'PEMBELIAN', 1, 1, NULL, '2026-06-23 17:56:33', 150000.00, 0.00, 0.00, 150000.00, 0.00, 0.00, 'TUNAI', 'SELESAI', ''),
(28, 'TRX-20260625-0001', 'PENJUALAN', 1, 9, NULL, '2026-06-25 15:27:29', 18500.00, 0.00, 0.00, 18500.00, 20000.00, 1500.00, 'TUNAI', 'SELESAI', NULL),
(29, 'TRX-20260629-0001', 'PENJUALAN', 1, 5, NULL, '2026-06-29 16:06:47', 360000.00, 10000.00, 0.00, 350000.00, 400000.00, 50000.00, 'TUNAI', 'SELESAI', 'member'),
(30, 'TRX-20260630-0001', 'PENJUALAN', 1, 1, NULL, '2026-06-30 09:50:19', 24000.00, 0.00, 0.00, 24000.00, 24000.00, 0.00, 'KARTU', 'SELESAI', ''),
(31, 'TRX-20260630-0002', 'PENJUALAN', 1, 1, NULL, '2026-06-30 20:46:44', 304000.00, 0.00, 0.00, 304000.00, 304000.00, 0.00, 'TRANSFER', 'SELESAI', ''),
(32, 'PBL-20260701-0001', 'PEMBELIAN', 1, 1, NULL, '2026-07-01 08:40:27', 140000.00, 0.00, 0.00, 140000.00, 140000.00, 0.00, 'TRANSFER', 'SELESAI', ''),
(33, 'TRX-20260701-0001', 'PENJUALAN', 1, 1, NULL, '2026-07-01 11:08:37', 280000.00, 0.00, 0.00, 280000.00, 300000.00, 20000.00, 'TUNAI', 'SELESAI', ''),
(34, 'TRX-20260701-0002', 'PENJUALAN', 1, 1, NULL, '2026-07-01 11:58:44', 175500.00, 0.00, 0.00, 175500.00, 200000.00, 24500.00, 'TUNAI', 'SELESAI', ''),
(35, 'PBL-20260701-0002', 'PEMBELIAN', 1, 1, NULL, '2026-07-01 11:59:54', 100000.00, 0.00, 0.00, 100000.00, 100000.00, 0.00, 'TRANSFER', 'SELESAI', ''),
(36, 'PBL-20260701-0003', 'PEMBELIAN', 1, 1, 3, '2026-07-01 20:24:29', 112000.00, 0.00, 0.00, 112000.00, 112000.00, 0.00, 'TRANSFER', 'SELESAI', ''),
(37, 'TRX-20260703-0001', 'PENJUALAN', 1, 1, NULL, '2026-07-03 19:11:44', 90000.00, 0.00, 0.00, 90000.00, 100000.00, 10000.00, 'KARTU', 'SELESAI', '');

-- --------------------------------------------------------

--
-- Table structure for table `transaksi_detail`
--

CREATE TABLE `transaksi_detail` (
  `id` int(11) NOT NULL,
  `transaksi_id` int(11) NOT NULL,
  `barang_id` int(11) DEFAULT NULL,
  `qty` int(11) DEFAULT 1,
  `harga_satuan` decimal(15,2) DEFAULT 0.00,
  `diskon` decimal(15,2) DEFAULT 0.00,
  `subtotal` decimal(15,2) DEFAULT 0.00
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `transaksi_detail`
--

INSERT INTO `transaksi_detail` (`id`, `transaksi_id`, `barang_id`, `qty`, `harga_satuan`, `diskon`, `subtotal`) VALUES
(1, 1, 1, 2, 7500.00, 0.00, 15000.00),
(2, 1, 5, 1, 18500.00, 0.00, 18500.00),
(3, 2, 19, 2, 18000.00, 0.00, 36000.00),
(4, 2, 6, 2, 13500.00, 0.00, 27000.00),
(5, 3, 27, 5, 3800.00, 0.00, 19000.00),
(6, 3, 28, 5, 3800.00, 0.00, 19000.00),
(7, 3, 25, 3, 6500.00, 0.00, 19500.00),
(8, 3, 22, 2, 22000.00, 0.00, 44000.00),
(9, 4, 10, 3, 12000.00, 0.00, 36000.00),
(10, 4, 26, 6, 5000.00, 0.00, 30000.00),
(11, 4, 3, 1, 15500.00, 0.00, 15500.00),
(12, 5, 27, 20, 3800.00, 0.00, 76000.00),
(13, 5, 28, 20, 3800.00, 0.00, 76000.00),
(14, 5, 19, 4, 18000.00, 0.00, 72000.00),
(15, 6, 23, 1, 19500.00, 0.00, 19500.00),
(16, 6, 29, 1, 18000.00, 0.00, 18000.00),
(17, 6, 4, 1, 15500.00, 0.00, 15500.00),
(18, 7, 27, 30, 3800.00, 0.00, 114000.00),
(19, 7, 28, 30, 3800.00, 0.00, 114000.00),
(20, 7, 25, 10, 6500.00, 0.00, 65000.00),
(21, 7, 26, 15, 5000.00, 0.00, 75000.00),
(22, 8, 14, 4, 24000.00, 0.00, 96000.00),
(23, 8, 15, 4, 24000.00, 0.00, 96000.00),
(24, 8, 30, 4, 10000.00, 0.00, 40000.00),
(25, 8, 2, 2, 7500.00, 0.00, 15000.00),
(26, 8, 29, 1, 18000.00, 0.00, 18000.00),
(27, 9, 20, 2, 18000.00, 0.00, 36000.00),
(28, 9, 1, 3, 7500.00, 0.00, 22500.00),
(29, 10, 16, 2, 28000.00, 0.00, 56000.00),
(30, 10, 23, 1, 19500.00, 0.00, 19500.00),
(31, 10, 5, 2, 18500.00, 0.00, 37000.00),
(32, 11, 1, 10, 5500.00, 0.00, 55000.00),
(33, 11, 2, 10, 5500.00, 0.00, 55000.00),
(34, 11, 3, 5, 12000.00, 0.00, 60000.00),
(35, 11, 4, 5, 12000.00, 0.00, 60000.00),
(36, 12, 21, 10, 16000.00, 0.00, 160000.00),
(37, 12, 23, 5, 14000.00, 0.00, 70000.00),
(38, 12, 24, 2, 35000.00, 0.00, 70000.00),
(39, 12, 29, 5, 13000.00, 0.00, 65000.00),
(40, 13, 10, 20, 9500.00, 0.00, 190000.00),
(41, 13, 11, 20, 9500.00, 0.00, 190000.00),
(42, 13, 27, 50, 2800.00, 0.00, 140000.00),
(43, 13, 28, 50, 2800.00, 0.00, 140000.00),
(44, 14, 19, 15, 15000.00, 0.00, 225000.00),
(45, 14, 20, 15, 15000.00, 0.00, 225000.00),
(46, 15, 6, 14, 10000.00, 0.00, 140000.00),
(47, 15, 8, 20, 7000.00, 0.00, 140000.00),
(48, 19, 17, 2, 38000.00, 0.00, 76000.00),
(49, 19, 6, 1, 10000.00, 0.00, 10000.00),
(50, 20, 27, 1, 3800.00, 0.00, 3800.00),
(51, 21, 16, 1, 28000.00, 0.00, 28000.00),
(52, 22, 21, 2, 16000.00, 0.00, 32000.00),
(53, 22, 15, 2, 18000.00, 0.00, 36000.00),
(54, 23, 21, 2, 16000.00, 0.00, 32000.00),
(55, 23, 15, 2, 18000.00, 0.00, 36000.00),
(56, 24, 21, 2, 16000.00, 0.00, 32000.00),
(57, 24, 15, 2, 18000.00, 0.00, 36000.00),
(58, 25, 5, 1, 18500.00, 0.00, 18500.00),
(59, 26, 5, 5, 18500.00, 0.00, 92500.00),
(60, 27, 19, 10, 15000.00, 0.00, 150000.00),
(61, 28, 5, 1, 18500.00, 0.00, 18500.00),
(62, 29, 19, 10, 18000.00, 0.00, 180000.00),
(63, 29, 20, 10, 18000.00, 0.00, 180000.00),
(64, 30, 13, 1, 24000.00, 0.00, 24000.00),
(65, 31, 27, 80, 3800.00, 0.00, 304000.00),
(66, 32, 5, 10, 14000.00, 0.00, 140000.00),
(67, 33, 12, 10, 28000.00, 0.00, 280000.00),
(68, 34, 23, 9, 19500.00, 0.00, 175500.00),
(69, 35, 6, 10, 10000.00, 0.00, 100000.00),
(70, 36, 27, 40, 2800.00, 0.00, 112000.00),
(71, 37, 9, 10, 9000.00, 0.00, 90000.00);

-- --------------------------------------------------------

--
-- Table structure for table `users`
--

CREATE TABLE `users` (
  `id` int(11) NOT NULL,
  `username` varchar(50) NOT NULL,
  `password` varchar(255) NOT NULL COMMENT 'SHA-256',
  `nama_lengkap` varchar(100) NOT NULL,
  `email` varchar(100) DEFAULT NULL,
  `role` enum('ADMIN','KASIR','STAFF_GUDANG','SUPERVISOR') DEFAULT 'KASIR',
  `aktif` tinyint(1) DEFAULT 1,
  `created_at` datetime DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `users`
--

INSERT INTO `users` (`id`, `username`, `password`, `nama_lengkap`, `email`, `role`, `aktif`, `created_at`) VALUES
(1, 'admin', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'Ahmad Supriadi', 'admin@srms.com', 'ADMIN', 1, '2026-04-16 10:06:44'),
(2, 'kasir1', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'Budi Santoso', 'budi@srms.com', 'KASIR', 1, '2026-04-16 10:06:44'),
(3, 'kasir2', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'Siti Rahayu', 'siti@srms.com', 'KASIR', 1, '2026-04-16 10:06:44'),
(4, 'gudang1', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'Dede Supriadi', 'dede@srms.com', 'STAFF_GUDANG', 1, '2026-04-16 10:06:44'),
(5, 'supervisor', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'Rini Mulyani', 'rini@srms.com', 'SUPERVISOR', 1, '2026-04-16 10:06:44'),
(6, 'kasir3', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'Yusuf Prasetyo', 'yusuf@srms.com', 'KASIR', 0, '2026-04-16 10:06:44'),
(7, 'eko1', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'eko aryanto', 'eko@mail.com', 'SUPERVISOR', 1, '2026-06-23 18:16:49'),
(8, 'febi1', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'febi', 'febi@mail.com', 'KASIR', 1, '2026-07-01 20:10:48');

-- --------------------------------------------------------

--
-- Stand-in structure for view `v_barang_terlaris`
-- (See below for the actual view)
--
CREATE TABLE `v_barang_terlaris` (
`kode_barang` varchar(30)
,`nama_barang` varchar(200)
,`nama_kategori` varchar(100)
,`total_qty` decimal(32,0)
,`total_omzet` decimal(37,2)
);

-- --------------------------------------------------------

--
-- Stand-in structure for view `v_laporan_pembelian`
-- (See below for the actual view)
--
CREATE TABLE `v_laporan_pembelian` (
`no_transaksi` varchar(30)
,`tanggal` datetime
,`petugas` varchar(100)
,`supplier` varchar(150)
,`jumlah_item` bigint(21)
,`grand_total` decimal(15,2)
,`status` enum('SELESAI','BATAL','PENDING')
);

-- --------------------------------------------------------

--
-- Stand-in structure for view `v_laporan_penjualan`
-- (See below for the actual view)
--
CREATE TABLE `v_laporan_penjualan` (
`no_transaksi` varchar(30)
,`tanggal` datetime
,`kasir` varchar(100)
,`customer` varchar(150)
,`jumlah_item` bigint(21)
,`total_harga` decimal(15,2)
,`diskon` decimal(15,2)
,`grand_total` decimal(15,2)
,`metode` enum('TUNAI','KARTU','TRANSFER')
,`status` enum('SELESAI','BATAL','PENDING')
);

-- --------------------------------------------------------

--
-- Stand-in structure for view `v_stok_rendah`
-- (See below for the actual view)
--
CREATE TABLE `v_stok_rendah` (
`id` int(11)
,`kode_barang` varchar(30)
,`plu` varchar(20)
,`nama_barang` varchar(200)
,`nama_kategori` varchar(100)
,`stok` int(11)
,`stok_minimum` int(11)
,`kekurangan` bigint(12)
,`satuan` varchar(20)
,`image_url` varchar(500)
);

-- --------------------------------------------------------

--
-- Structure for view `v_barang_terlaris`
--
DROP TABLE IF EXISTS `v_barang_terlaris`;

CREATE ALGORITHM=UNDEFINED DEFINER=`root`@`localhost` SQL SECURITY DEFINER VIEW `v_barang_terlaris`  AS SELECT `b`.`kode_barang` AS `kode_barang`, `b`.`nama_barang` AS `nama_barang`, `k`.`nama_kategori` AS `nama_kategori`, sum(`td`.`qty`) AS `total_qty`, sum(`td`.`subtotal`) AS `total_omzet` FROM (((`transaksi_detail` `td` join `barang` `b` on(`td`.`barang_id` = `b`.`id`)) join `kategori` `k` on(`b`.`kategori_id` = `k`.`id`)) join `transaksi` `t` on(`td`.`transaksi_id` = `t`.`id`)) WHERE `t`.`tipe` = 'PENJUALAN' AND `t`.`status` = 'SELESAI' GROUP BY `b`.`id` ORDER BY sum(`td`.`qty`) DESC ;

-- --------------------------------------------------------

--
-- Structure for view `v_laporan_pembelian`
--
DROP TABLE IF EXISTS `v_laporan_pembelian`;

CREATE ALGORITHM=UNDEFINED DEFINER=`root`@`localhost` SQL SECURITY DEFINER VIEW `v_laporan_pembelian`  AS SELECT `t`.`no_transaksi` AS `no_transaksi`, `t`.`tanggal` AS `tanggal`, `u`.`nama_lengkap` AS `petugas`, coalesce(`s`.`nama_supplier`,'—') AS `supplier`, count(`td`.`id`) AS `jumlah_item`, `t`.`grand_total` AS `grand_total`, `t`.`status` AS `status` FROM (((`transaksi` `t` left join `users` `u` on(`t`.`user_id` = `u`.`id`)) left join `supplier` `s` on(`t`.`supplier_id` = `s`.`id`)) left join `transaksi_detail` `td` on(`td`.`transaksi_id` = `t`.`id`)) WHERE `t`.`tipe` = 'PEMBELIAN' GROUP BY `t`.`id` ORDER BY `t`.`tanggal` DESC ;

-- --------------------------------------------------------

--
-- Structure for view `v_laporan_penjualan`
--
DROP TABLE IF EXISTS `v_laporan_penjualan`;

CREATE ALGORITHM=UNDEFINED DEFINER=`root`@`localhost` SQL SECURITY DEFINER VIEW `v_laporan_penjualan`  AS SELECT `t`.`no_transaksi` AS `no_transaksi`, `t`.`tanggal` AS `tanggal`, `u`.`nama_lengkap` AS `kasir`, coalesce(`c`.`nama_customer`,'Umum') AS `customer`, count(`td`.`id`) AS `jumlah_item`, `t`.`total_harga` AS `total_harga`, `t`.`diskon` AS `diskon`, `t`.`grand_total` AS `grand_total`, `t`.`metode` AS `metode`, `t`.`status` AS `status` FROM (((`transaksi` `t` left join `users` `u` on(`t`.`user_id` = `u`.`id`)) left join `customer` `c` on(`t`.`customer_id` = `c`.`id`)) left join `transaksi_detail` `td` on(`td`.`transaksi_id` = `t`.`id`)) WHERE `t`.`tipe` = 'PENJUALAN' GROUP BY `t`.`id` ORDER BY `t`.`tanggal` DESC ;

-- --------------------------------------------------------

--
-- Structure for view `v_stok_rendah`
--
DROP TABLE IF EXISTS `v_stok_rendah`;

CREATE ALGORITHM=UNDEFINED DEFINER=`root`@`localhost` SQL SECURITY DEFINER VIEW `v_stok_rendah`  AS SELECT `b`.`id` AS `id`, `b`.`kode_barang` AS `kode_barang`, `b`.`plu` AS `plu`, `b`.`nama_barang` AS `nama_barang`, `k`.`nama_kategori` AS `nama_kategori`, `b`.`stok` AS `stok`, `b`.`stok_minimum` AS `stok_minimum`, `b`.`stok_minimum`- `b`.`stok` AS `kekurangan`, `b`.`satuan` AS `satuan`, `b`.`image_url` AS `image_url` FROM (`barang` `b` left join `kategori` `k` on(`b`.`kategori_id` = `k`.`id`)) WHERE `b`.`stok` <= `b`.`stok_minimum` ORDER BY `b`.`stok_minimum`- `b`.`stok` DESC ;

--
-- Indexes for dumped tables
--

--
-- Indexes for table `barang`
--
ALTER TABLE `barang`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `kode_barang` (`kode_barang`),
  ADD KEY `kategori_id` (`kategori_id`),
  ADD KEY `supplier_id` (`supplier_id`);

--
-- Indexes for table `customer`
--
ALTER TABLE `customer`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `kode_customer` (`kode_customer`);

--
-- Indexes for table `kategori`
--
ALTER TABLE `kategori`
  ADD PRIMARY KEY (`id`);

--
-- Indexes for table `pegawai`
--
ALTER TABLE `pegawai`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `nik` (`nik`);

--
-- Indexes for table `riwayat_stok`
--
ALTER TABLE `riwayat_stok`
  ADD PRIMARY KEY (`id`),
  ADD KEY `fk_riwayat_stok_user` (`user_id`),
  ADD KEY `idx_riwayat_stok_barang` (`barang_id`,`tanggal`);

--
-- Indexes for table `supplier`
--
ALTER TABLE `supplier`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `kode_supplier` (`kode_supplier`);

--
-- Indexes for table `transaksi`
--
ALTER TABLE `transaksi`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `no_transaksi` (`no_transaksi`),
  ADD KEY `user_id` (`user_id`),
  ADD KEY `customer_id` (`customer_id`),
  ADD KEY `supplier_id` (`supplier_id`);

--
-- Indexes for table `transaksi_detail`
--
ALTER TABLE `transaksi_detail`
  ADD PRIMARY KEY (`id`),
  ADD KEY `transaksi_id` (`transaksi_id`),
  ADD KEY `barang_id` (`barang_id`);

--
-- Indexes for table `users`
--
ALTER TABLE `users`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `username` (`username`);

--
-- AUTO_INCREMENT for dumped tables
--

--
-- AUTO_INCREMENT for table `barang`
--
ALTER TABLE `barang`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=34;

--
-- AUTO_INCREMENT for table `customer`
--
ALTER TABLE `customer`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=13;

--
-- AUTO_INCREMENT for table `kategori`
--
ALTER TABLE `kategori`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=15;

--
-- AUTO_INCREMENT for table `pegawai`
--
ALTER TABLE `pegawai`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=8;

--
-- AUTO_INCREMENT for table `riwayat_stok`
--
ALTER TABLE `riwayat_stok`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT for table `supplier`
--
ALTER TABLE `supplier`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=14;

--
-- AUTO_INCREMENT for table `transaksi`
--
ALTER TABLE `transaksi`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=38;

--
-- AUTO_INCREMENT for table `transaksi_detail`
--
ALTER TABLE `transaksi_detail`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=72;

--
-- AUTO_INCREMENT for table `users`
--
ALTER TABLE `users`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=9;

--
-- Constraints for dumped tables
--

--
-- Constraints for table `barang`
--
ALTER TABLE `barang`
  ADD CONSTRAINT `barang_ibfk_1` FOREIGN KEY (`kategori_id`) REFERENCES `kategori` (`id`) ON DELETE SET NULL,
  ADD CONSTRAINT `barang_ibfk_2` FOREIGN KEY (`supplier_id`) REFERENCES `supplier` (`id`) ON DELETE SET NULL;

--
-- Constraints for table `riwayat_stok`
--
ALTER TABLE `riwayat_stok`
  ADD CONSTRAINT `fk_riwayat_stok_barang` FOREIGN KEY (`barang_id`) REFERENCES `barang` (`id`) ON DELETE CASCADE,
  ADD CONSTRAINT `fk_riwayat_stok_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`);

--
-- Constraints for table `transaksi`
--
ALTER TABLE `transaksi`
  ADD CONSTRAINT `transaksi_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE SET NULL,
  ADD CONSTRAINT `transaksi_ibfk_2` FOREIGN KEY (`customer_id`) REFERENCES `customer` (`id`) ON DELETE SET NULL,
  ADD CONSTRAINT `transaksi_ibfk_3` FOREIGN KEY (`supplier_id`) REFERENCES `supplier` (`id`) ON DELETE SET NULL;

--
-- Constraints for table `transaksi_detail`
--
ALTER TABLE `transaksi_detail`
  ADD CONSTRAINT `transaksi_detail_ibfk_1` FOREIGN KEY (`transaksi_id`) REFERENCES `transaksi` (`id`) ON DELETE CASCADE,
  ADD CONSTRAINT `transaksi_detail_ibfk_2` FOREIGN KEY (`barang_id`) REFERENCES `barang` (`id`) ON DELETE SET NULL;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
