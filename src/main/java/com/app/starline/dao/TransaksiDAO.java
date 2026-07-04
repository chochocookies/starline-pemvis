package com.app.starline.dao;

import com.app.starline.config.DBConnection;
import com.app.starline.model.TransaksiDetail;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * DAO untuk tabel `transaksi` + `transaksi_detail`, tipe PENJUALAN & PEMBELIAN.
 *
 * Method tersedia:
 *   generateNoTransaksi() / generateNoPembelian() → format TRX-/PBL-YYYYMMDD-0001,
 *                              reset urutan tiap hari
 *   insertPenjualan(...) / insertPembelian(...)    → SQL transaction ATOMIK:
 *                              insert header + semua detail + ubah stok barang.
 *                              Semua berhasil atau semua dibatalkan (rollback) —
 *                              tidak ada kondisi setengah-jalan.
 *   getRiwayatPenjualan(limit) / getRiwayatPembelian(limit) → histori utk panel kiri
 *   getDetailPenjualan(no)     / getDetailPembelian(no)     → rincian utk dialog klik baris
 *
 * Setiap method di sini membuka koneksinya sendiri lewat DBConnection.getConnection()
 * (lihat DBConnection — setiap panggilan menghasilkan koneksi baru), lalu menutupnya
 * sendiri di blok finally. Tidak ada koneksi yang dipakai bersama antar method.
 */
public class TransaksiDAO {

    public static class HasilSimpan {
        public final boolean success;
        public final String message;
        public final String noTransaksi;
        public HasilSimpan(boolean success, String message, String noTransaksi) {
            this.success = success;
            this.message = message;
            this.noTransaksi = noTransaksi;
        }
    }

