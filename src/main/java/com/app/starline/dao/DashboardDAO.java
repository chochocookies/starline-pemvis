/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.app.starline.dao;

import com.app.starline.config.DBConnection;

import javax.swing.table.DefaultTableModel;
import java.sql.*;

/**
 * DAO untuk data Dashboard — summary cards + JTable.
 *
 * Method tersedia:
 *   getTotalBarang()          → int
 *   getTotalSupplierAktif()   → int
 *   getTotalCustomer()        → int
 *   getPenjualanHariIni()     → double (grand_total hari ini)
 *   getJumlahStokKritis()     → int (dari v_stok_rendah)
 *   getTabelTrxTerakhir()     → DefaultTableModel (10 baris terakhir)
 *   getTabelAktivitas()       → DefaultTableModel (10 aktivitas terbaru)
 */
public class DashboardDAO {

    /** COUNT semua barang di tabel barang */
    public static int getTotalBarang() {
        return countQuery("SELECT COUNT(*) FROM barang");
    }

    /** COUNT supplier dengan aktif = 1 */
    public static int getTotalSupplierAktif() {
        return countQuery("SELECT COUNT(*) FROM supplier WHERE aktif = 1");
    }

    /** COUNT customer (exclude CST-000 / Walk-in) */
    public static int getTotalCustomer() {
        return countQuery("SELECT COUNT(*) FROM customer WHERE kode_customer != 'CST-000'");
    }

    /** SUM grand_total penjualan hari ini */
    public static double getPenjualanHariIni() {
        String sql = "SELECT COALESCE(SUM(grand_total), 0) FROM transaksi " +
                     "WHERE tipe = 'PENJUALAN' AND status = 'SELESAI' " +
                     "AND DATE(tanggal) = CURDATE()";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getDouble(1);
        } catch (SQLException e) {
            System.err.println("[DashboardDAO.getPenjualanHariIni] " + e.getMessage());
        }
        return 0.0;
    }

    /** COUNT item dengan stok <= stok_minimum dari view v_stok_rendah */
    public static int getJumlahStokKritis() {
        return countQuery("SELECT COUNT(*) FROM v_stok_rendah");
    }

    /**
     * Data 10 transaksi terakhir untuk tblTrxTerakhir.
     *
     * Cara pakai di DashboardForm:
     *   tblTrxTerakhir.setModel(DashboardDAO.getTabelTrxTerakhir());
     *
     * Kolom: No. Transaksi | Tanggal | Customer | Kasir | Grand Total | Metode | Status
     */
    public static DefaultTableModel getTabelTrxTerakhir() {
        String[] kolom = {"No. Transaksi", "Tanggal", "Customer", "Kasir", "Grand Total", "Metode", "Status"};
        DefaultTableModel model = new DefaultTableModel(kolom, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        String sql = "SELECT t.no_transaksi, " +
                     "DATE_FORMAT(t.tanggal, '%d-%m-%Y %H:%i') AS tanggal, " +
                     "COALESCE(c.nama_customer, 'Umum') AS customer, " +
                     "u.nama_lengkap AS kasir, " +
                     "t.grand_total, t.metode, t.status " +
                     "FROM transaksi t " +
                     "LEFT JOIN customer c ON t.customer_id = c.id " +
                     "LEFT JOIN users u ON t.user_id = u.id " +
                     "WHERE t.tipe = 'PENJUALAN' " +
                     "ORDER BY t.tanggal DESC LIMIT 10";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getString("no_transaksi"),
                    rs.getString("tanggal"),
                    rs.getString("customer"),
                    rs.getString("kasir"),
                    "Rp " + String.format("%,.0f", rs.getDouble("grand_total")),
                    rs.getString("metode"),
                    rs.getString("status")
                });
            }
        } catch (SQLException e) {
            System.err.println("[DashboardDAO.getTabelTrxTerakhir] " + e.getMessage());
        }
        return model;
    }

    /**
     * Data 10 aktivitas terbaru untuk tblAktivitas.
     *
     * Cara pakai di DashboardForm:
     *   tblAktivitas.setModel(DashboardDAO.getTabelAktivitas());
     *
     * Kolom: Waktu | Tipe | Keterangan | User
     */
    public static DefaultTableModel getTabelAktivitas() {
        String[] kolom = {"Waktu", "Tipe", "Keterangan", "User"};
        DefaultTableModel model = new DefaultTableModel(kolom, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        // Gabungkan penjualan + pembelian, ambil 10 terbaru
        String sql = "SELECT DATE_FORMAT(t.tanggal, '%H:%i') AS waktu, " +
                     "t.tipe, t.no_transaksi, " +
                     "COALESCE(u.nama_lengkap, '-') AS nama_user " +
                     "FROM transaksi t " +
                     "LEFT JOIN users u ON t.user_id = u.id " +
                     "ORDER BY t.tanggal DESC LIMIT 10";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                String tipe = rs.getString("tipe");
                String noTrx = rs.getString("no_transaksi");
                // Buat keterangan ringkas
                String ket = "PENJUALAN".equals(tipe) ? "Penjualan " + noTrx
                                                       : "Pembelian " + noTrx;
                model.addRow(new Object[]{
                    rs.getString("waktu"),
                    tipe,
                    ket,
                    rs.getString("nama_user")
                });
            }
        } catch (SQLException e) {
            System.err.println("[DashboardDAO.getTabelAktivitas] " + e.getMessage());
        }
        return model;
    }

    // ── Helper internal ──────────────────────────────────────────────────
    private static int countQuery(String sql) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            System.err.println("[DashboardDAO.countQuery] " + e.getMessage());
        }
        return 0;
    }
}