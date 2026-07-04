package com.app.starline.view.component;

import java.awt.Color;
import java.awt.Component;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;

/**
 * TableRenderer — kumpulan helper styling JTable agar konsisten dengan mockup
 * referensi (baris zebra/selang-seling, kolom angka rata kanan, warna teks
 * untuk nilai stok kritis).
 *
 * Tidak menggantikan TableCellRenderer khusus seperti {@link StatusBadge};
 * dipakai bersamaan — pasang zebra striping dulu via {@link #terapkanZebra},
 * baru pasang renderer kolom spesifik (badge, rata kanan, dst) di atasnya.
 *
 * @author ekoAryanto
 */
public final class TableRenderer {

    /** Warna baris genap, senada dengan mockup (var(--color-background-secondary) ~ abu sangat muda). */
    public static final Color WARNA_BARIS_GENAP = new Color(0xF5, 0xF6, 0xF8);
    public static final Color WARNA_BARIS_GANJIL = Color.WHITE;
    public static final Color WARNA_SELEKSI = new Color(0xE6, 0xF1, 0xFB);
    public static final Color WARNA_SELEKSI_TEKS = new Color(0x0C, 0x44, 0x7C);

    public static final Color MERAH_KRITIS = new Color(0xDC, 0x35, 0x45);
    public static final Color KUNING_RENDAH = new Color(0xB8, 0x99, 0x00);
    public static final Color HIJAU_AMAN = new Color(0x19, 0x87, 0x54);

    private TableRenderer() {}

    /**
     * Pasang baris belang-belang (zebar striping) + warna seleksi senada tema
     * biru aplikasi, mengikuti tampilan tabel pada seluruh mockup referensi.
     * Aman dipanggil ulang setiap kali setModel() dipanggil (mis. saat
     * refresh data), karena hanya memasang DefaultTableCellRenderer baru.
     */
    public static void terapkanZebra(JTable table) {
        table.setSelectionBackground(WARNA_SELEKSI);
        table.setSelectionForeground(WARNA_SELEKSI_TEKS);
        table.setShowGrid(false);
        table.setIntercellSpacing(new java.awt.Dimension(0, 0));

        DefaultTableCellRenderer zebra = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? WARNA_BARIS_GANJIL : WARNA_BARIS_GENAP);
                    c.setForeground(Color.DARK_GRAY);
                }
                return c;
            }
        };

        for (int i = 0; i < table.getColumnModel().getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(zebra);
        }
    }

    /** Renderer angka/teks rata kanan, tetap mempertahankan warna baris zebra. */
    public static DefaultTableCellRenderer rataKanan() {
        return new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setHorizontalAlignment(SwingConstants.RIGHT);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? WARNA_BARIS_GANJIL : WARNA_BARIS_GENAP);
                }
                return c;
            }
        };
    }

    /**
     * Renderer kolom angka stok: rata kanan + warna kondisional berdasarkan
     * perbandingan terhadap stok minimum (meniru highlight merah/kuning/hijau
     * pada mockup srms_mockup_stokform & srms_mockup_barangform).
     *
     * @param ambilStokMinimum fungsi yang mengembalikan stok minimum untuk baris
     *                          tertentu (model row index), dipanggil setiap render.
     */
    public static DefaultTableCellRenderer kolomStok(java.util.function.IntUnaryOperator ambilStokMinimum) {
        return new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setHorizontalAlignment(SwingConstants.RIGHT);

                int modelRow = table.convertRowIndexToModel(row);
                int stok = (value instanceof Integer) ? (Integer) value : 0;
                int stokMin = ambilStokMinimum.applyAsInt(modelRow);

                if (!isSelected) {
                    setBackground(row % 2 == 0 ? WARNA_BARIS_GANJIL : WARNA_BARIS_GENAP);
                    if (stok <= 0 || stok <= stokMin) {
                        setForeground(MERAH_KRITIS);
                        setFont(getFont().deriveFont(java.awt.Font.BOLD));
                    } else if (stok <= stokMin * 2) {
                        setForeground(KUNING_RENDAH);
                        setFont(getFont().deriveFont(java.awt.Font.PLAIN));
                    } else {
                        setForeground(HIJAU_AMAN);
                        setFont(getFont().deriveFont(java.awt.Font.PLAIN));
                    }
                }
                return c;
            }
        };
    }

    /**
     * Klasifikasi status stok 4-tingkat sesuai mockup:
     * HABIS (stok=0) → KRITIS (stok≤min) → RENDAH (stok≤2×min) → AMAN.
     */
    public static String statusStok(int stok, int stokMinimum) {
        if (stok <= 0) return "HABIS";
        if (stok <= stokMinimum) return "KRITIS";
        if (stok <= stokMinimum * 2) return "RENDAH";
        return "AMAN";
    }
}
