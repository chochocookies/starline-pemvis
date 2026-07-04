package com.app.starline.utils;

import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.JTextComponent;
import java.util.function.Consumer;

/**
 * Helper untuk memasang "live search" (pencarian real-time) pada JTextField.
 *
 * Setiap kali user mengetik, callback dipanggil otomatis dengan keyword
 * terbaru — tidak perlu tombol "Cari" lagi. Memakai debounce kecil (default
 * 250ms) agar tidak membebani database dengan query di setiap keystroke saat
 * mengetik cepat; callback hanya dieksekusi setelah user berhenti mengetik
 * sejenak.
 *
 * Cara pakai (di constructor / wireExtraEvents() form manapun):
 *   LiveSearchUtil.attach(txtCari, keyword -> muatTabelDenganData(Controller.search(keyword)));
 *
 * Callback selalu dijalankan di Event Dispatch Thread, jadi aman langsung
 * memanggil setModel()/setText() pada komponen Swing dari dalamnya.
 */
public final class LiveSearchUtil {

    private static final int DEFAULT_DEBOUNCE_MS = 250;

    private LiveSearchUtil() {}

    /** Pasang live search dengan debounce default (250ms). */
    public static void attach(JTextComponent field, Consumer<String> onSearch) {
        attach(field, DEFAULT_DEBOUNCE_MS, onSearch);
    }

    /** Pasang live search dengan debounce kustom (ms). */
    public static void attach(JTextComponent field, int debounceMs, Consumer<String> onSearch) {
        Timer debounce = new Timer(debounceMs, e -> onSearch.accept(field.getText().trim()));
        debounce.setRepeats(false);

        field.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e)  { restart(); }
            @Override public void removeUpdate(DocumentEvent e)  { restart(); }
            @Override public void changedUpdate(DocumentEvent e) { restart(); }

            private void restart() {
                // restart() harus dipanggil dari EDT; DocumentListener pada
                // JTextField yang diisi via input pengguna sudah berjalan di EDT,
                // tapi kita jaga-jaga dengan invokeLater agar aman juga saat
                // setText() dipanggil dari kode lain.
                SwingUtilities.invokeLater(debounce::restart);
            }
        });
    }
}
