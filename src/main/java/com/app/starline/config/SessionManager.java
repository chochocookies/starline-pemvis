/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.app.starline.config;

/**
 * Menyimpan data user yang sedang login (session).
 * Diakses secara static dari semua form.
 *
 * Cara pakai:
 *   SessionManager.setUser(id, "admin", "Ahmad Supriadi", "ADMIN");
 *   String role = SessionManager.getRole();
 *   SessionManager.clear(); // saat logout
 */
public class SessionManager {

    private static int    userId       = 0;
    private static String username     = "";
    private static String namaLengkap  = "";
    private static String role         = "";
    private static boolean loggedIn    = false;

    // ── Setter ──────────────────────────────────────────────────────────
    public static void setUser(int id, String uname, String nama, String r) {
        userId      = id;
        username    = uname;
        namaLengkap = nama;
        role        = r;
        loggedIn    = true;
    }

    // ── Getter ──────────────────────────────────────────────────────────
    public static int    getUserId()      { return userId; }
    public static String getUsername()    { return username; }
    public static String getNamaLengkap() { return namaLengkap; }
    public static String getRole()        { return role; }
    public static boolean isLoggedIn()    { return loggedIn; }

    // ── Role helpers ────────────────────────────────────────────────────
    public static boolean isAdmin()       { return "ADMIN".equals(role); }
    public static boolean isKasir()       { return "KASIR".equals(role); }
    public static boolean isStaffGudang() { return "STAFF_GUDANG".equals(role); }
    public static boolean isSupervisor()  { return "SUPERVISOR".equals(role); }

    /** Hapus session saat logout. */
    public static void clear() {
        userId      = 0;
        username    = "";
        namaLengkap = "";
        role        = "";
        loggedIn    = false;
    }
}