package com.app.starline.dao;

import com.app.starline.config.DBConnection;
import com.app.starline.model.Barang;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO untuk tabel `barang`.
 *
 * Method tersedia:
 *   getAll()                          → List semua barang + nama kategori/supplier (JOIN)
 *   search(keyword)                   → List filter nama/kode/barcode/PLU
 *   getById(id)                       → Barang atau null
 *   insert(barang)                    → true jika berhasil
 *   update(barang)                    → true jika berhasil
 *   delete(id)                        → true jika berhasil
 *   isKodeBarangExists(kode,excl)     → true jika kode sudah dipakai barang lain
 *   generateKodeBarang()              → kode baru otomatis, format BRG-0001
 *   getStokKritis()                   → barang stok <= minimum dari v_stok_rendah
 *   updateStok(id, stokBaru)          → update stok langsung (dipakai transaksi penjualan/pembelian)
 *   updateStokDenganRiwayat(...)      → update stok + catat riwayat_stok, atomik (dipakai StokForm)
 */
public class BarangDAO {

    private static final String BASE_SELECT =
            "SELECT b.id, b.kode_barang, b.plu, b.barcode, b.modis, b.nama_barang, " +
            "b.kategori_id, k.nama_kategori, b.supplier_id, s.nama_supplier, " +
            "b.harga_beli, b.harga_jual, b.stok, b.stok_minimum, b.satuan, " +
            "b.deskripsi, b.image_url " +
            "FROM barang b " +
            "LEFT JOIN kategori k ON b.kategori_id = k.id " +
            "LEFT JOIN supplier s ON b.supplier_id = s.id ";

