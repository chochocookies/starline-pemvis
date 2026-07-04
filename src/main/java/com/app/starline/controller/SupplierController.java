package com.app.starline.controller;

import com.app.starline.dao.SupplierDAO;
import com.app.starline.model.Supplier;
import com.app.starline.utils.ValidationUtil;

import java.util.List;

public class SupplierController {

    public static class Result {
        public final boolean success;
        public final String message;
        public Result(boolean success, String message) {
            this.success = success; this.message = message;
        }
    }

    public static List<Supplier> getAll() { return SupplierDAO.getAll(); }

    /** Cari supplier; keyword kosong otomatis kembalikan semua (untuk live search). */
    public static List<Supplier> search(String keyword) {
        if (!ValidationUtil.isNotEmpty(keyword)) return SupplierDAO.getAll();
        return SupplierDAO.search(keyword);
    }

    public static String generateKode() { return SupplierDAO.generateKodeSupplier(); }

    public static Result simpan(Supplier s) {
        if (!ValidationUtil.isNotEmpty(s.getNamaSupplier()))
            return new Result(false, "Nama supplier wajib diisi");
        if (!ValidationUtil.isNotEmpty(s.getKodeSupplier()))
            return new Result(false, "Kode supplier wajib diisi");
        if (SupplierDAO.isKodeExists(s.getKodeSupplier(), s.getId() <= 0 ? -1 : s.getId()))
            return new Result(false, "Kode supplier sudah digunakan");

        boolean ok = s.getId() <= 0 ? SupplierDAO.insert(s) : SupplierDAO.update(s);
        return ok
            ? new Result(true, s.getId() <= 0 ? "Supplier berhasil ditambahkan" : "Supplier berhasil diperbarui")
            : new Result(false, "Gagal menyimpan supplier");
    }

    public static Result hapus(int id) {
        if (SupplierDAO.isUsedByTransaksi(id))
            return new Result(false, "Supplier tidak dapat dihapus, masih ada riwayat transaksi");
        return SupplierDAO.delete(id)
            ? new Result(true, "Supplier berhasil dihapus")
            : new Result(false, "Gagal menghapus supplier");
    }
}
