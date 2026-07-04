package com.app.starline.controller;

import com.app.starline.dao.CustomerDAO;
import com.app.starline.model.Customer;
import com.app.starline.utils.ValidationUtil;
import java.util.List;

public class CustomerController {

    public static class Result {
        public final boolean success;
        public final String message;
        public Result(boolean success, String message) {
            this.success = success; this.message = message;
        }
    }

    public static List<Customer> getAll()       { return CustomerDAO.getAll(); }
    public static String generateKode()          { return CustomerDAO.generateKodeCustomer(); }

    /** Cari customer; keyword kosong otomatis kembalikan semua (untuk live search). */
    public static List<Customer> search(String keyword) {
        if (!ValidationUtil.isNotEmpty(keyword)) return CustomerDAO.getAll();
        return CustomerDAO.search(keyword);
    }

    public static Result simpan(Customer cu) {
        if (!ValidationUtil.isNotEmpty(cu.getNamaCustomer()))
            return new Result(false, "Nama customer wajib diisi");
        if (!ValidationUtil.isNotEmpty(cu.getKodeCustomer()))
            return new Result(false, "Kode customer wajib diisi");
        if (CustomerDAO.isKodeExists(cu.getKodeCustomer(), cu.getId() <= 0 ? -1 : cu.getId()))
            return new Result(false, "Kode customer sudah digunakan");

        boolean ok = cu.getId() <= 0 ? CustomerDAO.insert(cu) : CustomerDAO.update(cu);
        return ok
            ? new Result(true, cu.getId() <= 0 ? "Customer berhasil ditambahkan" : "Customer berhasil diperbarui")
            : new Result(false, "Gagal menyimpan customer");
    }

    public static Result hapus(int id) {
        if (id == 1) return new Result(false, "Customer \"Umum / Walk-in\" tidak dapat dihapus");
        if (CustomerDAO.isUsedByTransaksi(id))
            return new Result(false, "Customer tidak dapat dihapus, masih ada riwayat transaksi");
        return CustomerDAO.delete(id)
            ? new Result(true, "Customer berhasil dihapus")
            : new Result(false, "Gagal menghapus customer");
    }
}