    public static List<Barang> getAll() {
        List<Barang> list = new ArrayList<>();
        String sql = BASE_SELECT + "ORDER BY b.nama_barang ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) {
            System.err.println("[BarangDAO.getAll] " + e.getMessage());
        }
        return list;
    }

    public static List<Barang> search(String keyword) {
        List<Barang> list = new ArrayList<>();
        String sql = BASE_SELECT +
                "WHERE b.nama_barang LIKE ? OR b.kode_barang LIKE ? " +
                "OR b.plu LIKE ? OR b.barcode LIKE ? " +
                "ORDER BY b.nama_barang ASC";
        String like = "%" + keyword.trim() + "%";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, like); ps.setString(2, like);
            ps.setString(3, like); ps.setString(4, like);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        } catch (SQLException e) {
            System.err.println("[BarangDAO.search] " + e.getMessage());
        }
        return list;
    }

    public static Barang getById(int id) {
        String sql = BASE_SELECT + "WHERE b.id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        } catch (SQLException e) {
            System.err.println("[BarangDAO.getById] " + e.getMessage());
        }
        return null;
    }

    public static boolean insert(Barang b) {
        String sql = "INSERT INTO barang (kode_barang, plu, barcode, modis, nama_barang, " +
                     "kategori_id, supplier_id, harga_beli, harga_jual, stok, stok_minimum, " +
                     "satuan, deskripsi, image_url) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            bindBarang(ps, b);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[BarangDAO.insert] " + e.getMessage());
            return false;
        }
    }

    public static boolean update(Barang b) {
        String sql = "UPDATE barang SET kode_barang=?, plu=?, barcode=?, modis=?, nama_barang=?, " +
                     "kategori_id=?, supplier_id=?, harga_beli=?, harga_jual=?, stok=?, stok_minimum=?, " +
                     "satuan=?, deskripsi=?, image_url=? WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            bindBarang(ps, b);
            ps.setInt(15, b.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[BarangDAO.update] " + e.getMessage());
            return false;
        }
    }

    public static boolean delete(int id) {
        String sql = "DELETE FROM barang WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[BarangDAO.delete] " + e.getMessage());
            return false;
        }
    }

    public static boolean isKodeBarangExists(String kodeBarang, int excludeId) {
        String sql = "SELECT COUNT(*) FROM barang WHERE kode_barang = ? AND id != ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kodeBarang.trim());
            ps.setInt(2, excludeId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("[BarangDAO.isKodeBarangExists] " + e.getMessage());
        }
        return false;
    }

    public static String generateKodeBarang() {
        String sql = "SELECT kode_barang FROM barang WHERE kode_barang LIKE 'BRG-%' " +
                     "ORDER BY id DESC LIMIT 1";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                String last = rs.getString(1);
                int lastNum = Integer.parseInt(last.substring(4));
                return String.format("BRG-%04d", lastNum + 1);
            }
        } catch (SQLException | NumberFormatException e) {
            System.err.println("[BarangDAO.generateKodeBarang] " + e.getMessage());
        }
        return "BRG-0001";
    }

    public static List<Barang> getStokKritis() {
        List<Barang> list = new ArrayList<>();
        String sql = "SELECT id, kode_barang, plu, nama_barang, nama_kategori, " +
                     "stok, stok_minimum, kekurangan, satuan, image_url " +
                     "FROM v_stok_rendah";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Barang b = new Barang();
                b.setId(rs.getInt("id"));
                b.setKodeBarang(rs.getString("kode_barang"));
                b.setPlu(rs.getString("plu"));
                b.setNamaBarang(rs.getString("nama_barang"));
                b.setNamaKategori(rs.getString("nama_kategori"));
                b.setStok(rs.getInt("stok"));
                b.setStokMinimum(rs.getInt("stok_minimum"));
                b.setSatuan(rs.getString("satuan"));
                b.setImageUrl(rs.getString("image_url"));
                list.add(b);
            }
        } catch (SQLException e) {
            System.err.println("[BarangDAO.getStokKritis] " + e.getMessage());
        }
        return list;
    }

    /** Update stok langsung tanpa log (dipakai saat insert pembelian/penjualan). */
    public static boolean updateStok(int id, int stokBaru) {
        String sql = "UPDATE barang SET stok = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, stokBaru);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[BarangDAO.updateStok] " + e.getMessage());
            return false;
        }
    }

    /**
     * Update stok + catat ke `riwayat_stok` dalam SATU transaksi atomik
     * (dipakai khusus untuk penyesuaian manual dari StokForm, supaya setiap
     * perubahan stok manual selalu punya jejak audit siapa/kapan/kenapa).
     *
     * Stok "sebelum" diambil lewat SELECT ... FOR UPDATE di dalam transaksi
     * yang sama (bukan dipercaya dari parameter form) supaya nilainya selalu
     * akurat walau ada penyesuaian lain yang berjalan bersamaan.
     *
     * Pola commit/rollback/setAutoCommit mengikuti TransaksiDAO.simpanTransaksi().
     *
     * @return true jika stok berhasil diperbarui DAN riwayat berhasil dicatat
     */
    public static boolean updateStokDenganRiwayat(int barangId, int stokBaru, String alasan, int userId) {
        Connection conn = null;
        boolean autoCommitSemula = true;
        try {
            conn = DBConnection.getConnection();
            autoCommitSemula = conn.getAutoCommit();
            conn.setAutoCommit(false);

            int stokSebelum;
            String sqlCek = "SELECT stok FROM barang WHERE id = ? FOR UPDATE";
            try (PreparedStatement psCek = conn.prepareStatement(sqlCek)) {
                psCek.setInt(1, barangId);
                try (ResultSet rs = psCek.executeQuery()) {
                    if (!rs.next()) throw new SQLException("Barang id=" + barangId + " tidak ditemukan");
                    stokSebelum = rs.getInt("stok");
                }
            }

            String sqlUpdate = "UPDATE barang SET stok = ? WHERE id = ?";
            try (PreparedStatement psUpdate = conn.prepareStatement(sqlUpdate)) {
                psUpdate.setInt(1, stokBaru);
                psUpdate.setInt(2, barangId);
                if (psUpdate.executeUpdate() == 0) throw new SQLException("Gagal update stok barang id=" + barangId);
            }

            String sqlRiwayat = "INSERT INTO riwayat_stok " +
                    "(barang_id, user_id, stok_sebelum, stok_sesudah, selisih, alasan) " +
                    "VALUES (?, ?, ?, ?, ?, ?)";
            try (PreparedStatement psRiwayat = conn.prepareStatement(sqlRiwayat)) {
                psRiwayat.setInt(1, barangId);
                psRiwayat.setInt(2, userId);
                psRiwayat.setInt(3, stokSebelum);
                psRiwayat.setInt(4, stokBaru);
                psRiwayat.setInt(5, stokBaru - stokSebelum);
                psRiwayat.setString(6, alasan.trim());
                psRiwayat.executeUpdate();
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            System.err.println("[BarangDAO.updateStokDenganRiwayat] " + e.getMessage());
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ex) {
                    System.err.println("[BarangDAO.updateStokDenganRiwayat] rollback gagal: " + ex.getMessage());
                }
            }
            return false;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(autoCommitSemula);
                    conn.close();
                } catch (SQLException ex) {
                    System.err.println("[BarangDAO.updateStokDenganRiwayat] tutup koneksi gagal: " + ex.getMessage());
                }
            }
        }
    }

    private static void bindBarang(PreparedStatement ps, Barang b) throws SQLException {
        ps.setString(1, b.getKodeBarang());
        ps.setString(2, b.getPlu());
        ps.setString(3, b.getBarcode());
        ps.setString(4, b.getModis());
        ps.setString(5, b.getNamaBarang());
        if (b.getKategoriId() > 0) ps.setInt(6, b.getKategoriId()); else ps.setNull(6, Types.INTEGER);
        if (b.getSupplierId() > 0) ps.setInt(7, b.getSupplierId()); else ps.setNull(7, Types.INTEGER);
        ps.setBigDecimal(8, b.getHargaBeli() != null ? b.getHargaBeli() : BigDecimal.ZERO);
        ps.setBigDecimal(9, b.getHargaJual() != null ? b.getHargaJual() : BigDecimal.ZERO);
        ps.setInt(10, b.getStok());
        ps.setInt(11, b.getStokMinimum());
        ps.setString(12, b.getSatuan());
        ps.setString(13, b.getDeskripsi());
        ps.setString(14, b.getImageUrl());
    }

    private static Barang map(ResultSet rs) throws SQLException {
        Barang b = new Barang();
        b.setId(rs.getInt("id"));
        b.setKodeBarang(rs.getString("kode_barang"));
        b.setPlu(rs.getString("plu"));
        b.setBarcode(rs.getString("barcode"));
        b.setModis(rs.getString("modis"));
        b.setNamaBarang(rs.getString("nama_barang"));
        b.setKategoriId(rs.getInt("kategori_id"));
        b.setNamaKategori(rs.getString("nama_kategori"));
        b.setSupplierId(rs.getInt("supplier_id"));
        b.setNamaSupplier(rs.getString("nama_supplier"));
        b.setHargaBeli(rs.getBigDecimal("harga_beli"));
        b.setHargaJual(rs.getBigDecimal("harga_jual"));
        b.setStok(rs.getInt("stok"));
        b.setStokMinimum(rs.getInt("stok_minimum"));
        b.setSatuan(rs.getString("satuan"));
        b.setDeskripsi(rs.getString("deskripsi"));
        b.setImageUrl(rs.getString("image_url"));
        return b;
    }

    private BarangDAO() {}
}
