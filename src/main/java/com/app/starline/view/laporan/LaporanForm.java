/*
 * Starline SRMS — LaporanForm.java
 * VERSI SINKRON: semua komponen tab dipindah ke initComponents() (GEN section)
 * agar tab Design NetBeans menampilkan tampilan lengkap.
 */
package com.app.starline.view.laporan;

import com.app.starline.dao.LaporanDAO;
import com.app.starline.utils.CurrencyUtil;
import com.app.starline.utils.IconUtil;
import com.app.starline.utils.PrintPreviewDialog;

import com.toedter.calendar.JDateChooser;
import java.awt.Color;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.List;
import javax.swing.table.DefaultTableModel;

/**
 * LaporanForm — Laporan Penjualan, Pembelian, Barang Terlaris, dan Stok Rendah.
 *
 * ATURAN .form:
 *   • initComponents() → JANGAN diedit manual.
 *   • setupInitialDates(), applyIcons(), muat*(), exportTabKePdf() → di luar GEN section, aman.
 *
 * @author ekoAryanto
 */
public class LaporanForm extends javax.swing.JFrame {

    private static final DateTimeFormatter FMT_DB = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public LaporanForm() {
        initComponents();

        // Jangan biarkan error DAO/icon membuat form gagal dibuka di Dashboard
        // atau gagal tampil di NetBeans Design.
        safeRun("konfigurasi tanggal", () -> konfigurasiDateChooser(), false);
        safeRun("memasang icon laporan", () -> applyIcons(), false);
        setupInitialDates();

        // Saat dibuka di NetBeans Design, cukup render komponen GUI.
        // Saat runtime, data laporan tetap dimuat.
        if (!java.beans.Beans.isDesignTime()) {
            muatSemuaTab();
        }

        setLocationRelativeTo(null);
    }

    /** Jalankan proses tambahan tanpa menjatuhkan form jika terjadi error runtime. */
    private void safeRun(String proses, Runnable aksi, boolean tampilkanPesan) {
        try {
            aksi.run();
        } catch (Throwable ex) {
            System.err.println("[LaporanForm] Gagal " + proses + ": " + ex.getMessage());
            if (tampilkanPesan) {
                javax.swing.JOptionPane.showMessageDialog(this,
                    "Gagal " + proses + ".\n" + ex.getMessage(),
                    "Laporan", javax.swing.JOptionPane.WARNING_MESSAGE);
            }
        }
    }


    // ====================================================================
    //  Setup (di luar GEN section)
    // ====================================================================
    private void applyIcons() {
        // Icon header laporan (getWhite: pnlHeader latar biru gelap, icon polos akan tenggelam)
        lblIconHeader.setIcon(IconUtil.getWhite("icon-laporan", 22, 22));
        lblIconHeader.setText(null);

        // Icon tombol Cetak: icon di kiri, teks di kanan (getWhite: tombol export latar hijau gelap)
        javax.swing.Icon ikonCetak = IconUtil.getWhite("icon-print", 16, 16);
        for (javax.swing.JButton btn : new javax.swing.JButton[]{
                btnExportPenjualan, btnExportPembelian,
                btnExportTerlaris, btnExportStokRendah}) {
            btn.setIcon(ikonCetak);
            btn.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
            btn.setIconTextGap(6);
        }
    }

    /**
     * Konfigurasi tambahan untuk JDateChooser (JCalendar) yang TIDAK didukung
     * oleh NetBeans Form Editor (background & batas tanggal maksimal), jadi
     * harus dipasang di sini — setelah initComponents(), bukan di GEN section.
     * User klik ikon kalender → popup bulan, klik tanggal → field terisi.
     * Maksimal selisih tanggal divalidasi di btnTampil, bukan di sini.
     */
    private void konfigurasiDateChooser() {
        for (JDateChooser dc : new JDateChooser[]{
                txtDariPenjualan, txtSampaiPenjualan,
                txtDariPembelian, txtSampaiPembelian}) {
            dc.setBackground(Color.WHITE);
            // Batasi rentang: tidak boleh pilih tanggal masa depan
            dc.setMaxSelectableDate(new Date());
        }
    }

