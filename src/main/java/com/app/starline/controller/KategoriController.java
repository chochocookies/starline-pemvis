package com.app.starline.controller;

import com.app.starline.dao.KategoriDAO;
import com.app.starline.model.Kategori;
import com.app.starline.utils.ValidationUtil;

import java.util.List;

/**
 * Controller untuk modul Kategori.
 * Menjembatani KategoriForm (view) dengan KategoriDAO (data).
 */
public class KategoriController {

    public static class Result {
        public final boolean success;
        public final String message;
        public Result(boolean success, String message) {
            this.success = success;
            this.message = message;
        }
    }

    public static List<Kategori> getAll() {
        return KategoriDAO.getAll();
    }

    /** Cari kategori; keyword kosong otomatis kembalikan semua (untuk live search). */
    public static List<Kategori> search(String keyword) {
        if (!ValidationUtil.isNotEmpty(keyword)) return KategoriDAO.getAll();
        return KategoriDAO.search(keyword);
    }

    public static Result simpan(int id, String namaKategori, String deskripsi) {
        if (!ValidationUtil.isNotEmpty(namaKategori)) {
            return new Result(false, "Nama kategori wajib diisi");
        }
        boolean ok = (id <= 0)
                ? KategoriDAO.insert(namaKategori, deskripsi)
                : KategoriDAO.update(id, namaKategori, deskripsi);
        return ok
                ? new Result(true, id <= 0 ? "Kategori berhasil ditambahkan" : "Kategori berhasil diperbarui")
                : new Result(false, "Gagal menyimpan kategori, silakan coba lagi");
    }

    public static Result hapus(int id) {
        int jumlahBarang = KategoriDAO.countBarangByKategori(id);
        if (jumlahBarang > 0) {
            return new Result(false, "Kategori tidak dapat dihapus, masih dipakai oleh "
                    + jumlahBarang + " barang");
        }
        boolean ok = KategoriDAO.delete(id);
        return ok
                ? new Result(true, "Kategori berhasil dihapus")
                : new Result(false, "Gagal menghapus kategori");
    }
}
