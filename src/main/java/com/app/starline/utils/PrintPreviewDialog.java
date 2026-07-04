package com.app.starline.utils;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.print.*;
import java.io.File;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * PrintPreviewDialog — Dialog pratinjau cetak modal sebelum Export PDF / Cetak.
 *
 * Cara pakai (dari LaporanForm):
 *   new PrintPreviewDialog(this, judulLaporan, subJudul, ringkasan, table, namaFile).tampilkan();
 *
 * Tombol tersedia:
 *   [Cetak Langsung]  → java.awt.print.PrinterJob
 *   [Export PDF]      → JFileChooser → PdfReportUtil.exportTable()
 *   [Tutup]           → tutup dialog tanpa aksi
 */
public class PrintPreviewDialog {

    private final JFrame parent;
    private final String judulLaporan;
    private final String subJudul;
    private final String ringkasan;
    private final JTable sumberTable;
    private final String namaFileDefault;

    public PrintPreviewDialog(JFrame parent, String judulLaporan, String subJudul,
                               String ringkasan, JTable sumberTable, String namaFileDefault) {
        this.parent          = parent;
        this.judulLaporan    = judulLaporan;
        this.subJudul        = subJudul;
        this.ringkasan       = ringkasan;
        this.sumberTable     = sumberTable;
        this.namaFileDefault = namaFileDefault;
    }