    private void setupInitialDates() {
        Date awalBulan = java.sql.Date.valueOf(LocalDate.now().withDayOfMonth(1));
        Date hari      = java.sql.Date.valueOf(LocalDate.now());
        txtDariPenjualan.setDate(awalBulan);
        txtSampaiPenjualan.setDate(hari);
        txtDariPembelian.setDate(awalBulan);
        txtSampaiPembelian.setDate(hari);
    }

    // ====================================================================
    //  Action handlers (di luar GEN section)
    // ====================================================================
    private void btnTampilPenjualanActionPerformed(java.awt.event.ActionEvent evt) {
        if (!validasiRentang(txtDariPenjualan, txtSampaiPenjualan)) return;
        safeRun("memuat laporan penjualan", () -> muatPenjualan(), true);
    }

    private void btnResetPenjualanActionPerformed(java.awt.event.ActionEvent evt) {
        txtDariPenjualan.setDate(java.sql.Date.valueOf(LocalDate.now().withDayOfMonth(1)));
        txtSampaiPenjualan.setDate(java.sql.Date.valueOf(LocalDate.now()));
        safeRun("memuat laporan penjualan", () -> muatPenjualan(), true);
    }

    private void btnExportPenjualanActionPerformed(java.awt.event.ActionEvent evt) {
        exportTabKePdf(
            "Laporan Penjualan",
            "Periode: " + nilaiField(txtDariPenjualan) + " s/d " + nilaiField(txtSampaiPenjualan),
            lblRingkasanPenjualan.getText(),
            tblPenjualan,
            "laporan-penjualan"
        );
    }

    private void btnTampilPembelianActionPerformed(java.awt.event.ActionEvent evt) {
        if (!validasiRentang(txtDariPembelian, txtSampaiPembelian)) return;
        safeRun("memuat laporan pembelian", () -> muatPembelian(), true);
    }

    private void btnResetPembelianActionPerformed(java.awt.event.ActionEvent evt) {
        txtDariPembelian.setDate(java.sql.Date.valueOf(LocalDate.now().withDayOfMonth(1)));
        txtSampaiPembelian.setDate(java.sql.Date.valueOf(LocalDate.now()));
        safeRun("memuat laporan pembelian", () -> muatPembelian(), true);
    }

    private void btnExportPembelianActionPerformed(java.awt.event.ActionEvent evt) {
        exportTabKePdf(
            "Laporan Pembelian",
            "Periode: " + nilaiField(txtDariPembelian) + " s/d " + nilaiField(txtSampaiPembelian),
            lblRingkasanPembelian.getText(),
            tblPembelian,
            "laporan-pembelian"
        );
    }

    private void btnRefreshTerlaris1ActionPerformed(java.awt.event.ActionEvent evt) {
        safeRun("memuat barang terlaris", () -> muatTerlaris(), true);
    }

    private void btnExportTerlarisActionPerformed(java.awt.event.ActionEvent evt) {
        exportTabKePdf(
            "Laporan Barang Terlaris",
            "Diurutkan berdasarkan total qty terjual",
            null, tblTerlaris, "laporan-barang-terlaris"
        );
    }

    private void btnRefreshStokRendahActionPerformed(java.awt.event.ActionEvent evt) {
        safeRun("memuat stok rendah", () -> muatStokRendah(), true);
    }

    private void btnExportStokRendahActionPerformed(java.awt.event.ActionEvent evt) {
        exportTabKePdf(
            "Laporan Stok Rendah",
            "Barang dengan stok \u2264 stok minimum",
            null, tblStokRendah, "laporan-stok-rendah"
        );
    }

    // ====================================================================
    //  Export
    // ====================================================================
    private void exportTabKePdf(String judulLaporan, String subJudul, String ringkasan,
                                  javax.swing.JTable table, String namaFileDefault) {
        new PrintPreviewDialog(this, judulLaporan, subJudul, ringkasan, table, namaFileDefault)
            .tampilkan();
    }

