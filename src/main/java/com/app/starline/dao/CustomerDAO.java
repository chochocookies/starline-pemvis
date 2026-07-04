package com.app.starline.dao;

import com.app.starline.config.DBConnection;
import com.app.starline.model.Customer;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO untuk tabel `customer`.
 * Method: getAll, getById, insert, update, delete,
 *         isKodeExists, isUsedByTransaksi, generateKodeCustomer
 */
public class CustomerDAO {

    public static List<Customer> getAll() {
        List<Customer> list = new ArrayList<>();
        String sql = "SELECT id, kode_customer, nama_customer, telepon, email, alamat, poin " +
                     "FROM customer ORDER BY (id=1) DESC, nama_customer ASC";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) { System.err.println("[CustomerDAO.getAll] " + e.getMessage()); }
        return list;
    }

    public static Customer getById(int id) {
        String sql = "SELECT id, kode_customer, nama_customer, telepon, email, alamat, poin " +
                     "FROM customer WHERE id=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) { if (rs.next()) return map(rs); }
        } catch (SQLException e) { System.err.println("[CustomerDAO.getById] " + e.getMessage()); }
        return null;
    }

    /** Cari customer berdasarkan nama, kode, telepon, atau email (LIKE, untuk live search). */
    public static List<Customer> search(String keyword) {
        List<Customer> list = new ArrayList<>();
        String sql = "SELECT id, kode_customer, nama_customer, telepon, email, alamat, poin " +
                     "FROM customer WHERE nama_customer LIKE ? OR kode_customer LIKE ? " +
                     "OR telepon LIKE ? OR email LIKE ? " +
                     "ORDER BY (id=1) DESC, nama_customer ASC";
        String like = "%" + keyword.trim() + "%";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, like);
            ps.setString(2, like);
            ps.setString(3, like);
            ps.setString(4, like);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        } catch (SQLException e) { System.err.println("[CustomerDAO.search] " + e.getMessage()); }
        return list;
    }

    public static boolean insert(Customer cu) {
        String sql = "INSERT INTO customer (kode_customer,nama_customer,telepon,email,alamat,poin) " +
                     "VALUES (?,?,?,?,?,?)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, cu); return ps.executeUpdate() > 0;
        } catch (SQLException e) { System.err.println("[CustomerDAO.insert] " + e.getMessage()); return false; }
    }

    public static boolean update(Customer cu) {
        String sql = "UPDATE customer SET kode_customer=?,nama_customer=?,telepon=?,email=?,alamat=?,poin=? " +
                     "WHERE id=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, cu); ps.setInt(7, cu.getId()); return ps.executeUpdate() > 0;
        } catch (SQLException e) { System.err.println("[CustomerDAO.update] " + e.getMessage()); return false; }
    }

    public static boolean delete(int id) {
        String sql = "DELETE FROM customer WHERE id=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id); return ps.executeUpdate() > 0;
        } catch (SQLException e) { System.err.println("[CustomerDAO.delete] " + e.getMessage()); return false; }
    }

    public static boolean isKodeExists(String kode, int excludeId) {
        String sql = "SELECT COUNT(*) FROM customer WHERE kode_customer=? AND id!=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, kode); ps.setInt(2, excludeId);
            try (ResultSet rs = ps.executeQuery()) { if (rs.next()) return rs.getInt(1) > 0; }
        } catch (SQLException e) { System.err.println("[CustomerDAO.isKodeExists] " + e.getMessage()); }
        return false;
    }

    public static boolean isUsedByTransaksi(int id) {
        String sql = "SELECT COUNT(*) FROM transaksi WHERE customer_id=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) { if (rs.next()) return rs.getInt(1) > 0; }
        } catch (SQLException e) { System.err.println("[CustomerDAO.isUsedByTransaksi] " + e.getMessage()); }
        return false;
    }

    public static String generateKodeCustomer() {
        String sql = "SELECT kode_customer FROM customer WHERE kode_customer LIKE 'CST-%' " +
                     "ORDER BY id DESC LIMIT 1";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                String last = rs.getString(1);
                int num = Integer.parseInt(last.substring(4));
                return String.format("CST-%03d", num + 1);
            }
        } catch (SQLException | NumberFormatException e) {
            System.err.println("[CustomerDAO.generateKode] " + e.getMessage());
        }
        return "CST-001";
    }

    private static void bind(PreparedStatement ps, Customer cu) throws SQLException {
        ps.setString(1, cu.getKodeCustomer());
        ps.setString(2, cu.getNamaCustomer());
        ps.setString(3, cu.getTelepon());
        ps.setString(4, cu.getEmail());
        ps.setString(5, cu.getAlamat());
        ps.setInt(6, cu.getPoin());
    }

    private static Customer map(ResultSet rs) throws SQLException {
        Customer cu = new Customer();
        cu.setId(rs.getInt("id"));
        cu.setKodeCustomer(rs.getString("kode_customer"));
        cu.setNamaCustomer(rs.getString("nama_customer"));
        cu.setTelepon(rs.getString("telepon"));
        cu.setEmail(rs.getString("email"));
        cu.setAlamat(rs.getString("alamat"));
        cu.setPoin(rs.getInt("poin"));
        return cu;
    }

    private CustomerDAO() {}
}
