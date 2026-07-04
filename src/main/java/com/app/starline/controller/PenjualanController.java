package com.app.starline.controller;

import com.app.starline.config.SessionManager;
import com.app.starline.dao.BarangDAO;
import com.app.starline.dao.TransaksiDAO;
import com.app.starline.model.Barang;
import com.app.starline.model.TransaksiDetail;

import java.math.BigDecimal;
import java.util.List;

/**
 * Controller untuk modul Penjualan.
 * Menjembatani PenjualanForm ↔ TransaksiDAO / BarangDAO.
 */
public class PenjualanController {

    public static class Result {
        public final boolean success;
        public final String message;
        public final String noTransaksi;
        public Result(boolean success, String message, String noTransaksi) {
            this.success = success;
            this.message = message;
            this.noTransaksi = noTransaksi;
        }
    }

    /** Cari barang berdasarkan kode atau PLU untuk ditambah ke keranjang. */
    public static Barang cariBarang(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) return null;
        String kw = keyword.trim();
        // Cari exact match kode_barang dulu, lalu PLU
        java.util.List<Barang> hasil = BarangDAO.search(kw);
        for (Barang b : hasil) {
            if (kw.equalsIgnoreCase(b.getKodeBarang()) || kw.equals(b.getPlu())) return b;
        }
        // Kalau tidak exact match, ambil hasil pertama saja
        return hasil.isEmpty() ? null : hasil.get(0);
    }

    /** Cari daftar barang yang cocok dengan keyword (untuk dropdown live search/autocomplete di Penjualan). */
    public static java.util.List<Barang> cariBarangList(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) return java.util.Collections.emptyList();
        return BarangDAO.search(keyword.trim());
    }

    /**
     * Hitung grand total dari list item keranjang, setelah diskon header & pajak.
     * grand_total = (sum subtotal item) - diskonHeader + pajak
     */
    public static BigDecimal hitungGrandTotal(List<TransaksiDetail> items,
                                               BigDecimal diskonHeader,
                                               BigDecimal persenPajak) {
        BigDecimal total = items.stream()
                .map(TransaksiDetail::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal setelahDiskon = total.subtract(diskonHeader != null ? diskonHeader : BigDecimal.ZERO);
        BigDecimal pajak = BigDecimal.ZERO;
        if (persenPajak != null && persenPajak.compareTo(BigDecimal.ZERO) > 0) {
            pajak = setelahDiskon.multiply(persenPajak).divide(BigDecimal.valueOf(100));
        }
        return setelahDiskon.add(pajak);
    }

    public static BigDecimal hitungTotalHarga(List<TransaksiDetail> items) {
        return items.stream()
                .map(TransaksiDetail::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public static BigDecimal hitungKembalian(BigDecimal bayar, BigDecimal grandTotal) {
        BigDecimal kembalian = bayar.subtract(grandTotal);
        return kembalian.compareTo(BigDecimal.ZERO) < 0 ? BigDecimal.ZERO : kembalian;
    }

    /**
     * Proses transaksi penjualan — simpan atomik via TransaksiDAO.
     * Validasi: keranjang tidak boleh kosong, bayar >= grand_total untuk TUNAI.
     */
    public static Result prosesPenjualan(int customerId,
                                          List<TransaksiDetail> items,
                                          BigDecimal diskonHeader,
                                          BigDecimal persenPajak,
                                          BigDecimal bayar,
                                          String metode,
                                          String catatan) {
        if (items == null || items.isEmpty()) {
            return new Result(false, "Keranjang belum ada item, scan atau cari barang terlebih dahulu", null);
        }
        if (bayar == null || bayar.compareTo(BigDecimal.ZERO) <= 0) {
            return new Result(false, "Jumlah bayar harus diisi", null);
        }

        BigDecimal totalHarga = hitungTotalHarga(items);
        BigDecimal pajak = BigDecimal.ZERO;
        if (persenPajak != null && persenPajak.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal setelahDiskon = totalHarga.subtract(diskonHeader != null ? diskonHeader : BigDecimal.ZERO);
            pajak = setelahDiskon.multiply(persenPajak).divide(BigDecimal.valueOf(100));
        }
        BigDecimal grandTotal = hitungGrandTotal(items, diskonHeader, persenPajak);

        if ("TUNAI".equals(metode) && bayar.compareTo(grandTotal) < 0) {
            return new Result(false, "Jumlah bayar kurang dari total " + grandTotal.toPlainString(), null);
        }

        BigDecimal kembalian = hitungKembalian(bayar, grandTotal);
        int userId = SessionManager.getUserId();

        TransaksiDAO.HasilSimpan hasil = TransaksiDAO.insertPenjualan(
                userId, customerId, items,
                totalHarga,
                diskonHeader != null ? diskonHeader : BigDecimal.ZERO,
                pajak,
                grandTotal, bayar, kembalian,
                metode, catatan);

        return new Result(hasil.success, hasil.message, hasil.noTransaksi);
    }

    public static BigDecimal parseNominal(String text) {
        if (text == null || text.trim().isEmpty()) return BigDecimal.ZERO;
        try {
            return new BigDecimal(text.trim().replace(".", "").replace(",", "."));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private PenjualanController() {}
}
