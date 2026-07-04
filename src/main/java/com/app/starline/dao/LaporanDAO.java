package com.app.starline.dao;

import com.app.starline.config.DBConnection;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO untuk query laporan — membaca dari views:
 *   v_laporan_penjualan, v_laporan_pembelian, v_barang_terlaris, v_stok_rendah
 *
 * Semua method mengembalikan Object[][] siap pakai sebagai data DefaultTableModel.
 *
 * PERBAIKAN:
 *   1. Filter tanggal (dari/sampai) sekarang pakai parameter "?" (PreparedStatement
 *      sungguhan), bukan string concat — menutup celah SQL Injection.
 *   2. SUM(...) di query ringkasan dibungkus COALESCE(...,0) supaya tidak
 *      menghasilkan NULL saat tidak ada baris yang cocok (mis. database/periode
 *      masih kosong). Nilai NULL inilah yang sebelumnya menyebabkan
 *      NullPointerException saat CurrencyUtil.format() dipanggil di LaporanForm,
 *      yang berujung pada tab "Laporan" gagal dimuat (notif merah di Dashboard).
 *   3. Helper nz() ditambahkan sebagai lapisan pengaman kedua di sisi Java,
 *      jika suatu saat kolom BigDecimal lain (mis. "diskon" per baris) bernilai NULL.
 */
public class LaporanDAO {

    /** Jaga-jaga: jangan pernah kembalikan BigDecimal null ke pemanggil. */
    private static BigDecimal nz(BigDecimal v) {
        return v != null ? v : BigDecimal.ZERO;
    }

    // ====================================================================
    //  Laporan Penjualan  (v_laporan_penjualan)
    // ====================================================================

