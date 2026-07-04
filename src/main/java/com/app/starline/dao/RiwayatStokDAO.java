package com.app.starline.dao;

import com.app.starline.config.DBConnection;
import com.app.starline.model.RiwayatStok;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO baca untuk tabel `riwayat_stok` — jejak audit penyesuaian stok manual.
 * Penulisan baris riwayat TIDAK lewat DAO ini, melainkan atomik bersama
 * update stok lewat {@link BarangDAO#updateStokDenganRiwayat}, supaya
 * update stok & catatan riwayat selalu konsisten (satu transaksi SQL).
 *
 * Method tersedia:
 *   getByBarangId(barangId) → List riwayat 1 barang, terbaru dulu
 *   getRecent(limit)        → List riwayat seluruh barang, terbaru dulu (untuk audit umum)
 *
 * @author ekoAryanto
 */
public class RiwayatStokDAO {

    private static final String BASE_SELECT =
            "SELECT r.id, r.barang_id, b.kode_barang, b.nama_barang, " +
            "r.user_id, u.nama_lengkap, r.stok_sebelum, r.stok_sesudah, r.selisih, " +
            "r.alasan, DATE_FORMAT(r.tanggal, '%d/%m/%Y %H:%i') AS tanggal " +
            "FROM riwayat_stok r " +
            "JOIN barang b ON r.barang_id = b.id " +
            "JOIN users u ON r.user_id = u.id ";

    public static List<RiwayatStok> getByBarangId(int barangId) {
        List<RiwayatStok> list = new ArrayList<>();
        String sql = BASE_SELECT + "WHERE r.barang_id = ? ORDER BY r.tanggal DESC, r.id DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, barangId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        } catch (SQLException e) {
            System.err.println("[RiwayatStokDAO.getByBarangId] " + e.getMessage());
        }
        return list;
    }

    public static List<RiwayatStok> getRecent(int limit) {
        List<RiwayatStok> list = new ArrayList<>();
        String sql = BASE_SELECT + "ORDER BY r.tanggal DESC, r.id DESC LIMIT ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        } catch (SQLException e) {
            System.err.println("[RiwayatStokDAO.getRecent] " + e.getMessage());
        }
        return list;
    }

    private static RiwayatStok map(ResultSet rs) throws SQLException {
        RiwayatStok r = new RiwayatStok();
        r.setId(rs.getInt("id"));
        r.setBarangId(rs.getInt("barang_id"));
        r.setKodeBarang(rs.getString("kode_barang"));
        r.setNamaBarang(rs.getString("nama_barang"));
        r.setUserId(rs.getInt("user_id"));
        r.setNamaUser(rs.getString("nama_lengkap"));
        r.setStokSebelum(rs.getInt("stok_sebelum"));
        r.setStokSesudah(rs.getInt("stok_sesudah"));
        r.setSelisih(rs.getInt("selisih"));
        r.setAlasan(rs.getString("alasan"));
        r.setTanggal(rs.getString("tanggal"));
        return r;
    }
}
