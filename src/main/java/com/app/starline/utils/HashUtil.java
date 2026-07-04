/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.app.starline.utils;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Utility SHA-256 — sesuai kolom password di tabel users.
 * Password default semua user di DB: "admin123"
 *
 * Cara pakai:
 *   String hash = HashUtil.sha256("admin123");
 *   // → 240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9
 */
public class HashUtil {

    /**
     * Hash string ke SHA-256 hex lowercase.
     * @param input  plain text password
     * @return       hex string 64 karakter
     */
    public static String sha256(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(input.getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException | java.io.UnsupportedEncodingException e) {
            throw new RuntimeException("SHA-256 tidak tersedia: " + e.getMessage(), e);
        }
    }

    /**
     * Verifikasi password plain text dengan hash tersimpan.
     * @param plain      password input dari user
     * @param storedHash hash dari database
     */
    public static boolean verify(String plain, String storedHash) {
        return sha256(plain).equals(storedHash);
    }

    private HashUtil() {}
}