    /**
     * Ambil data penjualan dengan filter tanggal opsional.
     * @param dari  "yyyy-MM-dd" atau null (tidak ada batas bawah)
     * @param sampai "yyyy-MM-dd" atau null (tidak ada batas atas)
     */
    public static List<Object[]> getPenjualan(String dari, String sampai) {
        List<Object[]> rows = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
            "SELECT no_transaksi, DATE_FORMAT(tanggal,'%d/%m/%Y %H:%i') AS tanggal, " +
            "kasir, customer, jumlah_item, total_harga, diskon, grand_total, metode, status " +
            "FROM v_laporan_penjualan WHERE 1=1");
        if (dari   != null) sql.append(" AND DATE(tanggal) >= ?");
        if (sampai != null) sql.append(" AND DATE(tanggal) <= ?");
        sql.append(" ORDER BY tanggal DESC");

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            int idx = 1;
            if (dari   != null) ps.setString(idx++, dari);
            if (sampai != null) ps.setString(idx++, sampai);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(new Object[]{
                        rs.getString("no_transaksi"),
                        rs.getString("tanggal"),
                        rs.getString("kasir"),
                        rs.getString("customer"),
                        rs.getInt("jumlah_item"),
                        nz(rs.getBigDecimal("total_harga")),
                        nz(rs.getBigDecimal("diskon")),
                        nz(rs.getBigDecimal("grand_total")),
                        rs.getString("metode"),
                        rs.getString("status")
                    });
                }
            }
        } catch (SQLException e) {
            System.err.println("[LaporanDAO.getPenjualan] " + e.getMessage());
        }
        return rows;
    }

    /** Hitung ringkasan total dari hasil query penjualan. */
    public static Object[] getRingkasanPenjualan(String dari, String sampai) {
        StringBuilder sql = new StringBuilder(
            "SELECT COUNT(*) as jml_trx, " +
            "COALESCE(SUM(grand_total), 0) as total_pendapatan, " +
            "COALESCE(SUM(diskon), 0) as total_diskon, " +
            "COALESCE(SUM(jumlah_item), 0) as total_item " +
            "FROM v_laporan_penjualan WHERE 1=1");
        if (dari   != null) sql.append(" AND DATE(tanggal) >= ?");
        if (sampai != null) sql.append(" AND DATE(tanggal) <= ?");

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            int idx = 1;
            if (dari   != null) ps.setString(idx++, dari);
            if (sampai != null) ps.setString(idx++, sampai);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Object[]{
                        rs.getInt("jml_trx"),
                        nz(rs.getBigDecimal("total_pendapatan")),
                        nz(rs.getBigDecimal("total_diskon")),
                        rs.getLong("total_item")
                    };
                }
            }
        } catch (SQLException e) {
            System.err.println("[LaporanDAO.getRingkasanPenjualan] " + e.getMessage());
        }
        return new Object[]{0, BigDecimal.ZERO, BigDecimal.ZERO, 0L};
    }

    // ====================================================================
    //  Laporan Pembelian  (v_laporan_pembelian)
    // ====================================================================

    public static List<Object[]> getPembelian(String dari, String sampai) {
        List<Object[]> rows = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
            "SELECT no_transaksi, DATE_FORMAT(tanggal,'%d/%m/%Y %H:%i') AS tanggal, " +
            "petugas, supplier, jumlah_item, grand_total, status " +
            "FROM v_laporan_pembelian WHERE 1=1");
        if (dari   != null) sql.append(" AND DATE(tanggal) >= ?");
        if (sampai != null) sql.append(" AND DATE(tanggal) <= ?");
        sql.append(" ORDER BY tanggal DESC");

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            int idx = 1;
            if (dari   != null) ps.setString(idx++, dari);
            if (sampai != null) ps.setString(idx++, sampai);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(new Object[]{
                        rs.getString("no_transaksi"),
                        rs.getString("tanggal"),
                        rs.getString("petugas"),
                        rs.getString("supplier"),
                        rs.getInt("jumlah_item"),
                        nz(rs.getBigDecimal("grand_total")),
                        rs.getString("status")
                    });
                }
            }
        } catch (SQLException e) {
            System.err.println("[LaporanDAO.getPembelian] " + e.getMessage());
        }
        return rows;
    }

    public static Object[] getRingkasanPembelian(String dari, String sampai) {
        StringBuilder sql = new StringBuilder(
            "SELECT COUNT(*) as jml_trx, COALESCE(SUM(grand_total), 0) as total_pengeluaran " +
            "FROM v_laporan_pembelian WHERE 1=1");
        if (dari   != null) sql.append(" AND DATE(tanggal) >= ?");
        if (sampai != null) sql.append(" AND DATE(tanggal) <= ?");

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            int idx = 1;
            if (dari   != null) ps.setString(idx++, dari);
            if (sampai != null) ps.setString(idx++, sampai);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Object[]{
                        rs.getInt("jml_trx"),
                        nz(rs.getBigDecimal("total_pengeluaran"))
                    };
                }
            }
        } catch (SQLException e) {
            System.err.println("[LaporanDAO.getRingkasanPembelian] " + e.getMessage());
        }
        return new Object[]{0, BigDecimal.ZERO};
    }

    // ====================================================================
    //  Barang Terlaris  (v_barang_terlaris)
    // ====================================================================

    /** Ambil N barang terlaris. limit=0 → semua. */
    public static List<Object[]> getBarangTerlaris(int limit) {
        List<Object[]> rows = new ArrayList<>();
        String sql = "SELECT kode_barang, nama_barang, nama_kategori, " +
                     "total_qty, total_omzet FROM v_barang_terlaris" +
                     (limit > 0 ? " LIMIT ?" : "");
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (limit > 0) ps.setInt(1, limit);

            try (ResultSet rs = ps.executeQuery()) {
                int no = 1;
                while (rs.next()) {
                    rows.add(new Object[]{
                        no++,
                        rs.getString("kode_barang"),
                        rs.getString("nama_barang"),
                        rs.getString("nama_kategori"),
                        rs.getLong("total_qty"),
                        nz(rs.getBigDecimal("total_omzet"))
                    });
                }
            }
        } catch (SQLException e) {
            System.err.println("[LaporanDAO.getBarangTerlaris] " + e.getMessage());
        }
        return rows;
    }

    // ====================================================================
    //  Stok Rendah  (v_stok_rendah)
    // ====================================================================

    public static List<Object[]> getStokRendah() {
        List<Object[]> rows = new ArrayList<>();
        String sql = "SELECT kode_barang, nama_barang, nama_kategori, " +
                     "stok, stok_minimum, kekurangan, satuan FROM v_stok_rendah";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                rows.add(new Object[]{
                    rs.getString("kode_barang"),
                    rs.getString("nama_barang"),
                    rs.getString("nama_kategori"),
                    rs.getInt("stok"),
                    rs.getInt("stok_minimum"),
                    rs.getInt("kekurangan"),
                    rs.getString("satuan")
                });
            }
        } catch (SQLException e) {
            System.err.println("[LaporanDAO.getStokRendah] " + e.getMessage());
        }
        return rows;
    }

    private LaporanDAO() {}
}
