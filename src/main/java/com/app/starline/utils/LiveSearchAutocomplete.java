package com.app.starline.utils;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Dropdown autocomplete live-search yang melayang di bawah sebuah JTextField,
 * tanpa mengubah layout/.form sama sekali (dipasang lewat JWindow terpisah,
 * posisinya dihitung dari getLocationOnScreen() milik field target).
 *
 * Dipakai di PenjualanForm: saat kasir mengetik nama/kode barang di
 * txtCariBarang, daftar barang yang cocok muncul di bawahnya. Klik salah
 * satu (atau navigasi dengan tombol atas/bawah + Enter) untuk memilih.
 *
 * Cara pakai:
 *   LiveSearchAutocomplete<Barang> ac = new LiveSearchAutocomplete<>(
 *       txtCariBarang,
 *       keyword -> PenjualanController.cariBarangList(keyword),
 *       barang -> barang.getKodeBarang() + "  —  " + barang.getNamaBarang()
 *                  + "  (Stok: " + barang.getStok() + ")",
 *       barangTerpilih -> { ...isi keranjang... }
 *   );
 */
public class LiveSearchAutocomplete<T> {

    private final JTextField field;
    private final Function<String, List<T>> searchFn;
    private final Function<T, String> displayFn;
    private final Consumer<T> onSelect;

    private final JWindow popup;
    private final DefaultListModel<T> listModel = new DefaultListModel<>();
    private final JList<T> list = new JList<>(listModel);

    public LiveSearchAutocomplete(JTextField field,
                                   Function<String, List<T>> searchFn,
                                   Function<T, String> displayFn,
                                   Consumer<T> onSelect) {
        this.field = field;
        this.searchFn = searchFn;
        this.displayFn = displayFn;
        this.onSelect = onSelect;

        Window owner = SwingUtilities.getWindowAncestor(field);
        this.popup = new JWindow(owner);
        setupPopup();
        wireField();
    }

    private void setupPopup() {
        list.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> l, Object value, int index,
                                                            boolean isSelected, boolean cellHasFocus) {
                JLabel lbl = (JLabel) super.getListCellRendererComponent(l, value, index, isSelected, cellHasFocus);
                @SuppressWarnings("unchecked")
                T item = (T) value;
                lbl.setText(displayFn.apply(item));
                lbl.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
                lbl.setBackground(isSelected ? new Color(207, 226, 255) : Color.WHITE);
                return lbl;
            }
        });
        list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        list.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                int idx = list.locationToIndex(e.getPoint());
                if (idx >= 0) pilih(listModel.getElementAt(idx));
            }
        });

        JScrollPane scroll = new JScrollPane(list,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(206, 212, 218)));
        popup.getContentPane().add(scroll);
        popup.setFocusableWindowState(false); // popup tidak boleh mengambil fokus dari field
    }

    private void wireField() {
        // Live search: tampilkan/perbarui popup setiap kali mengetik (debounce 200ms).
        Timer debounce = new Timer(200, e -> doSearch());
        debounce.setRepeats(false);

        field.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e)  { SwingUtilities.invokeLater(debounce::restart); }
            @Override public void removeUpdate(DocumentEvent e)  { SwingUtilities.invokeLater(debounce::restart); }
            @Override public void changedUpdate(DocumentEvent e) { SwingUtilities.invokeLater(debounce::restart); }
        });

        // Navigasi keyboard: atas/bawah untuk pindah pilihan, Enter untuk pilih,
        // Escape untuk menutup popup tanpa memilih apa pun.
        field.addKeyListener(new KeyAdapter() {
            @Override public void keyPressed(KeyEvent e) {
                if (!popup.isVisible()) return;
                int size = listModel.size();
                if (size == 0) return;
                int sel = list.getSelectedIndex();
                switch (e.getKeyCode()) {
                    case KeyEvent.VK_DOWN:
                        list.setSelectedIndex(Math.min(sel + 1, size - 1));
                        list.ensureIndexIsVisible(list.getSelectedIndex());
                        e.consume();
                        break;
                    case KeyEvent.VK_UP:
                        list.setSelectedIndex(Math.max(sel - 1, 0));
                        list.ensureIndexIsVisible(list.getSelectedIndex());
                        e.consume();
                        break;
                    case KeyEvent.VK_ENTER:
                        if (sel >= 0) {
                            pilih(listModel.getElementAt(sel));
                            e.consume();
                        }
                        break;
                    case KeyEvent.VK_ESCAPE:
                        sembunyikan();
                        break;
                    default:
                        // huruf/angka lain dibiarkan lewat ke field seperti biasa
                }
            }
        });

        field.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override public void focusLost(java.awt.event.FocusEvent e) {
                // Delay kecil agar klik pada item popup tetap terdaftar sebelum popup ditutup.
                Timer t = new Timer(150, ev -> {
                    if (!list.isFocusOwner()) sembunyikan();
                });
                t.setRepeats(false);
                t.start();
            }
        });
    }

    private void doSearch() {
        String keyword = field.getText().trim();
        if (keyword.isEmpty()) {
            sembunyikan();
            return;
        }
        List<T> hasil = searchFn.apply(keyword);
        listModel.clear();
        for (T item : hasil) listModel.addElement(item);

        if (listModel.isEmpty()) {
            sembunyikan();
            return;
        }
        if (listModel.size() > 0) list.setSelectedIndex(0);
        tampilkan();
    }

    private void tampilkan() {
        if (!field.isShowing()) return;
        Point loc = field.getLocationOnScreen();
        int width = Math.max(field.getWidth(), 280);
        int rowHeight = 30;
        int height = Math.min(listModel.size(), 6) * rowHeight + 4;
        popup.setBounds(loc.x, loc.y + field.getHeight(), width, height);
        popup.setVisible(true);
    }

    private void sembunyikan() {
        popup.setVisible(false);
    }

    private void pilih(T item) {
        sembunyikan();
        onSelect.accept(item);
    }
}
