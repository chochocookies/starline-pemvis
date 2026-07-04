package com.app.starline.utils;

import java.awt.Color;

/**
 * Helper terkait role user (ADMIN, KASIR, STAFF_GUDANG, SUPERVISOR).
 * Dipakai DashboardForm untuk styling badge role dan menentukan
 * tab mana saja yang boleh dilihat tiap role.
 *
 * Cara pakai:
 *   lblRoleBadge.setText(RoleUtil.getLabel(role));
 *   lblRoleBadge.setBackground(RoleUtil.getBadgeColor(role));
 *   boolean boleh = RoleUtil.isTabVisible(role, "User");
 */
public class RoleUtil {

    /** Label tampilan role (saat ini sama dengan kode role). */
    public static String getLabel(String role) {
        if (role == null) return "-";
        switch (role) {
            case "ADMIN":        return "ADMIN";
            case "KASIR":        return "KASIR";
            case "STAFF_GUDANG": return "STAFF GUDANG";
            case "SUPERVISOR":   return "SUPERVISOR";
            default:             return role;
        }
    }

    /** Warna latar badge sesuai role. */
    public static Color getBadgeColor(String role) {
        if (role == null) return new Color(108, 117, 125);
        switch (role) {
            case "ADMIN":        return new Color(255, 209, 0);   // kuning brand
            case "KASIR":        return new Color(25, 135, 84);   // hijau
            case "STAFF_GUDANG": return new Color(0, 84, 166);    // biru
            case "SUPERVISOR":   return new Color(111, 66, 193);  // ungu
            default:             return new Color(108, 117, 125); // abu
        }
    }

    /** Warna teks badge sesuai role (kontras dengan background). */
    public static Color getBadgeForeground(String role) {
        if ("ADMIN".equals(role)) return new Color(51, 41, 0);
        return Color.WHITE;
    }

    /**
     * True jika tab dengan nama tertentu boleh dilihat oleh role tersebut.
     *
     * Pembagian akses:
     *   ADMIN       → semua tab
     *   KASIR       → Dashboard, Penjualan, Customer
     *   STAFF_GUDANG→ Dashboard, Barang, Stok, Pembelian, Supplier, Kategori
     *   SUPERVISOR  → Dashboard, Penjualan, Pembelian, Laporan,
     *                 Barang, Stok, Customer, Supplier, Kategori, Pegawai
     *                 (tidak bisa akses User)
     */
    public static boolean isTabVisible(String role, String tabName) {
        if (role == null) return false;

        switch (role) {
            case "ADMIN":
                return true;

            case "KASIR":
                switch (tabName) {
                    case "Dashboard":
                    case "Penjualan":
                    case "Customer":
                        return true;
                    default:
                        return false;
                }

            case "STAFF_GUDANG":
                switch (tabName) {
                    case "Dashboard":
                    case "Barang":
                    case "Stok":
                    case "Pembelian":
                    case "Supplier":
                    case "Kategori":
                        return true;
                    default:
                        return false;
                }

            case "SUPERVISOR":
                switch (tabName) {
                    case "Dashboard":
                    case "Penjualan":
                    case "Pembelian":
                    case "Barang":
                    case "Stok":
                    case "Customer":
                    case "Supplier":
                    case "Kategori":
                    case "Laporan":
                    case "Pegawai":
                        return true;
                    default:  // "User" → tidak boleh
                        return false;
                }

            default:
                return "Dashboard".equals(tabName);
        }
    }

    public static boolean isAdmin(String role)       { return "ADMIN".equals(role); }
    public static boolean isKasir(String role)       { return "KASIR".equals(role); }
    public static boolean isStaffGudang(String role) { return "STAFF_GUDANG".equals(role); }
    public static boolean isSupervisor(String role)  { return "SUPERVISOR".equals(role); }

    private RoleUtil() {}
}
