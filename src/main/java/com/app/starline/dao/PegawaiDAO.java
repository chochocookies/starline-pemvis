package com.app.starline.dao;

import com.app.starline.config.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO untuk tabel `pegawai`.
 * Method: getAll, getById, insert, update, delete,
 *         isNikExists, generateNik
 *
 * Menggunakan Object[] (bukan POJO) untuk kesederhanaan
 * karena tidak ada model Pegawai yang perlu dipakai di form lain.
 * Kolom: [0]id [1]nik [2]nama [3]jabatan [4]telepon [5]email
 *        [6]alamat [7]tgl_masuk [8]status
 */
public class PegawaiDAO {

    public static List<Object[]> getAll() {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT id,nik,nama,jabatan,telepon,email,alamat,tgl_masuk,status " +
                     "FROM pegawai ORDER BY nama";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Object[]{
                    rs.getInt("id"), rs.getString("nik"), rs.getString("nama"),
                    rs.getString("jabatan"), rs.getString("telepon"), rs.getString("email"),
                    rs.getString("alamat"), rs.getString("tgl_masuk"), rs.getString("status")
                });
            }
        } catch (SQLException e) { System.err.println("[PegawaiDAO.getAll] " + e.getMessage()); }
        return list;
    }

    /** Cari pegawai berdasarkan nik, nama, jabatan, atau telepon (untuk live search). */
    public static List<Object[]> search(String keyword) {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT id,nik,nama,jabatan,telepon,email,alamat,tgl_masuk,status " +
                     "FROM pegawai WHERE nik LIKE ? OR nama LIKE ? OR jabatan LIKE ? OR telepon LIKE ? " +
                     "ORDER BY nama";
        String like = "%" + keyword.trim() + "%";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, like); ps.setString(2, like); ps.setString(3, like); ps.setString(4, like);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Object[]{
                        rs.getInt("id"), rs.getString("nik"), rs.getString("nama"),
                        rs.getString("jabatan"), rs.getString("telepon"), rs.getString("email"),
                        rs.getString("alamat"), rs.getString("tgl_masuk"), rs.getString("status")
                    });
                }
            }
        } catch (SQLException e) { System.err.println("[PegawaiDAO.search] " + e.getMessage()); }
        return list;
    }

    public static Object[] getById(int id) {
        String sql = "SELECT id,nik,nama,jabatan,telepon,email,alamat,tgl_masuk,status " +
                     "FROM pegawai WHERE id=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return new Object[]{
                    rs.getInt("id"), rs.getString("nik"), rs.getString("nama"),
                    rs.getString("jabatan"), rs.getString("telepon"), rs.getString("email"),
                    rs.getString("alamat"), rs.getString("tgl_masuk"), rs.getString("status")
                };
            }
        } catch (SQLException e) { System.err.println("[PegawaiDAO.getById] " + e.getMessage()); }
        return null;
    }

    public static boolean insert(String nik, String nama, String jabatan, String telepon,
                                  String email, String alamat, String tglMasuk, String status) {
        String sql = "INSERT INTO pegawai (nik,nama,jabatan,telepon,email,alamat,tgl_masuk,status) " +
                     "VALUES (?,?,?,?,?,?,?,?)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, nik); ps.setString(2, nama); ps.setString(3, jabatan);
            ps.setString(4, telepon); ps.setString(5, email); ps.setString(6, alamat);
            ps.setString(7, (tglMasuk == null || tglMasuk.isEmpty()) ? null : tglMasuk);
            ps.setString(8, status);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { System.err.println("[PegawaiDAO.insert] " + e.getMessage()); return false; }
    }

    public static boolean update(int id, String nik, String nama, String jabatan, String telepon,
                                  String email, String alamat, String tglMasuk, String status) {
        String sql = "UPDATE pegawai SET nik=?,nama=?,jabatan=?,telepon=?,email=?,alamat=?," +
                     "tgl_masuk=?,status=? WHERE id=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, nik); ps.setString(2, nama); ps.setString(3, jabatan);
            ps.setString(4, telepon); ps.setString(5, email); ps.setString(6, alamat);
            ps.setString(7, (tglMasuk == null || tglMasuk.isEmpty()) ? null : tglMasuk);
            ps.setString(8, status); ps.setInt(9, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { System.err.println("[PegawaiDAO.update] " + e.getMessage()); return false; }
    }

    public static boolean delete(int id) {
        String sql = "DELETE FROM pegawai WHERE id=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id); return ps.executeUpdate() > 0;
        } catch (SQLException e) { System.err.println("[PegawaiDAO.delete] " + e.getMessage()); return false; }
    }

    public static boolean isNikExists(String nik, int excludeId) {
        String sql = "SELECT COUNT(*) FROM pegawai WHERE nik=? AND id!=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, nik); ps.setInt(2, excludeId);
            try (ResultSet rs = ps.executeQuery()) { if (rs.next()) return rs.getInt(1) > 0; }
        } catch (SQLException e) { System.err.println("[PegawaiDAO.isNikExists] " + e.getMessage()); }
        return false;
    }

    public static String generateNik() {
        String sql = "SELECT nik FROM pegawai WHERE nik LIKE 'NIK-%' ORDER BY id DESC LIMIT 1";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                int num = Integer.parseInt(rs.getString(1).substring(4));
                return String.format("NIK-%03d", num + 1);
            }
        } catch (SQLException | NumberFormatException e) {
            System.err.println("[PegawaiDAO.generateNik] " + e.getMessage());
        }
        return "NIK-001";
    }

    private PegawaiDAO() {}
}
