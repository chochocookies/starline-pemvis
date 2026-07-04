package com.app.starline.controller;

import com.app.starline.dao.PegawaiDAO;
import com.app.starline.utils.ValidationUtil;
import java.util.List;

public class PegawaiController {

    public static class Result {
        public final boolean success;
        public final String message;
        public Result(boolean success, String message) {
            this.success = success; this.message = message;
        }
    }

    public static List<Object[]> getAll() { return PegawaiDAO.getAll(); }
    public static String generateNik()     { return PegawaiDAO.generateNik(); }

    /** Cari pegawai; keyword kosong otomatis kembalikan semua (untuk live search). */
    public static List<Object[]> search(String keyword) {
        if (!ValidationUtil.isNotEmpty(keyword)) return PegawaiDAO.getAll();
        return PegawaiDAO.search(keyword);
    }

    public static Result simpan(int id, String nik, String nama, String jabatan,
                                 String telepon, String email, String alamat,
                                 String tglMasuk, String status) {
        if (!ValidationUtil.isNotEmpty(nama))
            return new Result(false, "Nama pegawai wajib diisi");
        if (!ValidationUtil.isNotEmpty(nik))
            return new Result(false, "NIK wajib diisi");
        if (PegawaiDAO.isNikExists(nik, id <= 0 ? -1 : id))
            return new Result(false, "NIK sudah digunakan");

        boolean ok = id <= 0
            ? PegawaiDAO.insert(nik, nama, jabatan, telepon, email, alamat, tglMasuk, status)
            : PegawaiDAO.update(id, nik, nama, jabatan, telepon, email, alamat, tglMasuk, status);
        return ok
            ? new Result(true, id <= 0 ? "Pegawai berhasil ditambahkan" : "Pegawai berhasil diperbarui")
            : new Result(false, "Gagal menyimpan pegawai");
    }

    public static Result hapus(int id) {
        return PegawaiDAO.delete(id)
            ? new Result(true, "Pegawai berhasil dihapus")
            : new Result(false, "Gagal menghapus pegawai");
    }
}
