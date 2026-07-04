package com.app.starline.utils;

import java.util.regex.Pattern;

/**
 * Kumpulan validasi input form — dipakai LoginController & RegisterController.
 *
 * Cara pakai:
 *   if (!ValidationUtil.isNotEmpty(txtUsername.getText())) { ... }
 *   if (!ValidationUtil.isValidEmail(email)) { ... }
 */
public class ValidationUtil {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[\\w.+-]+@[\\w-]+\\.[a-zA-Z]{2,}$");

    private static final Pattern USERNAME_PATTERN =
            Pattern.compile("^[a-zA-Z0-9_]{4,50}$");

    /** True jika string tidak null dan tidak kosong setelah di-trim. */
    public static boolean isNotEmpty(String value) {
        return value != null && !value.trim().isEmpty();
    }

    /** True jika format email valid. Email boleh kosong (opsional di form Register). */
    public static boolean isValidEmail(String email) {
        if (email == null || email.trim().isEmpty()) return true; // email opsional
        return EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    /** Username: huruf, angka, underscore, 4-50 karakter. */
    public static boolean isValidUsername(String username) {
        return username != null && USERNAME_PATTERN.matcher(username.trim()).matches();
    }

    /** Password minimal 6 karakter. */
    public static boolean isValidPassword(String password) {
        return password != null && password.length() >= 6;
    }

    /** True jika dua password sama persis. */
    public static boolean isPasswordMatch(String password, String confirmPassword) {
        return password != null && password.equals(confirmPassword);
    }

    private ValidationUtil() {}
}
