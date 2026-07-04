/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.app.starline.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Factory koneksi MySQL untuk SRMS.
 * Sesuaikan HOST, PORT, DB_NAME, USER, PASSWORD jika berbeda.
 *
 * CATATAN PERBAIKAN:
 * Sebelumnya class ini menyimpan satu Connection "singleton" yang dipakai
 * ulang di semua DAO. Karena semua DAO mengakses lewat try-with-resources
 * (try (Connection c = DBConnection.getConnection()) {...}), connection
 * tunggal tadi otomatis DITUTUP setiap kali satu query selesai — termasuk
 * di tengah rangkaian beberapa panggilan DAO berurutan saat form dibuka
 * (muat combo kategori → combo supplier → tabel). Pada NetBeans 8.2 +
 * driver MySQL Connector/J versi lama, reconnect cepat berulang seperti
 * ini kadang gagal/tidak stabil dan menyebabkan operasi simpan/tambah
 * data gagal tanpa pesan yang jelas.
 *
 * Solusinya: setiap panggilan getConnection() sekarang membuka koneksi
 * BARU. Ini sejalan dengan pola try-with-resources yang sudah dipakai di
 * seluruh DAO (yang memang menutup koneksinya sendiri setiap selesai),
 * jadi tidak ada lagi konflik open/close pada objek yang sama.
 */
public class DBConnection {

    // ── Konfigurasi database ──────────────────────────────────────────────
    private static final String HOST     = "localhost";
    private static final String PORT     = "3306";
    private static final String DB_NAME  = "smart_retail_netbeans";
    private static final String USER     = "root";
    private static final String PASSWORD = "";          // kosong = XAMPP default
    // ─────────────────────────────────────────────────────────────────────

    private static final String URL =
            "jdbc:mysql://" + HOST + ":" + PORT + "/" + DB_NAME
            + "?useSSL=false&serverTimezone=Asia/Jakarta&allowPublicKeyRetrieval=true";

    private static boolean driverLoaded = false;

    /** Buka koneksi baru. Dipanggil di setiap DAO lewat try-with-resources. */
    public static Connection getConnection() throws SQLException {
        try {
            if (!driverLoaded) {
                Class.forName("com.mysql.cj.jdbc.Driver");
                driverLoaded = true;
            }
        } catch (ClassNotFoundException e) {
            throw new SQLException("Driver MySQL tidak ditemukan. Tambahkan mysql-connector-j ke pom.xml", e);
        }
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    /** Tidak ada lagi koneksi singleton yang perlu ditutup manual; setiap
     *  DAO sudah menutup koneksinya sendiri lewat try-with-resources.
     *  Method ini dipertahankan agar kode lain yang memanggilnya tidak rusak. */
    public static void closeConnection() {
        // no-op: tidak ada shared connection lagi untuk ditutup
    }

    /** Test koneksi — kembalikan true jika berhasil. */
    public static boolean testConnection() {
        try (Connection c = getConnection()) {
            return c != null && !c.isClosed();
        } catch (SQLException e) {
            System.err.println("Koneksi gagal: " + e.getMessage());
            return false;
        }
    }

    private DBConnection() {} // prevent instantiation
}