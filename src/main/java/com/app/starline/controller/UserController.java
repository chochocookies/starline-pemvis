package com.app.starline.controller;

import com.app.starline.dao.UserDAO;
import com.app.starline.model.User;
import com.app.starline.utils.ValidationUtil;
import java.util.List;

public class UserController {

    public static class Result {
        public final boolean success;
        public final String message;
        public Result(boolean success, String message) {
            this.success = success; this.message = message;
        }
    }

    public static List<User> getAll() { return UserDAO.getAll(); }

    /** Cari user; keyword kosong otomatis kembalikan semua (untuk live search). */
    public static List<User> search(String keyword) {
        if (!ValidationUtil.isNotEmpty(keyword)) return UserDAO.getAll();
        return UserDAO.search(keyword);
    }

    public static Result simpan(User u, String plainPassword) {
        if (!ValidationUtil.isNotEmpty(u.getUsername()))
            return new Result(false, "Username wajib diisi");
        if (!ValidationUtil.isNotEmpty(u.getNamaLengkap()))
            return new Result(false, "Nama lengkap wajib diisi");
        if (u.getId() <= 0 && !ValidationUtil.isNotEmpty(plainPassword))
            return new Result(false, "Password wajib diisi untuk user baru");
        if (u.getId() <= 0 && plainPassword.length() < 6)
            return new Result(false, "Password minimal 6 karakter");
        if (UserDAO.isUsernameExists(u.getUsername(), u.getId() <= 0 ? -1 : u.getId()))
            return new Result(false, "Username sudah digunakan");
        if (!ValidationUtil.isNotEmpty(u.getRole()))
            return new Result(false, "Role wajib dipilih");

        boolean ok = u.getId() <= 0
            ? UserDAO.insert(u, plainPassword)
            : UserDAO.update(u);
        return ok
            ? new Result(true, u.getId() <= 0 ? "User berhasil ditambahkan" : "User berhasil diperbarui")
            : new Result(false, "Gagal menyimpan user");
    }

    public static Result resetPassword(int id, String plainPassword) {
        if (!ValidationUtil.isNotEmpty(plainPassword))
            return new Result(false, "Password baru tidak boleh kosong");
        if (plainPassword.length() < 6)
            return new Result(false, "Password minimal 6 karakter");
        return UserDAO.resetPassword(id, plainPassword)
            ? new Result(true, "Password berhasil direset")
            : new Result(false, "Gagal mereset password");
    }

    public static Result hapus(int id) {
        return UserDAO.delete(id)
            ? new Result(true, "User berhasil dihapus")
            : new Result(false, "Gagal menghapus user");
    }
}