    // ====================================================================
    //  Data loading (di luar GEN section)
    // ====================================================================
    /**
     * Validasi rentang tanggal:
     * - Tanggal "dari" tidak boleh lebih dari "sampai"
     * - Selisih maksimal 30 hari
     * Return true jika valid, false + tampilkan pesan jika tidak valid.
     */
    private boolean validasiRentang(com.toedter.calendar.JDateChooser dari, com.toedter.calendar.JDateChooser sampai) {
        java.util.Date d1 = dari.getDate();
        java.util.Date d2 = sampai.getDate();
        
        if (d1 == null || d2 == null) {
            javax.swing.JOptionPane.showMessageDialog(this,
                "Pilih tanggal \"Dari\" dan \"s/d\" terlebih dahulu.",
                "Tanggal belum dipilih", javax.swing.JOptionPane.WARNING_MESSAGE);
            return false;
        }
        
        if (d1.after(d2)) {
            javax.swing.JOptionPane.showMessageDialog(this,
                "Tanggal \"Dari\" tidak boleh lebih besar dari tanggal \"s/d\".",
                "Rentang tidak valid", javax.swing.JOptionPane.WARNING_MESSAGE);
            return false;
        }
        
        long selisihHari = (d2.getTime() - d1.getTime()) / (1000L * 60 * 60 * 24);
        if (selisihHari > 30) {
            javax.swing.JOptionPane.showMessageDialog(this,
                "Rentang tanggal maksimal 30 hari.\n"
                + "Selisih saat ini: " + selisihHari + " hari.\n"
                + "Silakan perkecil rentang tanggal.",
                "Rentang terlalu panjang", javax.swing.JOptionPane.WARNING_MESSAGE);
            return false;
        }
        
        return true;
    }


    private void muatSemuaTab() {
        safeRun("memuat laporan penjualan", () -> muatPenjualan(), false);
        safeRun("memuat laporan pembelian", () -> muatPembelian(), false);
        safeRun("memuat barang terlaris", () -> muatTerlaris(), false);
        safeRun("memuat stok rendah", () -> muatStokRendah(), false);
    }

    /** Baca nilai tanggal dari JDateChooser → format "yyyy-MM-dd" untuk query SQL. */
    private String nilaiField(JDateChooser f) {
        Date d = f.getDate();
        if (d == null) return null;
        return FMT_DB.format(d.toInstant()
            .atZone(java.time.ZoneId.systemDefault()).toLocalDate());
    }

    private void muatPenjualan() {
        String dari   = nilaiField(txtDariPenjualan);
        String sampai = nilaiField(txtSampaiPenjualan);
        List<Object[]> rows = LaporanDAO.getPenjualan(dari, sampai);

        DefaultTableModel model = (DefaultTableModel) tblPenjualan.getModel();
        model.setRowCount(0);
        for (Object[] r : rows) {
            r[5] = CurrencyUtil.format((BigDecimal) r[5]);
            r[6] = CurrencyUtil.format((BigDecimal) r[6]);
            r[7] = CurrencyUtil.format((BigDecimal) r[7]);
            model.addRow(r);
        }

        Object[] ring = LaporanDAO.getRingkasanPenjualan(dari, sampai);
        lblRingkasanPenjualan.setText(String.format(
            "  %d transaksi  |  Total Pendapatan: %s  |  Total Diskon: %s  |  Total Item: %s",
            ring[0],
            CurrencyUtil.format((BigDecimal) ring[1]),
            CurrencyUtil.format((BigDecimal) ring[2]),
            ring[3]
        ));
    }

    private void muatPembelian() {
        String dari   = nilaiField(txtDariPembelian);
        String sampai = nilaiField(txtSampaiPembelian);
        List<Object[]> rows = LaporanDAO.getPembelian(dari, sampai);

        DefaultTableModel model = (DefaultTableModel) tblPembelian.getModel();
        model.setRowCount(0);
        for (Object[] r : rows) {
            r[5] = CurrencyUtil.format((BigDecimal) r[5]);
            model.addRow(r);
        }

        Object[] ring = LaporanDAO.getRingkasanPembelian(dari, sampai);
        lblRingkasanPembelian.setText(String.format(
            "  %d transaksi  |  Total Pengeluaran: %s",
            ring[0], CurrencyUtil.format((BigDecimal) ring[1])
        ));
    }

    private void muatTerlaris() {
        List<Object[]> rows = LaporanDAO.getBarangTerlaris(0);
        DefaultTableModel model = (DefaultTableModel) tblTerlaris.getModel();
        model.setRowCount(0);
        for (Object[] r : rows) {
            r[5] = CurrencyUtil.format((BigDecimal) r[5]);
            model.addRow(r);
        }
        if (tblTerlaris.getColumnModel().getColumnCount() > 0)
            tblTerlaris.getColumnModel().getColumn(0).setMaxWidth(40);
    }

