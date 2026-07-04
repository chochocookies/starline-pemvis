package com.app.starline.controller;

import com.app.starline.dao.UserDAO;
import com.app.starline.utils.ValidationUtil;

/**
 * Controller untuk proses registrasi user baru.
 * Menjembatani RegisterForm (view) dengan UserDAO (data) + ValidationUtil.
 *
 * Cara pakai di RegisterForm:
 *   RegisterController.Result hasil = RegisterController.register(
 *       namaLengkap, username, email, password, confirmPassword, role);
 *   if (hasil.success) {
 *       // tampilkan pesan sukses, arahkan ke LoginForm
 *   } else {
 *       lblStatus.setText(hasil.message);
 *   }
 */
public class RegisterController {

    public static class Result {
        public final boolean success;
        public final String message;

        public Result(boolean success, String message) {
            this.success = success;
            this.message = message;
        }
    }

    /**
     * Validasi lengkap lalu daftarkan user baru ke database.
     * Role ADMIN sengaja tidak diizinkan dibuat lewat form publik ini
     * (sesuai catatan di UserDAO — ADMIN hanya dibuat langsung di DB).
     */
    public static Result register(String namaLengkap, String username, String email,
                                   String password, String confirmPassword, String role) {

        if (!ValidationUtil.isNotEmpty(namaLengkap)) {
            return new Result(false, "Nama lengkap wajib diisi");
        }
        if (!ValidationUtil.isValidUsername(username)) {
            return new Result(false, "Username minimal 4 karakter, hanya huruf/angka/underscore");
        }
        if (!ValidationUtil.isValidEmail(email)) {
            return new Result(false, "Format email tidak valid");
        }
        if (!ValidationUtil.isValidPassword(password)) {
            return new Result(false, "Password minimal 6 karakter");
        }
        if (!ValidationUtil.isPasswordMatch(password, confirmPassword)) {
            return new Result(false, "Password dan konfirmasi password tidak sama");
        }
        if ("ADMIN".equals(role)) {
            return new Result(false, "Role ADMIN tidak dapat didaftarkan melalui form ini");
        }
        if (UserDAO.usernameExists(username.trim())) {
            return new Result(false, "Username sudah digunakan, silakan pilih username lain");
        }

        boolean ok = UserDAO.register(username.trim(), password, namaLengkap.trim(), email, role);
        if (!ok) {
            return new Result(false, "Registrasi gagal, silakan coba lagi");
        }
        return new Result(true, "Registrasi berhasil! Silakan login dengan akun baru Anda");
    }
}
