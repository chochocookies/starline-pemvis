package com.app.starline.dao;

import com.app.starline.config.DBConnection;
import com.app.starline.model.User;
import com.app.starline.utils.HashUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO untuk tabel `users`.
 * Method: getAll, getById, insert (hash pw), update, delete,
 *         isUsernameExists, resetPassword, toggleAktif
 */
public class UserDAO {

    public static List<User> getAll() {
        List<User> list = new ArrayList<>();
        String sql = "SELECT id, username, nama_lengkap, email, role, aktif FROM users ORDER BY nama_lengkap";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) { System.err.println("[UserDAO.getAll] " + e.getMessage()); }
        return list;
    }

    /** Cari user berdasarkan username, nama lengkap, email, atau role (untuk live search). Password TIDAK ikut dicari/ditampilkan. */
    public static List<User> search(String keyword) {
        List<User> list = new ArrayList<>();
        String sql = "SELECT id, username, nama_lengkap, email, role, aktif FROM users " +
                     "WHERE username LIKE ? OR nama_lengkap LIKE ? OR email LIKE ? OR role LIKE ? " +
                     "ORDER BY nama_lengkap";
        String like = "%" + keyword.trim() + "%";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, like); ps.setString(2, like); ps.setString(3, like); ps.setString(4, like);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        } catch (SQLException e) { System.err.println("[UserDAO.search] " + e.getMessage()); }
        return list;
    }

    public static User getById(int id) {
        String sql = "SELECT id, username, nama_lengkap, email, role, aktif FROM users WHERE id=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) { if (rs.next()) return map(rs); }
        } catch (SQLException e) { System.err.println("[UserDAO.getById] " + e.getMessage()); }
        return null;
    }

    /** Insert user baru — password langsung di-hash SHA-256. */
    public static boolean insert(User u, String plainPassword) {
        String sql = "INSERT INTO users (username,password,nama_lengkap,email,role,aktif) VALUES (?,?,?,?,?,?)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, u.getUsername());
            ps.setString(2, HashUtil.sha256(plainPassword));
            ps.setString(3, u.getNamaLengkap());
            ps.setString(4, u.getEmail());
            ps.setString(5, u.getRole());
            ps.setBoolean(6, u.isAktif());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { System.err.println("[UserDAO.insert] " + e.getMessage()); return false; }
    }

    /** Update user tanpa ubah password. */
    public static boolean update(User u) {
        String sql = "UPDATE users SET username=?,nama_lengkap=?,email=?,role=?,aktif=? WHERE id=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, u.getUsername());
            ps.setString(2, u.getNamaLengkap());
            ps.setString(3, u.getEmail());
            ps.setString(4, u.getRole());
            ps.setBoolean(5, u.isAktif());
            ps.setInt(6, u.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { System.err.println("[UserDAO.update] " + e.getMessage()); return false; }
    }

    /** Reset password user ke nilai baru (di-hash). */
    public static boolean resetPassword(int id, String plainPassword) {
        String sql = "UPDATE users SET password=? WHERE id=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, HashUtil.sha256(plainPassword));
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { System.err.println("[UserDAO.resetPassword] " + e.getMessage()); return false; }
    }

    public static boolean delete(int id) {
        String sql = "DELETE FROM users WHERE id=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id); return ps.executeUpdate() > 0;
        } catch (SQLException e) { System.err.println("[UserDAO.delete] " + e.getMessage()); return false; }
    }

    public static boolean isUsernameExists(String username, int excludeId) {
        String sql = "SELECT COUNT(*) FROM users WHERE username=? AND id!=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username); ps.setInt(2, excludeId);
            try (ResultSet rs = ps.executeQuery()) { if (rs.next()) return rs.getInt(1) > 0; }
        } catch (SQLException e) { System.err.println("[UserDAO.isUsernameExists] " + e.getMessage()); }
        return false;
    }

    private static User map(ResultSet rs) throws SQLException {
        User u = new User();
        u.setId(rs.getInt("id"));
        u.setUsername(rs.getString("username"));
        u.setNamaLengkap(rs.getString("nama_lengkap"));
        u.setEmail(rs.getString("email"));
        u.setRole(rs.getString("role"));
        u.setAktif(rs.getBoolean("aktif"));
        return u;
    }

    // ====================================================================
    //  Method yang dipakai LoginController & RegisterController (Phase 1)
    // ====================================================================

    /**
     * Login: cek username + password (SHA-256) dan aktif=1.
     * @return Object[] {id, username, nama_lengkap, email, role} atau null jika gagal.
     */
    public static Object[] login(String username, String plainPassword) {
        String sql = "SELECT id, username, nama_lengkap, email, role " +
                     "FROM users WHERE username=? AND password=? AND aktif=1";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, HashUtil.sha256(plainPassword));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return new Object[]{
                    rs.getInt("id"), rs.getString("username"),
                    rs.getString("nama_lengkap"), rs.getString("email"), rs.getString("role")
                };
            }
        } catch (SQLException e) { System.err.println("[UserDAO.login] " + e.getMessage()); }
        return null;
    }

    /** Cek apakah username sudah ada (untuk RegisterController). */
    public static boolean usernameExists(String username) {
        return isUsernameExists(username, -1);
    }

    /** Register user baru (dipanggil dari RegisterController). */
    public static boolean register(String username, String plainPassword,
                                    String namaLengkap, String email, String role) {
        User u = new User();
        u.setUsername(username);
        u.setNamaLengkap(namaLengkap);
        u.setEmail(email);
        u.setRole(role);
        u.setAktif(true);
        return insert(u, plainPassword);
    }

    private UserDAO() {}
}