    /** Generate nomor transaksi baru, format TRX-YYYYMMDD-0001 (reset tiap hari). */
    public static String generateNoTransaksi() {
        String tanggal = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String prefix = "TRX-" + tanggal + "-";
        String sql = "SELECT no_transaksi FROM transaksi " +
                     "WHERE no_transaksi LIKE ? ORDER BY id DESC LIMIT 1";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, prefix + "%");
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String last = rs.getString(1);
                    int lastNum = Integer.parseInt(last.substring(last.length() - 4));
                    return prefix + String.format("%04d", lastNum + 1);
                }
            }
        } catch (SQLException | NumberFormatException e) {
            System.err.println("[TransaksiDAO.generateNoTransaksi] " + e.getMessage());
        }
        return prefix + "0001";
    }

    /**
     * Simpan transaksi penjualan secara atomik: insert header transaksi,
     * insert semua baris transaksi_detail, dan kurangi stok barang masing-
     * masing item. Jika ada satu saja langkah yang gagal, semua perubahan
     * di-rollback (tidak ada stok yang terlanjur berkurang tanpa transaksi
     * tercatat, atau sebaliknya).
     */
    public static HasilSimpan insertPenjualan(int userId, int customerId, List<TransaksiDetail> items,
                                               BigDecimal totalHarga, BigDecimal diskon, BigDecimal pajak,
                                               BigDecimal grandTotal, BigDecimal bayar, BigDecimal kembalian,
                                               String metode, String catatan) {
        if (items == null || items.isEmpty()) {
            return new HasilSimpan(false, "Keranjang masih kosong", null);
        }

        String noTransaksi = generateNoTransaksi();
        Connection conn;
        try {
            conn = DBConnection.getConnection();
        } catch (SQLException e) {
            return new HasilSimpan(false, "Gagal terhubung ke database: " + e.getMessage(), null);
        }

        boolean autoCommitSemula = true;
        try {
            autoCommitSemula = conn.getAutoCommit();
            conn.setAutoCommit(false);

            // 1) Insert header transaksi
            int transaksiId;
            String sqlHeader = "INSERT INTO transaksi (no_transaksi, tipe, user_id, customer_id, " +
                    "total_harga, diskon, pajak, grand_total, bayar, kembalian, metode, status, catatan) " +
                    "VALUES (?, 'PENJUALAN', ?, ?, ?, ?, ?, ?, ?, ?, ?, 'SELESAI', ?)";
            try (PreparedStatement ps = conn.prepareStatement(sqlHeader, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, noTransaksi);
                ps.setInt(2, userId);
                ps.setInt(3, customerId);
                ps.setBigDecimal(4, totalHarga);
                ps.setBigDecimal(5, diskon);
                ps.setBigDecimal(6, pajak);
                ps.setBigDecimal(7, grandTotal);
                ps.setBigDecimal(8, bayar);
                ps.setBigDecimal(9, kembalian);
                ps.setString(10, metode);
                ps.setString(11, catatan);
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (!keys.next()) throw new SQLException("Gagal mendapatkan ID transaksi baru");
                    transaksiId = keys.getInt(1);
                }
            }

            // 2) Insert semua detail + 3) potong stok barang (per item)
            String sqlDetail = "INSERT INTO transaksi_detail " +
                    "(transaksi_id, barang_id, qty, harga_satuan, diskon, subtotal) VALUES (?, ?, ?, ?, ?, ?)";
            String sqlCekStok = "SELECT stok FROM barang WHERE id = ? FOR UPDATE";
            String sqlPotongStok = "UPDATE barang SET stok = stok - ? WHERE id = ? AND stok >= ?";

            try (PreparedStatement psDetail = conn.prepareStatement(sqlDetail);
                 PreparedStatement psCek = conn.prepareStatement(sqlCekStok);
                 PreparedStatement psStok = conn.prepareStatement(sqlPotongStok)) {

                for (TransaksiDetail item : items) {
                    // Cek stok terkini di dalam transaksi (lock baris agar aman dari race condition)
                    psCek.setInt(1, item.getBarangId());
                    try (ResultSet rsCek = psCek.executeQuery()) {
                        if (!rsCek.next()) {
                            throw new SQLException("Barang \"" + item.getNamaBarang() + "\" tidak ditemukan");
                        }
                        int stokTerkini = rsCek.getInt("stok");
                        if (stokTerkini < item.getQty()) {
                            throw new SQLException("Stok \"" + item.getNamaBarang() + "\" tidak mencukupi " +
                                    "(tersedia " + stokTerkini + ", diminta " + item.getQty() + ")");
                        }
                    }

                    // Insert detail
                    psDetail.setInt(1, transaksiId);
                    psDetail.setInt(2, item.getBarangId());
                    psDetail.setInt(3, item.getQty());
                    psDetail.setBigDecimal(4, item.getHargaSatuan());
                    psDetail.setBigDecimal(5, item.getDiskon() != null ? item.getDiskon() : BigDecimal.ZERO);
                    psDetail.setBigDecimal(6, item.getSubtotal());
                    psDetail.executeUpdate();

                    // Potong stok (kondisi stok >= qty dicek ulang di WHERE sebagai pengaman tambahan)
                    psStok.setInt(1, item.getQty());
                    psStok.setInt(2, item.getBarangId());
                    psStok.setInt(3, item.getQty());
                    int rowsUpdated = psStok.executeUpdate();
                    if (rowsUpdated == 0) {
                        throw new SQLException("Gagal memotong stok \"" + item.getNamaBarang() + "\", stok mungkin berubah bersamaan");
                    }
                }
            }

            conn.commit();
            return new HasilSimpan(true, "Transaksi berhasil disimpan", noTransaksi);

        } catch (SQLException e) {
            try {
                conn.rollback();
            } catch (SQLException rollbackEx) {
                System.err.println("[TransaksiDAO.insertPenjualan] Gagal rollback: " + rollbackEx.getMessage());
            }
            System.err.println("[TransaksiDAO.insertPenjualan] " + e.getMessage());
            return new HasilSimpan(false, e.getMessage(), null);
        } finally {
            try {
                conn.setAutoCommit(autoCommitSemula);
            } catch (SQLException e) {
                System.err.println("[TransaksiDAO.insertPenjualan] Gagal restore autoCommit: " + e.getMessage());
            }
            try {
                conn.close();
            } catch (SQLException e) {
                System.err.println("[TransaksiDAO.insertPenjualan] Gagal menutup koneksi: " + e.getMessage());
            }
        }
    }

    /** Generate nomor pembelian baru, format PBL-YYYYMMDD-0001 (reset tiap hari). */
    public static String generateNoPembelian() {
        String tanggal = java.time.LocalDate.now()
                .format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd"));
        String prefix = "PBL-" + tanggal + "-";
        String sql = "SELECT no_transaksi FROM transaksi " +
                     "WHERE no_transaksi LIKE ? ORDER BY id DESC LIMIT 1";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, prefix + "%");
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String last = rs.getString(1);
                    int lastNum = Integer.parseInt(last.substring(last.length() - 4));
                    return prefix + String.format("%04d", lastNum + 1);
                }
            }
        } catch (SQLException | NumberFormatException e) {
            System.err.println("[TransaksiDAO.generateNoPembelian] " + e.getMessage());
        }
        return prefix + "0001";
    }

    /**
     * Simpan transaksi pembelian secara atomik: insert header, insert semua detail,
     * dan TAMBAH stok barang (kebalikan penjualan). All-or-nothing — rollback jika gagal.
     *
     * @param supplierId  0 jika supplier tidak dipilih (nullable di DB)
     */
    public static HasilSimpan insertPembelian(int userId, int supplierId,
                                               List<TransaksiDetail> items,
                                               BigDecimal totalHarga, BigDecimal diskon,
                                               BigDecimal pajak, BigDecimal grandTotal,
                                               BigDecimal bayar, String metode, String catatan) {
        if (items == null || items.isEmpty()) {
            return new HasilSimpan(false, "Daftar item masih kosong", null);
        }

        String noPembelian = generateNoPembelian();
        Connection conn;
        try {
            conn = DBConnection.getConnection();
        } catch (SQLException e) {
            return new HasilSimpan(false, "Gagal terhubung ke database: " + e.getMessage(), null);
        }

        boolean autoCommitSemula = true;
        try {
            autoCommitSemula = conn.getAutoCommit();
            conn.setAutoCommit(false);

            // 1) Insert header transaksi PEMBELIAN
            int transaksiId;
            String sqlHeader = "INSERT INTO transaksi (no_transaksi, tipe, user_id, supplier_id, " +
                    "total_harga, diskon, pajak, grand_total, bayar, kembalian, metode, status, catatan) " +
                    "VALUES (?, 'PEMBELIAN', ?, ?, ?, ?, ?, ?, ?, 0, ?, 'SELESAI', ?)";
            try (PreparedStatement ps = conn.prepareStatement(sqlHeader, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, noPembelian);
                ps.setInt(2, userId);
                if (supplierId > 0) ps.setInt(3, supplierId); else ps.setNull(3, Types.INTEGER);
                ps.setBigDecimal(4, totalHarga);
                ps.setBigDecimal(5, diskon);
                ps.setBigDecimal(6, pajak);
                ps.setBigDecimal(7, grandTotal);
                ps.setBigDecimal(8, bayar);
                ps.setString(9, metode);
                ps.setString(10, catatan);
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (!keys.next()) throw new SQLException("Gagal mendapatkan ID transaksi baru");
                    transaksiId = keys.getInt(1);
                }
            }

            // 2) Insert detail + 3) TAMBAH stok barang (kebalikan penjualan)
            String sqlDetail = "INSERT INTO transaksi_detail " +
                    "(transaksi_id, barang_id, qty, harga_satuan, diskon, subtotal) VALUES (?, ?, ?, ?, ?, ?)";
            String sqlTambahStok = "UPDATE barang SET stok = stok + ? WHERE id = ?";

            try (PreparedStatement psDetail = conn.prepareStatement(sqlDetail);
                 PreparedStatement psTambah = conn.prepareStatement(sqlTambahStok)) {

                for (TransaksiDetail item : items) {
                    // Insert detail
                    psDetail.setInt(1, transaksiId);
                    psDetail.setInt(2, item.getBarangId());
                    psDetail.setInt(3, item.getQty());
                    psDetail.setBigDecimal(4, item.getHargaSatuan());
                    psDetail.setBigDecimal(5, item.getDiskon() != null ? item.getDiskon() : BigDecimal.ZERO);
                    psDetail.setBigDecimal(6, item.getSubtotal());
                    psDetail.executeUpdate();

                    // Tambah stok
                    psTambah.setInt(1, item.getQty());
                    psTambah.setInt(2, item.getBarangId());
                    int rows = psTambah.executeUpdate();
                    if (rows == 0) {
                        throw new SQLException("Gagal menambah stok untuk barang id=" + item.getBarangId());
                    }
                }
            }

            conn.commit();
            return new HasilSimpan(true, "Pembelian berhasil disimpan", noPembelian);

        } catch (SQLException e) {
            try { conn.rollback(); } catch (SQLException re) {
                System.err.println("[TransaksiDAO.insertPembelian] Gagal rollback: " + re.getMessage());
            }
            System.err.println("[TransaksiDAO.insertPembelian] " + e.getMessage());
            return new HasilSimpan(false, e.getMessage(), null);
        } finally {
            try { conn.setAutoCommit(autoCommitSemula); } catch (SQLException e) {
                System.err.println("[TransaksiDAO.insertPembelian] Gagal restore autoCommit: " + e.getMessage());
            }
            try { conn.close(); } catch (SQLException e) {
                System.err.println("[TransaksiDAO.insertPembelian] Gagal menutup koneksi: " + e.getMessage());
            }
        }
    }


    // ================================================================
    //  Data model untuk panel histori PENJUALAN
    // ================================================================
    public static class RingkasanPenjualan {
        public final String noTransaksi;
        public final String tanggal;
        public final String namaCustomer;
        public final double grandTotal;
        public final String status;
        public RingkasanPenjualan(String no, String tgl, String cust, double gt, String st) {
            this.noTransaksi = no; this.tanggal = tgl;
            this.namaCustomer = cust; this.grandTotal = gt; this.status = st;
        }
    }

    public static class DetailPenjualan {
        public final String noTransaksi, tanggal, namaCustomer, metodeBayar, status;
        public final double grandTotal, bayar, kembalian;
        public final java.util.List<String[]> items; // [namaBarang, qty, harga, subtotal]
        public DetailPenjualan(String no, String tgl, String cust, String metode, String st,
                               double gt, double b, double k, java.util.List<String[]> items) {
            this.noTransaksi = no; this.tanggal = tgl; this.namaCustomer = cust;
            this.metodeBayar = metode; this.status = st;
            this.grandTotal = gt; this.bayar = b; this.kembalian = k; this.items = items;
        }
    }

    /**
     * Ambil N transaksi penjualan terakhir untuk panel histori di PenjualanForm.
     */
    public static java.util.List<RingkasanPenjualan> getRiwayatPenjualan(int limit) {
        java.util.List<RingkasanPenjualan> list = new java.util.ArrayList<>();
        String sql = "SELECT t.no_transaksi, " +
                     "DATE_FORMAT(t.tanggal, '%d-%m-%Y %H:%i') AS tgl, " +
                     "COALESCE(c.nama_customer, 'Umum') AS customer, " +
                     "t.grand_total, t.status " +
                     "FROM transaksi t " +
                     "LEFT JOIN customer c ON t.customer_id = c.id " +
                     "WHERE t.tipe = 'PENJUALAN' " +
                     "ORDER BY t.tanggal DESC LIMIT ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new RingkasanPenjualan(
                        rs.getString("no_transaksi"),
                        rs.getString("tgl"),
                        rs.getString("customer"),
                        rs.getDouble("grand_total"),
                        rs.getString("status")
                    ));
                }
            }
        } catch (SQLException e) {
            System.err.println("[TransaksiDAO.getRiwayatPenjualan] " + e.getMessage());
        }
        return list;
    }

    /**
     * Ambil detail lengkap satu transaksi penjualan — untuk dialog rincian histori.
     */
    public static DetailPenjualan getDetailPenjualan(String noTransaksi) {
        if (noTransaksi == null || noTransaksi.trim().isEmpty()) return null;
        String sqlHeader = "SELECT t.no_transaksi, " +
                           "DATE_FORMAT(t.tanggal, '%d-%m-%Y %H:%i') AS tgl, " +
                           "COALESCE(c.nama_customer, 'Umum') AS customer, " +
                           "t.metode, t.status, t.grand_total, t.bayar, t.kembalian " +
                           "FROM transaksi t " +
                           "LEFT JOIN customer c ON t.customer_id = c.id " +
                           "WHERE t.no_transaksi = ? AND t.tipe = 'PENJUALAN'";
        String sqlDetail = "SELECT b.nama_barang, td.qty, td.harga_satuan, td.subtotal " +
                           "FROM transaksi_detail td " +
                           "JOIN barang b ON td.barang_id = b.id " +
                           "JOIN transaksi t ON td.transaksi_id = t.id " +
                           "WHERE t.no_transaksi = ?";
        try (Connection conn = DBConnection.getConnection()) {
            String no, tgl, cust, metode, status;
            double gt, bayar, kemb;
            try (PreparedStatement ps = conn.prepareStatement(sqlHeader)) {
                ps.setString(1, noTransaksi);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) return null;
                    no = rs.getString("no_transaksi");
                    tgl = rs.getString("tgl");
                    cust = rs.getString("customer");
                    metode = rs.getString("metode");
                    status = rs.getString("status");
                    gt = rs.getDouble("grand_total");
                    bayar = rs.getDouble("bayar");
                    kemb = rs.getDouble("kembalian");
                }
            }
            java.util.List<String[]> items = new java.util.ArrayList<>();
            try (PreparedStatement ps = conn.prepareStatement(sqlDetail)) {
                ps.setString(1, noTransaksi);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        items.add(new String[]{
                            rs.getString("nama_barang"),
                            String.valueOf(rs.getInt("qty")),
                            String.format("Rp %,.0f", rs.getDouble("harga_satuan")),
                            String.format("Rp %,.0f", rs.getDouble("subtotal"))
                        });
                    }
                }
            }
            return new DetailPenjualan(no, tgl, cust, metode, status, gt, bayar, kemb, items);
        } catch (SQLException e) {
            System.err.println("[TransaksiDAO.getDetailPenjualan] " + e.getMessage());
            return null;
        }
    }


    // ================================================================
    //  Data model untuk panel histori PEMBELIAN
    //  (struktur identik dengan blok PENJUALAN di atas — sama persis
    //  pola/field-nya, hanya ganti customer→supplier dan tipe filternya.
    //  Ditambahkan agar PembelianForm bisa punya panel histori seperti
    //  PenjualanForm, TANPA tabel/skema baru — murni query ke tabel
    //  `transaksi` + `transaksi_detail` yang sudah ada.)
    // ================================================================
    public static class RingkasanPembelian {
        public final String noTransaksi;
        public final String tanggal;
        public final String namaSupplier;
        public final double grandTotal;
        public final String status;
        public RingkasanPembelian(String no, String tgl, String sup, double gt, String st) {
            this.noTransaksi = no; this.tanggal = tgl;
            this.namaSupplier = sup; this.grandTotal = gt; this.status = st;
        }
    }

    public static class DetailPembelian {
        public final String noTransaksi, tanggal, namaSupplier, metodeBayar, status;
        public final double grandTotal, bayar;
        public final java.util.List<String[]> items; // [namaBarang, qty, harga, subtotal]
        public DetailPembelian(String no, String tgl, String sup, String metode, String st,
                               double gt, double b, java.util.List<String[]> items) {
            this.noTransaksi = no; this.tanggal = tgl; this.namaSupplier = sup;
            this.metodeBayar = metode; this.status = st;
            this.grandTotal = gt; this.bayar = b; this.items = items;
        }
    }

    /**
     * Ambil N transaksi pembelian terakhir untuk panel histori di PembelianForm.
     * Pola query identik getRiwayatPenjualan(), beda JOIN ke supplier & filter tipe.
     */
    public static java.util.List<RingkasanPembelian> getRiwayatPembelian(int limit) {
        java.util.List<RingkasanPembelian> list = new java.util.ArrayList<>();
        String sql = "SELECT t.no_transaksi, " +
                     "DATE_FORMAT(t.tanggal, '%d-%m-%Y %H:%i') AS tgl, " +
                     "COALESCE(s.nama_supplier, '—') AS supplier, " +
                     "t.grand_total, t.status " +
                     "FROM transaksi t " +
                     "LEFT JOIN supplier s ON t.supplier_id = s.id " +
                     "WHERE t.tipe = 'PEMBELIAN' " +
                     "ORDER BY t.tanggal DESC LIMIT ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new RingkasanPembelian(
                        rs.getString("no_transaksi"),
                        rs.getString("tgl"),
                        rs.getString("supplier"),
                        rs.getDouble("grand_total"),
                        rs.getString("status")
                    ));
                }
            }
        } catch (SQLException e) {
            System.err.println("[TransaksiDAO.getRiwayatPembelian] " + e.getMessage());
        }
        return list;
    }

    /**
     * Ambil detail lengkap satu transaksi pembelian — untuk dialog rincian histori.
     * Pola query identik getDetailPenjualan(), beda JOIN ke supplier & filter tipe.
     */
    public static DetailPembelian getDetailPembelian(String noTransaksi) {
        if (noTransaksi == null || noTransaksi.trim().isEmpty()) return null;
        String sqlHeader = "SELECT t.no_transaksi, " +
                           "DATE_FORMAT(t.tanggal, '%d-%m-%Y %H:%i') AS tgl, " +
                           "COALESCE(s.nama_supplier, '—') AS supplier, " +
                           "t.metode, t.status, t.grand_total, t.bayar " +
                           "FROM transaksi t " +
                           "LEFT JOIN supplier s ON t.supplier_id = s.id " +
                           "WHERE t.no_transaksi = ? AND t.tipe = 'PEMBELIAN'";
        String sqlDetail = "SELECT b.nama_barang, td.qty, td.harga_satuan, td.subtotal " +
                           "FROM transaksi_detail td " +
                           "JOIN barang b ON td.barang_id = b.id " +
                           "JOIN transaksi t ON td.transaksi_id = t.id " +
                           "WHERE t.no_transaksi = ?";
        try (Connection conn = DBConnection.getConnection()) {
            String no, tgl, sup, metode, status;
            double gt, bayar;
            try (PreparedStatement ps = conn.prepareStatement(sqlHeader)) {
                ps.setString(1, noTransaksi);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) return null;
                    no = rs.getString("no_transaksi");
                    tgl = rs.getString("tgl");
                    sup = rs.getString("supplier");
                    metode = rs.getString("metode");
                    status = rs.getString("status");
                    gt = rs.getDouble("grand_total");
                    bayar = rs.getDouble("bayar");
                }
            }
            java.util.List<String[]> items = new java.util.ArrayList<>();
            try (PreparedStatement ps = conn.prepareStatement(sqlDetail)) {
                ps.setString(1, noTransaksi);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        items.add(new String[]{
                            rs.getString("nama_barang"),
                            String.valueOf(rs.getInt("qty")),
                            String.format("Rp %,.0f", rs.getDouble("harga_satuan")),
                            String.format("Rp %,.0f", rs.getDouble("subtotal"))
                        });
                    }
                }
            }
            return new DetailPembelian(no, tgl, sup, metode, status, gt, bayar, items);
        } catch (SQLException e) {
            System.err.println("[TransaksiDAO.getDetailPembelian] " + e.getMessage());
            return null;
        }
    }

    private TransaksiDAO() {}
}
