package com.app.starline.controller;

import com.app.starline.config.SessionManager;
import com.app.starline.dao.UserDAO;
import com.app.starline.utils.ValidationUtil;

/**
 * Controller untuk proses login.
 * Menjembatani LoginForm (view) dengan UserDAO (data) + SessionManager (state).
 *
 * Cara pakai di LoginForm:
 *   LoginController.Result hasil = LoginController.login(username, password);
 *   if (hasil.success) {
 *       // SessionManager sudah otomatis terisi, lanjut buka DashboardForm
 *   } else {
 *       lblStatus.setText(hasil.message);
 *   }
 */
public class LoginController {

    /** Hasil proses login: status sukses + pesan untuk ditampilkan ke user. */
    public static class Result {
        public final boolean success;
        public final String message;

        public Result(boolean success, String message) {
            this.success = success;
            this.message = message;
        }
    }

    /**
     * Proses login: validasi input → cek ke DB via UserDAO → isi SessionManager.
     *
     * @param username diisi dari txtUsername
     * @param password diisi dari txtPassword (plain text, akan di-hash di UserDAO)
     */
    public static Result login(String username, String password) {
        if (!ValidationUtil.isNotEmpty(username) || !ValidationUtil.isNotEmpty(password)) {
            return new Result(false, "Username dan password wajib diisi");
        }

        Object[] user = UserDAO.login(username.trim(), password);
        if (user == null) {
            return new Result(false, "Username atau password salah, atau akun tidak aktif");
        }

        int id = (int) user[0];
        String uname = (String) user[1];
        String namaLengkap = (String) user[2];
        // user[3] = email, user[4] = role (urutan kolom sesuai SELECT di UserDAO.login)
        String role = (String) user[4];

        SessionManager.setUser(id, uname, namaLengkap, role);
        return new Result(true, "Login berhasil");
    }
}
