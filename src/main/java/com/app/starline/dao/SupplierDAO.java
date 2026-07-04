package com.app.starline.dao;

import com.app.starline.config.DBConnection;
import com.app.starline.model.Supplier;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO untuk tabel `supplier`.
 *
 * Method tersedia:
 *   getAll()          → semua supplier (aktif & nonaktif), urut nama
 *   getAllAktif()      → hanya aktif=1, untuk combo box
 *   getById(id)        → Supplier atau null
 *   insert(supplier)    → true jika berhasil
 *   update(supplier)    → true jika berhasil
 *   delete(id)           → true jika berhasil (gagal jika masih ada transaksi)
 *   isUsedByTransaksi(id) → true jika ada transaksi pembelian dengan supplier ini
 *   isKodeExists(kode, excludeId) → cek duplikasi kode
 *   generateKodeSupplier()        → auto SUP-001 dst
 */
public class SupplierDAO {

    public static List<Supplier> getAll() {
        List<Supplier> list = new ArrayList<>();
        String sql = "SELECT id, kode_supplier, nama_supplier, alamat, telepon, " +
                     "email, contact_person, aktif FROM supplier ORDER BY nama_supplier ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) {
            System.err.println("[SupplierDAO.getAll] " + e.getMessage());
        }
        return list;
    }

    public static List<Supplier> getAllAktif() {
        List<Supplier> list = new ArrayList<>();
        String sql = "SELECT id, kode_supplier, nama_supplier, alamat, telepon, " +
                     "email, contact_person, aktif FROM supplier WHERE aktif = 1 ORDER BY nama_supplier ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) {
            System.err.println("[SupplierDAO.getAllAktif] " + e.getMessage());
        }
        return list;
    }

    public static Supplier getById(int id) {
        String sql = "SELECT id, kode_supplier, nama_supplier, alamat, telepon, " +
                     "email, contact_person, aktif FROM supplier WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        } catch (SQLException e) {
            System.err.println("[SupplierDAO.getById] " + e.getMessage());
        }
        return null;
    }

    /** Cari supplier berdasarkan nama, kode, telepon, email, atau contact person (untuk live search). */
    public static List<Supplier> search(String keyword) {
        List<Supplier> list = new ArrayList<>();
        String sql = "SELECT id, kode_supplier, nama_supplier, alamat, telepon, " +
                     "email, contact_person, aktif FROM supplier " +
                     "WHERE nama_supplier LIKE ? OR kode_supplier LIKE ? " +
                     "OR telepon LIKE ? OR email LIKE ? OR contact_person LIKE ? " +
                     "ORDER BY nama_supplier ASC";
        String like = "%" + keyword.trim() + "%";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, like);
            ps.setString(2, like);
            ps.setString(3, like);
            ps.setString(4, like);
            ps.setString(5, like);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        } catch (SQLException e) {
            System.err.println("[SupplierDAO.search] " + e.getMessage());
        }
        return list;
    }

    public static boolean insert(Supplier s) {
        String sql = "INSERT INTO supplier (kode_supplier, nama_supplier, alamat, " +
                     "telepon, email, contact_person, aktif) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            bind(ps, s);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[SupplierDAO.insert] " + e.getMessage());
            return false;
        }
    }

    public static boolean update(Supplier s) {
        String sql = "UPDATE supplier SET kode_supplier=?, nama_supplier=?, alamat=?, " +
                     "telepon=?, email=?, contact_person=?, aktif=? WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            bind(ps, s);
            ps.setInt(8, s.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[SupplierDAO.update] " + e.getMessage());
            return false;
        }
    }

    public static boolean delete(int id) {
        String sql = "DELETE FROM supplier WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[SupplierDAO.delete] " + e.getMessage());
            return false;
        }
    }

    public static boolean isUsedByTransaksi(int id) {
        String sql = "SELECT COUNT(*) FROM transaksi WHERE supplier_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("[SupplierDAO.isUsedByTransaksi] " + e.getMessage());
        }
        return false;
    }

    public static boolean isKodeExists(String kode, int excludeId) {
        String sql = "SELECT COUNT(*) FROM supplier WHERE kode_supplier = ? AND id != ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kode.trim());
            ps.setInt(2, excludeId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("[SupplierDAO.isKodeExists] " + e.getMessage());
        }
        return false;
    }

    public static String generateKodeSupplier() {
        String sql = "SELECT kode_supplier FROM supplier WHERE kode_supplier LIKE 'SUP-%' " +
                     "ORDER BY id DESC LIMIT 1";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                String last = rs.getString(1);
                int num = Integer.parseInt(last.substring(4));
                return String.format("SUP-%03d", num + 1);
            }
        } catch (SQLException | NumberFormatException e) {
            System.err.println("[SupplierDAO.generateKodeSupplier] " + e.getMessage());
        }
        return "SUP-001";
    }

    private static void bind(PreparedStatement ps, Supplier s) throws SQLException {
        ps.setString(1, s.getKodeSupplier());
        ps.setString(2, s.getNamaSupplier());
        ps.setString(3, s.getAlamat());
        ps.setString(4, s.getTelepon());
        ps.setString(5, s.getEmail());
        ps.setString(6, s.getContactPerson());
        ps.setBoolean(7, s.isAktif());
    }

    private static Supplier map(ResultSet rs) throws SQLException {
        Supplier s = new Supplier();
        s.setId(rs.getInt("id"));
        s.setKodeSupplier(rs.getString("kode_supplier"));
        s.setNamaSupplier(rs.getString("nama_supplier"));
        s.setAlamat(rs.getString("alamat"));
        s.setTelepon(rs.getString("telepon"));
        s.setEmail(rs.getString("email"));
        s.setContactPerson(rs.getString("contact_person"));
        s.setAktif(rs.getBoolean("aktif"));
        return s;
    }

    private SupplierDAO() {}
}