    private void muatStokRendah() {
        List<Object[]> rows = LaporanDAO.getStokRendah();
        DefaultTableModel model = (DefaultTableModel) tblStokRendah.getModel();
        model.setRowCount(0);
        for (Object[] r : rows) model.addRow(r);
    }

    // ====================================================================
    //  Generated Code — JANGAN diedit manual
    // ====================================================================
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlHeader = new javax.swing.JPanel();
        lblIconHeader = new javax.swing.JLabel();
        lblJudulHeader = new javax.swing.JLabel();
        tabPane = new javax.swing.JTabbedPane();

        // ---- Tab Penjualan
        pnlPenjualan = new javax.swing.JPanel();
        lblDariPenjualan = new javax.swing.JLabel();
        txtDariPenjualan = new com.toedter.calendar.JDateChooser();
        lblSdPenjualan = new javax.swing.JLabel();
        txtSampaiPenjualan = new com.toedter.calendar.JDateChooser();
        btnTampilPenjualan = new javax.swing.JButton();
        btnResetPenjualan = new javax.swing.JButton();
        btnExportPenjualan = new javax.swing.JButton();
        scrPenjualan = new javax.swing.JScrollPane();
        tblPenjualan = new javax.swing.JTable();
        lblRingkasanPenjualan = new javax.swing.JLabel();

        // ---- Tab Pembelian
        pnlPembelian = new javax.swing.JPanel();
        lblDariPembelian = new javax.swing.JLabel();
        txtDariPembelian = new com.toedter.calendar.JDateChooser();
        lblSdPembelian = new javax.swing.JLabel();
        txtSampaiPembelian = new com.toedter.calendar.JDateChooser();
        btnTampilPembelian = new javax.swing.JButton();
        btnResetPembelian = new javax.swing.JButton();
        btnExportPembelian = new javax.swing.JButton();
        scrPembelian = new javax.swing.JScrollPane();
        tblPembelian = new javax.swing.JTable();
        lblRingkasanPembelian = new javax.swing.JLabel();

        // ---- Tab Terlaris
        pnlTerlaris = new javax.swing.JPanel();
        lblJudulTerlaris = new javax.swing.JLabel();
        btnRefreshTerlaris1 = new javax.swing.JButton();
        btnExportTerlaris = new javax.swing.JButton();
        scrTerlaris = new javax.swing.JScrollPane();
        tblTerlaris = new javax.swing.JTable();

        // ---- Tab Stok Rendah
        pnlStokRendah = new javax.swing.JPanel();
        lblJudulStokRendah = new javax.swing.JLabel();
        btnRefreshStokRendah = new javax.swing.JButton();
        btnExportStokRendah = new javax.swing.JButton();
        scrStokRendah = new javax.swing.JScrollPane();
        tblStokRendah = new javax.swing.JTable();

        // ============================================================
        //  JFrame
        // ============================================================
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Starline - Laporan");
        setMinimumSize(new java.awt.Dimension(960, 620));

        // ============================================================
        //  pnlHeader
        // ============================================================
        pnlHeader.setBackground(new java.awt.Color(0, 84, 166));
        pnlHeader.setPreferredSize(new java.awt.Dimension(960, 56));
        pnlHeader.setMinimumSize(new java.awt.Dimension(200, 56));

        // Icon laporan: text dikosongkan di applyIcons(), di sini placeholder agar Design tab render
        lblIconHeader.setText("\u25CF");
        lblIconHeader.setForeground(new java.awt.Color(255, 255, 255));
        lblIconHeader.setOpaque(false);
        lblIconHeader.setPreferredSize(new java.awt.Dimension(24, 24));

        lblJudulHeader.setFont(new java.awt.Font("SansSerif", 1, 16));
        lblJudulHeader.setForeground(new java.awt.Color(255, 255, 255));
        lblJudulHeader.setText("Laporan");

