package com.app.starline.view.component;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.HashMap;
import java.util.Map;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;

/**
 * StatusBadge — render teks status (SELESAI, BATAL, AKTIF, HABIS, dst) sebagai
 * pill berwarna di dalam JTable, meniru gaya badge pada mockup HTML (chip
 * rounded dengan warna latar lembut + teks tegas).
 *
 * Cara pakai pada form manapun:
 *
 *   StatusBadge renderer = new StatusBadge();
 *   renderer.map("SELESAI", StatusBadge.HIJAU);
 *   renderer.map("BATAL",   StatusBadge.MERAH);
 *   renderer.map("PENDING", StatusBadge.KUNING);
 *   tblPenjualan.getColumnModel().getColumn(8).setCellRenderer(renderer);
 *
 * Atau pakai preset siap pakai:
 *   tblUser.getColumnModel().getColumn(4).setCellRenderer(StatusBadge.presetAktifNonAktif());
 *
 * @author ekoAryanto
 */
public class StatusBadge extends DefaultTableCellRenderer {

    /** Palet warna siap pakai, senada dengan mockup (latar lembut + teks tegas). */
    public static final Palette HIJAU  = new Palette(new Color(0xEA, 0xF3, 0xDE), new Color(0x27, 0x50, 0x0A));
    public static final Palette MERAH  = new Palette(new Color(0xFC, 0xEB, 0xEB), new Color(0x79, 0x1F, 0x1F));
    public static final Palette KUNING = new Palette(new Color(0xFA, 0xEE, 0xDA), new Color(0x63, 0x38, 0x06));
    public static final Palette BIRU   = new Palette(new Color(0xE6, 0xF1, 0xFB), new Color(0x0C, 0x44, 0x7C));
    public static final Palette UNGU   = new Palette(new Color(0xF5, 0xEA, 0xF9), new Color(0x6B, 0x1F, 0x9C));
    public static final Palette ABU    = new Palette(new Color(0xF1, 0xF3, 0xF5), new Color(0x49, 0x50, 0x57));
    /** Merah solid (untuk status HABIS — lebih tegas daripada MERAH lembut). */
    public static final Palette MERAH_SOLID = new Palette(new Color(0xDC, 0x35, 0x45), Color.WHITE);

    private final Map<String, Palette> warna = new HashMap<>();
    private Palette tampilanSaatIni = ABU;

    public StatusBadge() {
        setOpaque(false);
        setHorizontalAlignment(SwingConstants.CENTER);
        setFont(getFont() != null ? getFont().deriveFont(Font.BOLD, 11f)
                : new Font("SansSerif", Font.BOLD, 11));
        setBorder(new EmptyBorder(3, 4, 3, 4));
    }

    /** Daftarkan warna untuk satu nilai status (case-insensitive). */
    public StatusBadge map(String nilaiStatus, Palette palette) {
        warna.put(nilaiStatus.trim().toUpperCase(), palette);
        return this;
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value,
            boolean isSelected, boolean hasFocus, int row, int column) {
        super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

        String teks = value != null ? value.toString().trim() : "";
        setText(teks);

        Palette p = warna.getOrDefault(teks.toUpperCase(), ABU);
        tampilanSaatIni = p;
        setForeground(p.teks);

        // Saat baris terpilih, biarkan background sel tetap mengikuti seleksi
        // tabel; jika tidak, ikuti pola zebra (selang-seling) agar konsisten
        // dengan kolom lain yang sudah memakai TableRenderer.terapkanZebra().
        if (isSelected) {
            setBackground(table.getSelectionBackground());
        } else {
            setBackground(row % 2 == 0
                    ? com.app.starline.view.component.TableRenderer.WARNA_BARIS_GANJIL
                    : com.app.starline.view.component.TableRenderer.WARNA_BARIS_GENAP);
        }

        return this;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Sel transparan (setOpaque(false)) sehingga warna latar sel harus
        // dilukis manual dulu di sini — mengikuti warna zebra/seleksi yang
        // sudah diset ke setBackground() pada getTableCellRendererComponent().
        g2.setColor(getBackground());
        g2.fillRect(0, 0, getWidth(), getHeight());

        if (getText() != null && !getText().isEmpty()) {
            // Pill background mengikuti ukuran teks, bukan memenuhi sel penuh,
            // agar tampil seperti "chip" pada mockup, bukan blok warna penuh.
            java.awt.FontMetrics fm = g2.getFontMetrics(getFont());
            int textWidth = fm.stringWidth(getText());
            int pillWidth = Math.min(getWidth() - 4, textWidth + 18);
            int pillHeight = Math.min(getHeight() - 4, fm.getHeight() + 4);
            int x = (getWidth() - pillWidth) / 2;
            int y = (getHeight() - pillHeight) / 2;

            g2.setColor(tampilanSaatIni.latar);
            g2.fillRoundRect(x, y, pillWidth, pillHeight, pillHeight, pillHeight);
        }
        g2.dispose();

        super.paintComponent(g);
    }

    // ====================================================================
    //  Preset siap pakai untuk kasus umum
    // ====================================================================

    public static StatusBadge presetTransaksi() {
        return new StatusBadge()
                .map("SELESAI", HIJAU)
                .map("BATAL", MERAH)
                .map("PENDING", KUNING);
    }

    public static StatusBadge presetAktifNonAktif() {
        return new StatusBadge()
                .map("AKTIF", HIJAU)
                .map("NON-AKTIF", MERAH)
                .map("CUTI", KUNING)
                .map("RESIGN", MERAH);
    }

    public static StatusBadge presetStokSrms() {
        return new StatusBadge()
                .map("HABIS", MERAH_SOLID)
                .map("KRITIS", MERAH)
                .map("RENDAH", KUNING)
                .map("AMAN", HIJAU);
    }

    public static StatusBadge presetRole() {
        return new StatusBadge()
                .map("ADMIN", BIRU)
                .map("SUPERVISOR", UNGU)
                .map("KASIR", HIJAU)
                .map("STAFF GUDANG", KUNING);
    }

    /** Pasangan warna latar (lembut) + warna teks (tegas) untuk satu status. */
    public static final class Palette {
        public final Color latar;
        public final Color teks;
        public Palette(Color latar, Color teks) {
            this.latar = latar;
            this.teks = teks;
        }
    }
}
