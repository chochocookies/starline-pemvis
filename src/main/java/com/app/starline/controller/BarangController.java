package com.app.starline.controller;

import com.app.starline.config.SessionManager;
import com.app.starline.dao.BarangDAO;
import com.app.starline.model.Barang;
import com.app.starline.utils.ValidationUtil;

import java.math.BigDecimal;
import java.util.List;

/**
 * Controller untuk modul Barang.
 * Menjembatani BarangForm (view) dengan BarangDAO (data).
 */
public class BarangController {

    public static class Result {
        public final boolean success;
        public final String message;
        public Result(boolean success, String message) {
            this.success = success;
            this.message = message;
        }
    }

    public static List<Barang> getAll() {
        return BarangDAO.getAll();
    }

    public static List<Barang> search(String keyword) {
        if (!ValidationUtil.isNotEmpty(keyword)) return BarangDAO.getAll();
        return BarangDAO.search(keyword);
    }

    public static List<Barang> getStokKritis() {
        return BarangDAO.getStokKritis();
    }

    public static String generateKodeBarang() {
        return BarangDAO.generateKodeBarang();
    }

    public static Result simpan(Barang b) {
        if (!ValidationUtil.isNotEmpty(b.getNamaBarang()))
            return new Result(false, "Nama barang wajib diisi");
        if (!ValidationUtil.isNotEmpty(b.getKodeBarang()))
            return new Result(false, "Kode barang wajib diisi");
        if (b.getKategoriId() <= 0)
            return new Result(false, "Kategori wajib dipilih");
        if (b.getHargaJual() != null && b.getHargaBeli() != null
                && b.getHargaJual().compareTo(b.getHargaBeli()) < 0)
            return new Result(false, "Harga jual tidak boleh lebih kecil dari harga beli");
        if (b.getStokMinimum() < 0 || b.getStok() < 0)
            return new Result(false, "Stok tidak boleh bernilai negatif");
        if (BarangDAO.isKodeBarangExists(b.getKodeBarang(), b.getId() <= 0 ? -1 : b.getId()))
            return new Result(false, "Kode barang sudah digunakan, silakan pilih kode lain");

        boolean ok = (b.getId() <= 0) ? BarangDAO.insert(b) : BarangDAO.update(b);
        return ok
                ? new Result(true, b.getId() <= 0 ? "Barang berhasil ditambahkan" : "Barang berhasil diperbarui")
                : new Result(false, "Gagal menyimpan barang, silakan coba lagi");
    }

    public static Result hapus(int id) {
        boolean ok = BarangDAO.delete(id);
        return ok
                ? new Result(true, "Barang berhasil dihapus")
                : new Result(false, "Gagal menghapus barang");
    }

    /**
     * Parse string harga dari field input ke BigDecimal.
     * Delegasi ke CurrencyUtil.parse() yang handles semua format:
     * "14000", "14.000", "14,000" semuanya → BigDecimal(14000).
     * Return null jika bukan angka valid.
     */
    public static BigDecimal parseHarga(String text) {
        return com.app.starline.utils.CurrencyUtil.parse(text);
    }

    public static Integer parseInt(String text) {
        if (text == null || text.trim().isEmpty()) return 0;
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /** Adjust stok tanpa log — dipakai saat proses pembelian/penjualan. */
    public static Result adjustStok(int id, int stokBaru) {
        if (stokBaru < 0)
            return new Result(false, "Stok tidak boleh bernilai negatif");
        boolean ok = BarangDAO.updateStok(id, stokBaru);
        return ok
                ? new Result(true, "Stok berhasil diperbarui")
                : new Result(false, "Gagal memperbarui stok");
    }

    /**
     * Penyesuaian stok manual dari StokForm, dengan alasan wajib diisi.
     * Setiap pemanggilan dicatat ke tabel riwayat_stok (lihat
     * BarangDAO.updateStokDenganRiwayat) sehingga riwayat perubahan bisa
     * dilihat lewat StokHistoryDialog — siapa yang mengubah, kapan, stok
     * sebelum/sesudah, dan alasannya.
     */
    public static Result adjustStokDenganAlasan(int id, int stokBaru, String alasan) {
        if (stokBaru < 0) {
            return new Result(false, "Stok tidak boleh bernilai negatif");
        }
        if (alasan == null || alasan.trim().isEmpty()) {
            return new Result(false, "Alasan penyesuaian wajib diisi");
        }

        int userId = SessionManager.getUserId();
        boolean ok = BarangDAO.updateStokDenganRiwayat(id, stokBaru, alasan.trim(), userId);

        return ok
                ? new Result(true, "Stok berhasil diperbarui dan dicatat ke riwayat")
                : new Result(false, "Gagal memperbarui stok, silakan coba lagi");
    }
}