        javax.swing.GroupLayout pnlHeaderLayout = new javax.swing.GroupLayout(pnlHeader);
        pnlHeader.setLayout(pnlHeaderLayout);
        pnlHeaderLayout.setHorizontalGroup(
            pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHeaderLayout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addComponent(lblIconHeader)
                .addGap(10, 10, 10)
                .addComponent(lblJudulHeader)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        pnlHeaderLayout.setVerticalGroup(
            pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
            .addComponent(lblIconHeader)
            .addComponent(lblJudulHeader)
        );

        // ============================================================
        //  Tab 0: Penjualan
        // ============================================================
        pnlPenjualan.setBackground(new java.awt.Color(255, 255, 255));

        lblDariPenjualan.setText("Dari:");

        txtDariPenjualan.setDateFormatString("yyyy-MM-dd");
        txtDariPenjualan.setPreferredSize(new java.awt.Dimension(130, 28));

        lblSdPenjualan.setText("s/d:");

        txtSampaiPenjualan.setDateFormatString("yyyy-MM-dd");
        txtSampaiPenjualan.setPreferredSize(new java.awt.Dimension(130, 28));

        btnTampilPenjualan.setText("Tampilkan");
        btnTampilPenjualan.setBackground(new java.awt.Color(0, 84, 166));
        btnTampilPenjualan.setForeground(new java.awt.Color(255, 255, 255));
        btnTampilPenjualan.setFocusPainted(false);
        btnTampilPenjualan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTampilPenjualanActionPerformed(evt);
            }
        });

        btnResetPenjualan.setText("Semua");
        btnResetPenjualan.setFocusPainted(false);
        btnResetPenjualan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnResetPenjualanActionPerformed(evt);
            }
        });

        btnExportPenjualan.setText("Cetak");
        btnExportPenjualan.setBackground(new java.awt.Color(25, 135, 84));
        btnExportPenjualan.setForeground(new java.awt.Color(255, 255, 255));
        btnExportPenjualan.setFocusPainted(false);
        btnExportPenjualan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnExportPenjualanActionPerformed(evt);
            }
        });

        tblPenjualan.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {},
            new String [] {"No. Transaksi","Tanggal","Kasir","Customer","Item","Total","Diskon","Grand Total","Metode","Status"}
        ) {
            boolean[] canEdit = new boolean [] {false,false,false,false,false,false,false,false,false,false};
            public boolean isCellEditable(int r, int c) { return canEdit[c]; }
        });
        tblPenjualan.setRowHeight(26);
        tblPenjualan.setSelectionBackground(new java.awt.Color(207, 226, 255));
        tblPenjualan.getTableHeader().setReorderingAllowed(false);
        scrPenjualan.setViewportView(tblPenjualan);

        lblRingkasanPenjualan.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 13));
        lblRingkasanPenjualan.setForeground(new java.awt.Color(0, 84, 166));
        lblRingkasanPenjualan.setText(" ");

        javax.swing.GroupLayout pnlPenjualanLayout = new javax.swing.GroupLayout(pnlPenjualan);
        pnlPenjualan.setLayout(pnlPenjualanLayout);
        pnlPenjualanLayout.setHorizontalGroup(
            pnlPenjualanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlPenjualanLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(pnlPenjualanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlPenjualanLayout.createSequentialGroup()
                        .addComponent(lblDariPenjualan)
                        .addGap(6, 6, 6)
                        .addComponent(txtDariPenjualan, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(6, 6, 6)
                        .addComponent(lblSdPenjualan)
                        .addGap(6, 6, 6)
                        .addComponent(txtSampaiPenjualan, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(6, 6, 6)
                        .addComponent(btnTampilPenjualan)
                        .addGap(6, 6, 6)
                        .addComponent(btnResetPenjualan)
                        .addGap(6, 6, 6)
                        .addComponent(btnExportPenjualan)
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addComponent(scrPenjualan)
                    .addComponent(lblRingkasanPenjualan, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(12, 12, 12))
        );
        pnlPenjualanLayout.setVerticalGroup(
            pnlPenjualanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlPenjualanLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(pnlPenjualanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblDariPenjualan)
                    .addComponent(txtDariPenjualan, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblSdPenjualan)
                    .addComponent(txtSampaiPenjualan, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnTampilPenjualan)
                    .addComponent(btnResetPenjualan)
                    .addComponent(btnExportPenjualan))
                .addGap(8, 8, 8)
                .addComponent(scrPenjualan, javax.swing.GroupLayout.DEFAULT_SIZE, 400, Short.MAX_VALUE)
                .addGap(8, 8, 8)
                .addComponent(lblRingkasanPenjualan)
                .addGap(12, 12, 12))
        );
        tabPane.addTab("Penjualan", pnlPenjualan);

        // ============================================================
        //  Tab 1: Pembelian
        // ============================================================
        pnlPembelian.setBackground(new java.awt.Color(255, 255, 255));

        lblDariPembelian.setText("Dari:");

        txtDariPembelian.setDateFormatString("yyyy-MM-dd");
        txtDariPembelian.setPreferredSize(new java.awt.Dimension(130, 28));

        lblSdPembelian.setText("s/d:");

        txtSampaiPembelian.setDateFormatString("yyyy-MM-dd");
        txtSampaiPembelian.setPreferredSize(new java.awt.Dimension(130, 28));

        btnTampilPembelian.setText("Tampilkan");
        btnTampilPembelian.setBackground(new java.awt.Color(0, 84, 166));
        btnTampilPembelian.setForeground(new java.awt.Color(255, 255, 255));
        btnTampilPembelian.setFocusPainted(false);
        btnTampilPembelian.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTampilPembelianActionPerformed(evt);
            }
        });

        btnResetPembelian.setText("Semua");
        btnResetPembelian.setFocusPainted(false);
        btnResetPembelian.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnResetPembelianActionPerformed(evt);
            }
        });

        btnExportPembelian.setText("Cetak");
        btnExportPembelian.setBackground(new java.awt.Color(25, 135, 84));
        btnExportPembelian.setForeground(new java.awt.Color(255, 255, 255));
        btnExportPembelian.setFocusPainted(false);
        btnExportPembelian.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnExportPembelianActionPerformed(evt);
            }
        });

        tblPembelian.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {},
            new String [] {"No. Pembelian","Tanggal","Petugas","Supplier","Item","Grand Total","Status"}
        ) {
            boolean[] canEdit = new boolean [] {false,false,false,false,false,false,false};
            public boolean isCellEditable(int r, int c) { return canEdit[c]; }
        });
        tblPembelian.setRowHeight(26);
        tblPembelian.setSelectionBackground(new java.awt.Color(207, 226, 255));
        tblPembelian.getTableHeader().setReorderingAllowed(false);
        scrPembelian.setViewportView(tblPembelian);

        lblRingkasanPembelian.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 13));
        lblRingkasanPembelian.setForeground(new java.awt.Color(0, 84, 166));
        lblRingkasanPembelian.setText(" ");

        javax.swing.GroupLayout pnlPembelianLayout = new javax.swing.GroupLayout(pnlPembelian);
        pnlPembelian.setLayout(pnlPembelianLayout);
        pnlPembelianLayout.setHorizontalGroup(
            pnlPembelianLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlPembelianLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(pnlPembelianLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlPembelianLayout.createSequentialGroup()
                        .addComponent(lblDariPembelian)
                        .addGap(6, 6, 6)
                        .addComponent(txtDariPembelian, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(6, 6, 6)
                        .addComponent(lblSdPembelian)
                        .addGap(6, 6, 6)
                        .addComponent(txtSampaiPembelian, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(6, 6, 6)
                        .addComponent(btnTampilPembelian)
                        .addGap(6, 6, 6)
                        .addComponent(btnResetPembelian)
                        .addGap(6, 6, 6)
                        .addComponent(btnExportPembelian)
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addComponent(scrPembelian)
                    .addComponent(lblRingkasanPembelian, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(12, 12, 12))
        );
        pnlPembelianLayout.setVerticalGroup(
            pnlPembelianLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlPembelianLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(pnlPembelianLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblDariPembelian)
                    .addComponent(txtDariPembelian, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblSdPembelian)
                    .addComponent(txtSampaiPembelian, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnTampilPembelian)
                    .addComponent(btnResetPembelian)
                    .addComponent(btnExportPembelian))
                .addGap(8, 8, 8)
                .addComponent(scrPembelian, javax.swing.GroupLayout.DEFAULT_SIZE, 400, Short.MAX_VALUE)
                .addGap(8, 8, 8)
                .addComponent(lblRingkasanPembelian)
                .addGap(12, 12, 12))
        );
        tabPane.addTab("Pembelian", pnlPembelian);

        // ============================================================
        //  Tab 2: Barang Terlaris
        // ============================================================
        pnlTerlaris.setBackground(new java.awt.Color(255, 255, 255));

        lblJudulTerlaris.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 13));
        lblJudulTerlaris.setText("Ranking Barang Terlaris (berdasarkan total qty terjual)");

        btnRefreshTerlaris1.setText("Refresh");
        btnRefreshTerlaris1.setBackground(new java.awt.Color(0, 84, 166));
        btnRefreshTerlaris1.setForeground(new java.awt.Color(255, 255, 255));
        btnRefreshTerlaris1.setFocusPainted(false);
        btnRefreshTerlaris1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRefreshTerlaris1ActionPerformed(evt);
            }
        });

        btnExportTerlaris.setText("Cetak");
        btnExportTerlaris.setBackground(new java.awt.Color(25, 135, 84));
        btnExportTerlaris.setForeground(new java.awt.Color(255, 255, 255));
        btnExportTerlaris.setFocusPainted(false);
        btnExportTerlaris.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnExportTerlarisActionPerformed(evt);
            }
        });

        tblTerlaris.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {},
            new String [] {"#","Kode","Nama Barang","Kategori","Total Qty","Total Omzet"}
        ) {
            boolean[] canEdit = new boolean [] {false,false,false,false,false,false};
            public boolean isCellEditable(int r, int c) { return canEdit[c]; }
        });
        tblTerlaris.setRowHeight(26);
        tblTerlaris.setSelectionBackground(new java.awt.Color(207, 226, 255));
        tblTerlaris.getTableHeader().setReorderingAllowed(false);
        scrTerlaris.setViewportView(tblTerlaris);

        javax.swing.GroupLayout pnlTerlarisLayout = new javax.swing.GroupLayout(pnlTerlaris);
        pnlTerlaris.setLayout(pnlTerlarisLayout);
        pnlTerlarisLayout.setHorizontalGroup(
            pnlTerlarisLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTerlarisLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(pnlTerlarisLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlTerlarisLayout.createSequentialGroup()
                        .addComponent(lblJudulTerlaris)
                        .addGap(12, 12, 12)
                        .addComponent(btnRefreshTerlaris1)
                        .addGap(6, 6, 6)
                        .addComponent(btnExportTerlaris)
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addComponent(scrTerlaris))
                .addGap(12, 12, 12))
        );
        pnlTerlarisLayout.setVerticalGroup(
            pnlTerlarisLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTerlarisLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(pnlTerlarisLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblJudulTerlaris)
                    .addComponent(btnRefreshTerlaris1)
                    .addComponent(btnExportTerlaris))
                .addGap(8, 8, 8)
                .addComponent(scrTerlaris, javax.swing.GroupLayout.DEFAULT_SIZE, 430, Short.MAX_VALUE)
                .addGap(12, 12, 12))
        );
        tabPane.addTab("Barang Terlaris", pnlTerlaris);

        // ============================================================
        //  Tab 3: Stok Rendah
        // ============================================================
        pnlStokRendah.setBackground(new java.awt.Color(255, 255, 255));

        lblJudulStokRendah.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 13));
        lblJudulStokRendah.setForeground(new java.awt.Color(220, 53, 69));
        lblJudulStokRendah.setText("Barang dengan stok \u2264 stok minimum (urut kekurangan terbesar)");

        btnRefreshStokRendah.setText("Refresh");
        btnRefreshStokRendah.setBackground(new java.awt.Color(0, 84, 166));
        btnRefreshStokRendah.setForeground(new java.awt.Color(255, 255, 255));
        btnRefreshStokRendah.setFocusPainted(false);
        btnRefreshStokRendah.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRefreshStokRendahActionPerformed(evt);
            }
        });

        btnExportStokRendah.setText("Cetak");
        btnExportStokRendah.setBackground(new java.awt.Color(25, 135, 84));
        btnExportStokRendah.setForeground(new java.awt.Color(255, 255, 255));
        btnExportStokRendah.setFocusPainted(false);
        btnExportStokRendah.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnExportStokRendahActionPerformed(evt);
            }
        });

        tblStokRendah.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {},
            new String [] {"Kode","Nama Barang","Kategori","Stok","Stok Min","Kekurangan","Satuan"}
        ) {
            boolean[] canEdit = new boolean [] {false,false,false,false,false,false,false};
            public boolean isCellEditable(int r, int c) { return canEdit[c]; }
        });
        tblStokRendah.setRowHeight(26);
        tblStokRendah.setSelectionBackground(new java.awt.Color(207, 226, 255));
        tblStokRendah.getTableHeader().setReorderingAllowed(false);
        scrStokRendah.setViewportView(tblStokRendah);

        javax.swing.GroupLayout pnlStokRendahLayout = new javax.swing.GroupLayout(pnlStokRendah);
        pnlStokRendah.setLayout(pnlStokRendahLayout);
        pnlStokRendahLayout.setHorizontalGroup(
            pnlStokRendahLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlStokRendahLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(pnlStokRendahLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlStokRendahLayout.createSequentialGroup()
                        .addComponent(lblJudulStokRendah)
                        .addGap(12, 12, 12)
                        .addComponent(btnRefreshStokRendah)
                        .addGap(6, 6, 6)
                        .addComponent(btnExportStokRendah)
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addComponent(scrStokRendah))
                .addGap(12, 12, 12))
        );
        pnlStokRendahLayout.setVerticalGroup(
            pnlStokRendahLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlStokRendahLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(pnlStokRendahLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblJudulStokRendah)
                    .addComponent(btnRefreshStokRendah)
                    .addComponent(btnExportStokRendah))
                .addGap(8, 8, 8)
                .addComponent(scrStokRendah, javax.swing.GroupLayout.DEFAULT_SIZE, 430, Short.MAX_VALUE)
                .addGap(12, 12, 12))
        );
        tabPane.addTab("Stok Rendah", pnlStokRendah);

        // ============================================================
        //  Root layout (JFrame content pane)
        // ============================================================
        tabPane.setBackground(new java.awt.Color(255, 255, 255));
        tabPane.setTabPlacement(javax.swing.JTabbedPane.TOP);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlHeader, javax.swing.GroupLayout.DEFAULT_SIZE,
                javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(tabPane, javax.swing.GroupLayout.DEFAULT_SIZE,
                    javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(12, 12, 12))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(pnlHeader, javax.swing.GroupLayout.PREFERRED_SIZE,
                    javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(tabPane, javax.swing.GroupLayout.DEFAULT_SIZE,
                    javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(12, 12, 12))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(() -> new LaporanForm().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnExportPembelian;
    private javax.swing.JButton btnExportPenjualan;
    private javax.swing.JButton btnExportStokRendah;
    private javax.swing.JButton btnExportTerlaris;
    private javax.swing.JButton btnRefreshStokRendah;
    private javax.swing.JButton btnRefreshTerlaris1;
    private javax.swing.JButton btnResetPembelian;
    private javax.swing.JButton btnResetPenjualan;
    private javax.swing.JButton btnTampilPembelian;
    private javax.swing.JButton btnTampilPenjualan;
    private javax.swing.JLabel lblDariPembelian;
    private javax.swing.JLabel lblDariPenjualan;
    private javax.swing.JLabel lblIconHeader;
    private javax.swing.JLabel lblJudulHeader;
    private javax.swing.JLabel lblJudulStokRendah;
    private javax.swing.JLabel lblJudulTerlaris;
    private javax.swing.JLabel lblRingkasanPembelian;
    private javax.swing.JLabel lblRingkasanPenjualan;
    private javax.swing.JLabel lblSdPembelian;
    private javax.swing.JLabel lblSdPenjualan;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JPanel pnlPembelian;
    private javax.swing.JPanel pnlPenjualan;
    private javax.swing.JPanel pnlStokRendah;
    private javax.swing.JPanel pnlTerlaris;
    private javax.swing.JScrollPane scrPembelian;
    private javax.swing.JScrollPane scrPenjualan;
    private javax.swing.JScrollPane scrStokRendah;
    private javax.swing.JScrollPane scrTerlaris;
    private javax.swing.JTabbedPane tabPane;
    private javax.swing.JTable tblPembelian;
    private javax.swing.JTable tblPenjualan;
    private javax.swing.JTable tblStokRendah;
    private javax.swing.JTable tblTerlaris;
    private com.toedter.calendar.JDateChooser txtDariPembelian;
    private com.toedter.calendar.JDateChooser txtDariPenjualan;
    private com.toedter.calendar.JDateChooser txtSampaiPembelian;
    private com.toedter.calendar.JDateChooser txtSampaiPenjualan;
    // End of variables declaration//GEN-END:variables
}
