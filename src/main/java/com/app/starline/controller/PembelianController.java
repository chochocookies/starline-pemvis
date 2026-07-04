package com.app.starline.controller;

import com.app.starline.config.SessionManager;
import com.app.starline.dao.BarangDAO;
import com.app.starline.dao.TransaksiDAO;
import com.app.starline.model.Barang;
import com.app.starline.model.TransaksiDetail;

import java.math.BigDecimal;
import java.util.List;

public class PembelianController {

    public static class Result {
        public final boolean success;
        public final String message;
        public final String noPembelian;
        public Result(boolean success, String message, String noPembelian) {
            this.success = success; this.message = message; this.noPembelian = noPembelian;
        }
    }

    /**
     * Cari barang by kode/PLU/barcode/nama.
     * Prioritas: exact match kode → exact match PLU → exact match barcode → hasil pertama.
     * Juga handles format "BRG-005 - Nama Barang" (ekstrak kode otomatis).
     */
    public static Barang cariBarang(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) return null;
        String kw = keyword.trim();
        // Ekstrak kode jika format "KODE - Nama" dari autocomplete
        if (kw.contains(" - ")) {
            kw = kw.substring(0, kw.indexOf(" - ")).trim();
        }
        List<Barang> hasil = BarangDAO.search(kw);
        // Prioritas 1: exact match kode barang
        for (Barang b : hasil) {
            if (kw.equalsIgnoreCase(b.getKodeBarang())) return b;
        }
        // Prioritas 2: exact match PLU
        for (Barang b : hasil) {
            if (kw.equals(b.getPlu())) return b;
        }
        // Prioritas 3: exact match barcode
        for (Barang b : hasil) {
            if (kw.equals(b.getBarcode())) return b;
        }
        // Fallback: hasil pertama dari LIKE search
        return hasil.isEmpty() ? null : hasil.get(0);
    }

    /** Cari daftar barang yang cocok dengan keyword (untuk dropdown live search/autocomplete di Pembelian). */
    public static List<Barang> cariBarangList(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) return java.util.Collections.emptyList();
        return BarangDAO.search(keyword.trim());
    }

    public static BigDecimal hitungTotal(List<TransaksiDetail> items) {
        return items.stream().map(TransaksiDetail::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public static Result prosesPembelian(int supplierId, List<TransaksiDetail> items,
                                          BigDecimal diskon, BigDecimal bayar,
                                          String metode, String catatan) {
        if (items == null || items.isEmpty())
            return new Result(false, "Daftar item masih kosong", null);
        if (bayar == null) bayar = BigDecimal.ZERO;

        BigDecimal total = hitungTotal(items);
        BigDecimal setelahDiskon = total.subtract(diskon != null ? diskon : BigDecimal.ZERO);
        int userId = SessionManager.getUserId();

        TransaksiDAO.HasilSimpan hasil = TransaksiDAO.insertPembelian(
                userId, supplierId, items, total,
                diskon != null ? diskon : BigDecimal.ZERO,
                BigDecimal.ZERO, setelahDiskon, bayar, metode, catatan);

        return new Result(hasil.success, hasil.message, hasil.noTransaksi);
    }

    public static BigDecimal parseNominal(String text) {
        if (text == null || text.trim().isEmpty()) return BigDecimal.ZERO;
        try { return new BigDecimal(text.trim().replace(".", "").replace(",", ".")); }
        catch (NumberFormatException e) { return null; }
    }

    public static Integer parseInt(String text) {
        if (text == null || text.trim().isEmpty()) return 0;
        try { return Integer.parseInt(text.trim()); }
        catch (NumberFormatException e) { return null; }
    }
}
