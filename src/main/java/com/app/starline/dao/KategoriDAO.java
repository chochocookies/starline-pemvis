package com.app.starline.dao;

import com.app.starline.config.DBConnection;
import com.app.starline.model.Kategori;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO untuk tabel `kategori`.
 *
 * Method tersedia:
 *   getAll()                 → List<Kategori> semua kategori, urut nama
 *   getById(id)               → Kategori atau null
 *   insert(nama, deskripsi)   → true jika berhasil
 *   update(id, nama, deskripsi) → true jika berhasil
 *   delete(id)                 → true jika berhasil (gagal jika masih dipakai barang)
 *   isUsedByBarang(id)         → true jika kategori masih dipakai di tabel barang
 *   countBarangByKategori(id)  → jumlah barang yang memakai kategori ini
 */
public class KategoriDAO {

    public static List<Kategori> getAll() {
        List<Kategori> list = new ArrayList<>();
        String sql = "SELECT id, nama_kategori, deskripsi FROM kategori ORDER BY nama_kategori ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(map(rs));
            }
        } catch (SQLException e) {
            System.err.println("[KategoriDAO.getAll] " + e.getMessage());
        }
        return list;
    }

    /** Cari kategori berdasarkan nama atau deskripsi (untuk live search). */
    public static List<Kategori> search(String keyword) {
        List<Kategori> list = new ArrayList<>();
        String sql = "SELECT id, nama_kategori, deskripsi FROM kategori " +
                     "WHERE nama_kategori LIKE ? OR deskripsi LIKE ? ORDER BY nama_kategori ASC";
        String like = "%" + keyword.trim() + "%";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, like);
            ps.setString(2, like);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        } catch (SQLException e) {
            System.err.println("[KategoriDAO.search] " + e.getMessage());
        }
        return list;
    }

    public static Kategori getById(int id) {
        String sql = "SELECT id, nama_kategori, deskripsi FROM kategori WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        } catch (SQLException e) {
            System.err.println("[KategoriDAO.getById] " + e.getMessage());
        }
        return null;
    }

    public static boolean insert(String namaKategori, String deskripsi) {
        String sql = "INSERT INTO kategori (nama_kategori, deskripsi) VALUES (?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, namaKategori.trim());
            ps.setString(2, (deskripsi == null || deskripsi.trim().isEmpty()) ? null : deskripsi.trim());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[KategoriDAO.insert] " + e.getMessage());
            return false;
        }
    }

    public static boolean update(int id, String namaKategori, String deskripsi) {
        String sql = "UPDATE kategori SET nama_kategori = ?, deskripsi = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, namaKategori.trim());
            ps.setString(2, (deskripsi == null || deskripsi.trim().isEmpty()) ? null : deskripsi.trim());
            ps.setInt(3, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[KategoriDAO.update] " + e.getMessage());
            return false;
        }
    }

    public static boolean delete(int id) {
        String sql = "DELETE FROM kategori WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[KategoriDAO.delete] " + e.getMessage());
            return false;
        }
    }

    /** True jika kategori ini masih dipakai oleh minimal satu barang. */
    public static boolean isUsedByBarang(int id) {
        return countBarangByKategori(id) > 0;
    }

    public static int countBarangByKategori(int id) {
        String sql = "SELECT COUNT(*) FROM barang WHERE kategori_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("[KategoriDAO.countBarangByKategori] " + e.getMessage());
        }
        return 0;
    }

    private static Kategori map(ResultSet rs) throws SQLException {
        Kategori k = new Kategori();
        k.setId(rs.getInt("id"));
        k.setNamaKategori(rs.getString("nama_kategori"));
        k.setDeskripsi(rs.getString("deskripsi"));
        return k;
    }

    private KategoriDAO() {}
}
