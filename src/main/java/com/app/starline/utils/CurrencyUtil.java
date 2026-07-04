/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.app.starline.utils;

import java.text.NumberFormat;
import java.util.Locale;

/**
 * Format angka ke Rupiah Indonesia.
 *
 * Cara pakai:
 *   CurrencyUtil.format(3800.00)   → "Rp 3.800"
 *   CurrencyUtil.format(28000.00)  → "Rp 28.000"
 */
public class CurrencyUtil {

    private static final Locale LOCALE_ID = new Locale("id", "ID");

    /** Format angka ke "Rp 1.000.000" */
    public static String format(double amount) {
        NumberFormat nf = NumberFormat.getCurrencyInstance(LOCALE_ID);
        nf.setMaximumFractionDigits(0);
        return nf.format(amount).replace(",00", "");
    }

    /** Format angka ke "Rp 1.000.000" dari long */
    public static String format(long amount) {
        return format((double) amount);
    }

    /** Format angka ke "Rp 1.000.000" dari java.math.BigDecimal */
    public static String format(java.math.BigDecimal amount) {
        return amount == null ? "Rp 0" : format(amount.doubleValue());
    }

        /**
     * Format angka ke string input field: "14000" → "14.000"
     * Pakai titik sebagai pemisah ribuan (konsisten locale id_ID), TANPA "Rp".
     * Dipakai untuk mengisi txtHargaBeli/txtHargaJual di form input.
     */
    public static String formatInput(java.math.BigDecimal amount) {
        if (amount == null) return "0";
        NumberFormat nf = NumberFormat.getNumberInstance(LOCALE_ID);
        nf.setMaximumFractionDigits(0);
        nf.setGroupingUsed(true);
        return nf.format(amount);
    }

    public static String formatInput(double amount) {
        return formatInput(java.math.BigDecimal.valueOf(amount));
    }

    /**
     * Parse string harga dari field input ke BigDecimal.
     * Handles semua format yang mungkin diketik user:
     *   "14000"     → 14000  (angka biasa)
     *   "14.000"    → 14000  (titik sebagai ribuan — locale id_ID, format baku app ini)
     *   "14,000"    → 14000  (koma sebagai ribuan — locale en_US)
     *   "14.000,50" → 14000  (titik ribuan + koma desimal — format id_ID lengkap)
     *   "14,000.50" → 14000  (koma ribuan + titik desimal — format en_US)
     * Return null jika tidak bisa di-parse (bukan angka valid).
     */
    public static java.math.BigDecimal parse(String text) {
        if (text == null || text.trim().isEmpty()) return java.math.BigDecimal.ZERO;
        String s = text.trim();
        // Hapus prefix "Rp" dan spasi jika ada
        s = s.replaceAll("^[Rp.,\\s]+(?=[0-9])", "").trim();
        if (s.isEmpty()) return java.math.BigDecimal.ZERO;

        // Deteksi format: cek apakah ada KEDUANYA titik dan koma
        boolean adaTitik = s.contains(".");
        boolean adaKoma  = s.contains(",");

        if (adaTitik && adaKoma) {
            // Format campuran: tentukan mana desimal (yang terakhir)
            int posTitik = s.lastIndexOf('.');
            int posKoma  = s.lastIndexOf(',');
            if (posKoma > posTitik) {
                // "14.000,50" → titik=ribuan, koma=desimal
                s = s.replace(".", "").replace(",", ".");
            } else {
                // "14,000.50" → koma=ribuan, titik=desimal
                s = s.replace(",", "");
            }
        } else if (adaTitik && !adaKoma) {
            // Hanya titik: bisa ribuan ("14.000") atau desimal ("14.5")
            // Jika ada tepat 3 digit setelah titik terakhir → ribuan
            String[] parts = s.split("\\.");
            if (parts.length > 1 && parts[parts.length - 1].length() == 3) {
                s = s.replace(".", ""); // titik = ribuan
            }
            // else: titik = desimal, biarkan apa adanya
        } else if (!adaTitik && adaKoma) {
            // Hanya koma: bisa ribuan ("14,000") atau desimal ("14,5")
            String[] parts = s.split(",");
            if (parts.length > 1 && parts[parts.length - 1].length() == 3) {
                s = s.replace(",", ""); // koma = ribuan
            } else {
                s = s.replace(",", "."); // koma = desimal
            }
        }
        // Sekarang s berformat plain number ("14000" atau "14000.50")
        try {
            return new java.math.BigDecimal(s);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /**
     * Pasang live-format ribuan pada JTextField — titik pemisah muncul
     * LANGSUNG saat user mengetik, tanpa perlu pindah kolom / tekan Enter.
     *
     * Cara pakai:
     *   CurrencyUtil.attachLiveFormat(txtHargaBeli);
     *   CurrencyUtil.attachLiveFormat(txtDiskon);
     *   CurrencyUtil.attachLiveFormat(txtBayar);
     *
     * Implementasi: DocumentListener → SwingUtilities.invokeLater
     *   • Strip semua karakter bukan digit dari input
     *   • Format ulang dengan titik ribuan (locale id_ID)
     *   • Caret selalu di akhir (field numerik kanan)
     *   • Focus gained → select-all untuk mudah ditimpa
     *
     * Compatible dengan parseNominal() / CurrencyUtil.parse():
     *   keduanya sudah handle "14.000" → 14000 dengan benar.
     */
    public static void attachLiveFormat(javax.swing.JTextField field) {
        final boolean[] isFormatting = {false};

        field.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override public void insertUpdate(javax.swing.event.DocumentEvent e) { doFormat(); }
            @Override public void removeUpdate(javax.swing.event.DocumentEvent e) { doFormat(); }
            @Override public void changedUpdate(javax.swing.event.DocumentEvent e) {}

            private void doFormat() {
                if (isFormatting[0]) return;
                javax.swing.SwingUtilities.invokeLater(() -> {
                    if (isFormatting[0]) return;
                    isFormatting[0] = true;
                    try {
                        // Ambil hanya digit
                        String digits = field.getText().replaceAll("[^0-9]", "");
                        if (digits.isEmpty()) { field.setText(""); return; }
                        // Hapus leading zero kecuali jika hanya "0"
                        digits = digits.replaceFirst("^0+(?!$)", "");
                        long val = Long.parseLong(digits);
                        java.text.NumberFormat nf =
                            java.text.NumberFormat.getNumberInstance(LOCALE_ID);
                        nf.setGroupingUsed(true);
                        nf.setMaximumFractionDigits(0);
                        String formatted = nf.format(val);
                        field.setText(formatted);
                        field.setCaretPosition(formatted.length());
                    } catch (Exception ex) {
                        // abaikan jika parse gagal
                    } finally {
                        isFormatting[0] = false;
                    }
                });
            }
        });

        // Select-all saat dapat fokus — mudah ditimpa tanpa hapus manual
        field.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusGained(java.awt.event.FocusEvent e) {
                javax.swing.SwingUtilities.invokeLater(field::selectAll);
            }
        });
    }

    private CurrencyUtil() {}
}