    /** Tampilkan dialog (blocking/modal). */
    public void tampilkan() {
        JDialog dialog = new JDialog(parent, "Pratinjau: " + judulLaporan, true);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.setLayout(new BorderLayout(8, 8));
        dialog.setSize(960, 680);
        dialog.setLocationRelativeTo(parent);

        // Panel preview (tengah) — simulasi kertas A4 landscape
        JPanel pnlPreview = buatPanelPreview();
        JScrollPane scrollPreview = new JScrollPane(pnlPreview);
        scrollPreview.setBackground(new Color(200, 200, 200));
        scrollPreview.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));

        // Toolbar bawah
        JPanel pnlToolbar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 10));
        pnlToolbar.setBackground(new Color(245, 246, 248));
        pnlToolbar.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(222, 226, 230)));

        JLabel lblInfo = new JLabel(
            "Periksa tampilan laporan sebelum menyimpan atau mencetak.");
        lblInfo.setForeground(new Color(108, 117, 125));
        lblInfo.setFont(new Font("SansSerif", Font.PLAIN, 11));

        JButton btnCetak = new JButton("🖨  Cetak Langsung");
        btnCetak.setFocusPainted(false);
        btnCetak.addActionListener(e -> cetakLangsung(dialog));

        JButton btnExport = new JButton("💾  Export PDF");
        btnExport.setBackground(new Color(25, 135, 84));
        btnExport.setForeground(Color.WHITE);
        btnExport.setFocusPainted(false);
        btnExport.addActionListener(e -> {
            dialog.dispose();
            eksporKePdf();
        });

        JButton btnTutup = new JButton("Tutup");
        btnTutup.setFocusPainted(false);
        btnTutup.addActionListener(e -> dialog.dispose());

        JPanel pnlKiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 10));
        pnlKiri.setOpaque(false);
        pnlKiri.add(lblInfo);

        pnlToolbar.setLayout(new BorderLayout());
        pnlToolbar.add(pnlKiri, BorderLayout.WEST);
        JPanel pnlKanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 10));
        pnlKanan.setOpaque(false);
        pnlKanan.add(btnCetak);
        pnlKanan.add(btnExport);
        pnlKanan.add(btnTutup);
        pnlToolbar.add(pnlKanan, BorderLayout.EAST);

        dialog.add(scrollPreview, BorderLayout.CENTER);
        dialog.add(pnlToolbar, BorderLayout.SOUTH);
        dialog.setVisible(true);   // blocking
    }

    // ====================================================================
    //  Build panel preview kertas
    // ====================================================================
    private JPanel buatPanelPreview() {
        // Kertas putih A4 landscape ~840x550px
        JPanel kertas = new JPanel(new BorderLayout(0, 10));
        kertas.setBackground(Color.WHITE);
        kertas.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(180, 180, 180), 1),
            BorderFactory.createEmptyBorder(22, 28, 22, 28)
        ));
        kertas.setPreferredSize(new Dimension(870, 580));

        // Header teks laporan
        JPanel pnlInfo = new JPanel();
        pnlInfo.setLayout(new BoxLayout(pnlInfo, BoxLayout.Y_AXIS));
        pnlInfo.setBackground(Color.WHITE);

        JLabel lblApp = new JLabel("Starline — Smart Retail Management System");
        lblApp.setFont(new Font("SansSerif", Font.PLAIN, 9));
        lblApp.setForeground(new Color(108, 117, 125));

        JLabel lblJudul = new JLabel(judulLaporan);
        lblJudul.setFont(new Font("SansSerif", Font.BOLD, 15));
        lblJudul.setForeground(new Color(0, 84, 166));

        pnlInfo.add(lblApp);
        pnlInfo.add(Box.createVerticalStrut(3));
        pnlInfo.add(lblJudul);

        if (subJudul != null && !subJudul.trim().isEmpty()) {
            JLabel lblSub = new JLabel(subJudul);
            lblSub.setFont(new Font("SansSerif", Font.PLAIN, 10));
            lblSub.setForeground(new Color(108, 117, 125));
            pnlInfo.add(lblSub);
        }

        JLabel lblWaktu = new JLabel("Dicetak: " +
            LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")));
        lblWaktu.setFont(new Font("SansSerif", Font.PLAIN, 9));
        lblWaktu.setForeground(new Color(108, 117, 125));
        pnlInfo.add(Box.createVerticalStrut(3));
        pnlInfo.add(lblWaktu);

        // Snapshot tabel (read-only)
        JTable snapshotTbl = buatSnapshotTabel();
        JScrollPane scrollTbl = new JScrollPane(snapshotTbl);
        scrollTbl.setBorder(BorderFactory.createLineBorder(new Color(222, 226, 230)));

        // Ringkasan bawah
        JPanel pnlBottom = new JPanel(new BorderLayout());
        pnlBottom.setBackground(Color.WHITE);
        if (ringkasan != null && !ringkasan.trim().isEmpty()) {
            JLabel lblRing = new JLabel(ringkasan);
            lblRing.setFont(new Font("SansSerif", Font.BOLD, 11));
            lblRing.setForeground(new Color(0, 84, 166));
            lblRing.setBorder(BorderFactory.createEmptyBorder(6, 0, 0, 0));
            pnlBottom.add(lblRing, BorderLayout.NORTH);
        }

        kertas.add(pnlInfo,   BorderLayout.NORTH);
        kertas.add(scrollTbl, BorderLayout.CENTER);
        kertas.add(pnlBottom, BorderLayout.SOUTH);

        // Bungkus dengan background abu "meja" di sekitar kertas
        JPanel outer = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 20));
        outer.setBackground(new Color(190, 190, 195));
        outer.add(kertas);
        return outer;
    }

    /** Salin data dari JTable sumber ke JTable baru (read-only, tampilan preview). */
    private JTable buatSnapshotTabel() {
        int cols = sumberTable.getColumnCount();
        String[] headers = new String[cols];
        for (int c = 0; c < cols; c++) headers[c] = sumberTable.getColumnName(c);

        DefaultTableModel model = new DefaultTableModel(headers, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        int rows = sumberTable.getRowCount();
        for (int r = 0; r < rows; r++) {
            Object[] row = new Object[cols];
            for (int c = 0; c < cols; c++) {
                int modelRow = sumberTable.convertRowIndexToModel(r);
                Object v = sumberTable.getModel().getValueAt(modelRow, c);
                row[c] = v != null ? v.toString() : "-";
            }
            model.addRow(row);
        }

        JTable tbl = new JTable(model);
        tbl.setRowHeight(20);
        tbl.setFont(new Font("SansSerif", Font.PLAIN, 10));
        tbl.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 10));
        tbl.getTableHeader().setBackground(new Color(0, 84, 166));
        tbl.getTableHeader().setForeground(Color.WHITE);
        tbl.setGridColor(new Color(222, 226, 230));
        tbl.setShowGrid(true);
        tbl.setIntercellSpacing(new Dimension(1, 1));
        return tbl;
    }

    // ====================================================================
    //  Cetak langsung ke printer (java.awt.print)
    // ====================================================================
    private void cetakLangsung(JDialog dialog) {
        PrinterJob job = PrinterJob.getPrinterJob();
        PageFormat pf  = job.defaultPage();
        pf.setOrientation(PageFormat.LANDSCAPE);

        JTable snapshotUtk = buatSnapshotTabel();
        job.setPrintable((g, pageFormat, pageIndex) -> {
            if (pageIndex > 0) return Printable.NO_SUCH_PAGE;
            Graphics2D g2 = (Graphics2D) g;
            g2.translate(pageFormat.getImageableX(), pageFormat.getImageableY());
            double sw = pageFormat.getImageableWidth()  / snapshotUtk.getWidth();
            double sh = pageFormat.getImageableHeight() / snapshotUtk.getHeight();
            double scale = Math.min(sw, sh);
            g2.scale(scale, scale);
            snapshotUtk.print(g2);
            return Printable.PAGE_EXISTS;
        }, pf);

        if (job.printDialog()) {
            try {
                job.print();
                JOptionPane.showMessageDialog(dialog,
                    "Dokumen berhasil dikirim ke printer.",
                    "Cetak Berhasil", JOptionPane.INFORMATION_MESSAGE);
            } catch (PrinterException ex) {
                JOptionPane.showMessageDialog(dialog,
                    "Gagal mencetak: " + ex.getMessage(),
                    "Error Cetak", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // ====================================================================
    //  Export ke PDF via PdfReportUtil
    // ====================================================================
    private void eksporKePdf() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Simpan Laporan PDF — " + judulLaporan);
        chooser.setSelectedFile(new File(namaFileDefault + ".pdf"));
        chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
            "PDF Document (*.pdf)", "pdf"));

        int pilihan = chooser.showSaveDialog(parent);
        if (pilihan != JFileChooser.APPROVE_OPTION) return;

        File target = chooser.getSelectedFile();
        if (!target.getName().toLowerCase().endsWith(".pdf"))
            target = new File(target.getParentFile(), target.getName() + ".pdf");

        PdfReportUtil.HasilExport hasil =
            PdfReportUtil.exportTable(judulLaporan, subJudul, ringkasan, sumberTable, target);

        if (hasil.success) {
            final File finalTarget = target;
            int buka = JOptionPane.showConfirmDialog(parent,
                "Laporan berhasil disimpan ke:\n" + hasil.filePath
                    + "\n\nBuka file sekarang?",
                "Export Berhasil", JOptionPane.YES_NO_OPTION,
                JOptionPane.INFORMATION_MESSAGE);
            if (buka == JOptionPane.YES_OPTION) {
                try { Desktop.getDesktop().open(finalTarget); }
                catch (Exception ex) {
                    JOptionPane.showMessageDialog(parent,
                        "Tidak bisa membuka otomatis.\nBuka manual di:\n" + hasil.filePath,
                        "Info", JOptionPane.INFORMATION_MESSAGE);
                }
            }
        } else {
            JOptionPane.showMessageDialog(parent, hasil.message,
                "Export Gagal", JOptionPane.ERROR_MESSAGE);
        }
    }
}
