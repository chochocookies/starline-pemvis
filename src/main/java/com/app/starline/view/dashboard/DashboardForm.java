package com.app.starline.view.dashboard;

import com.app.starline.config.SessionManager;
import com.app.starline.controller.DashboardController;
import com.app.starline.utils.IconUtil;
import com.app.starline.utils.RoleUtil;
import com.app.starline.view.auth.LoginForm;

import java.awt.Color;
import java.text.SimpleDateFormat;
import java.util.Date;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

/**
 * DashboardForm – Smart Retail Management System
 *
 * Struktur:
 *   headerPanel      (NORTH, GroupLayout – bg #0054A6, stripe #FFD100)
 *   tabbedPane       (CENTER, GroupLayout – tab Dashboard aktif pertama)
 *     dashboardPanel (GroupLayout)
 *       panelSummary (GridLayout 1×5) → 5 summary card
 *       panelTables  (GridLayout 1×2) → tblTrxTerakhir + tblAktivitas
 *
 * CATATAN:
 *   • initComponents()  → JANGAN diedit manual (dikelola Form Editor).
 *   • applyIcons()      → set icon SVG (IconUtil) setelah initComponents().
 *   • applyTableStyle() → custom renderer / header style untuk JTable.
 *   • loadDashboardData() → ambil data asli dari DB via DashboardController.
 *   • applyRoleVisibility() → sembunyikan tab sesuai role user yang login.
 *
 * @author ekoAryanto
 */
public class DashboardForm extends javax.swing.JFrame {

    // ─── Data sesi user (diisi dari LoginForm via setNamaUser/setRoleUser) ──
    private String namaUser = SessionManager.getNamaLengkap();
    private String roleUser = SessionManager.getRole();

    // ====================================================================
    //  Constructor
    // ====================================================================
    public DashboardForm() {
        initComponents();
        addExtraTabs();        // tambah tab Penjualan..User (di luar GEN agar form editor aman)
        applyCardBorders();    // border warna di atas kartu (CompoundBorder tidak didukung .form)
        applyIcons();          // icon SVG asli (IconUtil) menggantikan AppIcons bawaan
        loadDashboardData();   // ambil data ringkasan + tabel dari database (set model dulu)
        applyTableStyle();     // renderer badge + header style (butuh model/kolom sudah terisi)
        applySessionToHeader();// nama, role badge dari SessionManager
        applyRoleVisibility(); // sembunyikan tab yang tidak relevan untuk role ini
        lblTanggal.setText(new SimpleDateFormat("dd MMM yyyy").format(new Date()));
        setLocationRelativeTo(null);
    }

    // ====================================================================
    //  Tab tambahan – dipanggil setelah initComponents()
    //  (tidak perlu ada di .form karena tab ini belum punya konten)
    //
    //  CATATAN EMBEDDING: Setiap form adalah JFrame mandiri agar bisa
    //  dibuka & diedit di Matisse sebagai .form terpisah. Content pane-nya
    //  diambil dan ditempel ke JPanel wrapper, lalu ditambahkan sebagai tab.
    //
    //  CATATAN ROBUSTNESS: Setiap tab dibuat dalam blok try-catch tersendiri.
    //  Jika satu form gagal diinisialisasi (mis. DB belum siap), tab lain
    //  tetap ter-load normal. Tab yang gagal ditampilkan sebagai panel error.
    // ====================================================================
    private void addExtraTabs() {
        tambahTab("Penjualan", "icon-penjualan", () -> new com.app.starline.view.transaksi.PenjualanForm());
        tambahTab("Barang",    "icon-barang",    () -> new com.app.starline.view.master.BarangForm());
        tambahTab("Stok",      "icon-stok",      () -> new com.app.starline.view.transaksi.StokForm());
        tambahTab("Pembelian", "icon-pembelian", () -> new com.app.starline.view.transaksi.PembelianForm());
        tambahTab("Customer",  "icon-customer",  () -> new com.app.starline.view.master.CustomerForm());
        tambahTab("Supplier",  "icon-supplier",  () -> new com.app.starline.view.master.SupplierForm());
        tambahTab("Kategori",  "icon-kategori",  () -> new com.app.starline.view.master.KategoriForm());
        tambahTab("Laporan",   "icon-laporan",   () -> new com.app.starline.view.laporan.LaporanForm());
        tambahTab("User",      "icon-user",      () -> new com.app.starline.view.master.UserForm());
        tambahTab("Pegawai",   "icon-pegawai",   () -> new com.app.starline.view.master.PegawaiForm());
    }

    /** Helper: buat tab dengan fallback panel jika konstruktor form throw exception. */
    private void tambahTab(String judul, String namaIcon, java.util.function.Supplier<javax.swing.JFrame> supplier) {
        try {
            int index = tabbedPane.getTabCount();
            tabbedPane.addTab(judul, buatTabDariFrame(supplier.get()));
            tabbedPane.setIconAt(index, IconUtil.get(namaIcon, 16, 16));
        } catch (Throwable e) {
            System.err.println("[DashboardForm] Gagal load tab \"" + judul + "\": " + e.getMessage());
            javax.swing.JPanel fallback = new javax.swing.JPanel(new java.awt.BorderLayout());
            javax.swing.JLabel lbl = new javax.swing.JLabel(
                "Tab \"" + judul + "\" gagal dimuat: " + e.getMessage(),
                javax.swing.SwingConstants.CENTER);
            lbl.setForeground(new java.awt.Color(204, 51, 51));
            fallback.add(lbl, java.awt.BorderLayout.CENTER);
            int index = tabbedPane.getTabCount();
            tabbedPane.addTab(judul, fallback);
            tabbedPane.setIconAt(index, IconUtil.get(namaIcon, 16, 16));
        }
    }

    /**
     * Menanam content pane sebuah JFrame mandiri ke dalam JPanel tab,
     * tanpa mengubah struktur internal JFrame tersebut. JFrame asal tidak
     * pernah ditampilkan (setVisible tidak dipanggil), hanya dipakai
     * sebagai "pabrik" komponen GUI-nya.
     */
    private javax.swing.JPanel buatTabDariFrame(javax.swing.JFrame frame) {
        javax.swing.JPanel wrapper = new javax.swing.JPanel(new java.awt.BorderLayout());
        wrapper.add(frame.getContentPane(), java.awt.BorderLayout.CENTER);
        return wrapper;
    }

    // ====================================================================
    //  Border + latar warna per kartu – TIDAK masuk GEN section karena
    //  CompoundBorderInfo tidak didukung oleh NetBeans Form Editor.
    //  Latar soft pastel ditambahkan agar kartu tidak polos putih kosong.
    // ====================================================================
    private void applyCardBorders() {
        styleSummaryCard(cardBarang, new java.awt.Color(0, 84, 166), new java.awt.Color(232, 241, 250));
        styleSummaryCard(cardSupplier, new java.awt.Color(111, 66, 193), new java.awt.Color(241, 235, 250));
        styleSummaryCard(cardCustomer, new java.awt.Color(25, 135, 84), new java.awt.Color(229, 246, 237));
        styleSummaryCard(cardPenjualan, new java.awt.Color(25, 135, 84), new java.awt.Color(229, 246, 237));
        styleSummaryCard(cardStokMin, new java.awt.Color(220, 53, 69), new java.awt.Color(253, 232, 235));
    }

    /** Pasang border aksen + latar soft pastel yang serasi pada satu kartu summary. */
    private void styleSummaryCard(javax.swing.JPanel card, java.awt.Color accent, java.awt.Color softBg) {
        card.setBorder(javax.swing.BorderFactory.createCompoundBorder(
            javax.swing.BorderFactory.createMatteBorder(4, 0, 0, 0, accent),
            javax.swing.BorderFactory.createEmptyBorder(12, 8, 12, 8)));
        card.setOpaque(true);
        card.setBackground(softBg);
    }



    // ====================================================================
    //  Pasang icon SVG asli (IconUtil) — di luar GEN-section agar aman
    // ====================================================================
    private void applyIcons() {
        lblIconBarang.setIcon(IconUtil.get("icon-barang", 28, 28));
        lblIconBarang.setText(null);
        lblIconSupplier.setIcon(IconUtil.get("icon-supplier", 28, 28));
        lblIconSupplier.setText(null);
        lblIconCustomer.setIcon(IconUtil.get("icon-customer", 28, 28));
        lblIconCustomer.setText(null);
        lblIconPenjualan.setIcon(IconUtil.get("icon-penjualan", 28, 28));
        lblIconPenjualan.setText(null);
        lblIconStokMin.setIcon(IconUtil.get("icon-stokmin", 28, 28));
        lblIconStokMin.setText(null);
        lblUserIcon.setIcon(IconUtil.getWhite("icon-user", 18, 18));
        lblUserIcon.setText(null);
        btnLogout.setIcon(IconUtil.get("icon-logout", 16, 16));

        // Icon untuk tab "Dashboard" sendiri (ditambahkan duluan di
        // initComponents() sebagai tab index 0, sebelum addExtraTabs()
        // menambahkan tab Penjualan..Pegawai dengan icon masing-masing).
        int idxDashboard = tabbedPane.indexOfTab("Dashboard");
        if (idxDashboard >= 0) {
            tabbedPane.setIconAt(idxDashboard, IconUtil.get("icon-dashboard", 16, 16));
        }
    }

    // ====================================================================
    //  Isi data ringkasan + tabel dari database (via DashboardController)
    // ====================================================================
    private void loadDashboardData() {
        DashboardController.Ringkasan r = DashboardController.getRingkasan();
        setDataRingkasan(r.totalBarang, r.supplierAktif, r.totalCustomer,
                r.getPenjualanHariIniFormatted(), r.stokKritis);

        tblTrxTerakhir.setModel(DashboardController.getTabelTrxTerakhir());
        tblAktivitas.setModel(DashboardController.getTabelAktivitas());
    }

    /** Isi header dengan data user yang sedang login (dari SessionManager). */
    private void applySessionToHeader() {
        setNamaUser(namaUser != null && !namaUser.isEmpty() ? namaUser : "-");
        setRoleUser(roleUser != null && !roleUser.isEmpty() ? roleUser : "-");
        lblRoleBadge.setBackground(RoleUtil.getBadgeColor(roleUser));
        lblRoleBadge.setForeground(RoleUtil.getBadgeForeground(roleUser));
    }

    /** Sembunyikan tab yang tidak relevan untuk role user yang sedang login. */
    private void applyRoleVisibility() {
        for (int i = tabbedPane.getTabCount() - 1; i >= 0; i--) {
            String tabName = tabbedPane.getTitleAt(i);
            if (!RoleUtil.isTabVisible(roleUser, tabName)) {
                tabbedPane.removeTabAt(i);
            }
        }
    }

    // ====================================================================
    //  Style tabel (renderer, header)
    // ====================================================================
    private void applyTableStyle() {
        styleBase(tblTrxTerakhir);
        styleBase(tblAktivitas);
        applyColumnWidths();

        // ── Status badge (SELESAI / BATAL / PENDING) — kolom ke-6 sesuai DashboardDAO ──
        // Badge kini memakai pill rounded + icon kecil + warna soft pastel selaras brand.
        tblTrxTerakhir.getColumnModel().getColumn(6).setCellRenderer(
                new BadgeCellRenderer() {
                    @Override
                    protected BadgeStyle styleFor(String val) {
                        switch (val) {
                            case "SELESAI":
                                return new BadgeStyle(new Color(223, 246, 232), new Color(21, 110, 67),
                                        IconUtil.get("icon-status-selesai", 13, 13));
                            case "BATAL":
                                return new BadgeStyle(new Color(253, 226, 228), new Color(169, 30, 46),
                                        IconUtil.get("icon-status-batal", 13, 13));
                            case "PENDING":
                                return new BadgeStyle(new Color(255, 240, 219), new Color(173, 94, 5),
                                        IconUtil.get("icon-status-pending", 13, 13));
                            default:
                                return null;
                        }
                    }
                });

        // ── Tipe badge (PENJUALAN / PEMBELIAN) — kolom ke-1 sesuai DashboardDAO ──
        // Badge kini memakai pill rounded + icon kecil + warna soft pastel selaras brand.
        tblAktivitas.getColumnModel().getColumn(1).setCellRenderer(
                new BadgeCellRenderer() {
                    @Override
                    protected BadgeStyle styleFor(String val) {
                        switch (val) {
                            case "PENJUALAN":
                                return new BadgeStyle(new Color(223, 246, 232), new Color(21, 110, 67),
                                        IconUtil.get("icon-penjualan", 13, 13));
                            case "PEMBELIAN":
                                return new BadgeStyle(new Color(219, 234, 254), new Color(0, 60, 150),
                                        IconUtil.get("icon-pembelian", 13, 13));
                            default:
                                return null;
                        }
                    }
                });
    }

    /**
     * Atur lebar proporsional kolom tabel dashboard agar tidak mepet/overlap
     * di sisi kanan. Kolom "No. Transaksi" & "Keterangan" (teks panjang) diberi
     * jatah lebih besar; kolom badge/angka (Status, Tipe, Waktu) lebih ramping.
     */
    private void applyColumnWidths() {
        javax.swing.table.TableColumnModel trx = tblTrxTerakhir.getColumnModel();
        setColW(trx, 0, 130, 130); // No. Transaksi
        setColW(trx, 1, 110, 110); // Tanggal
        setColW(trx, 2, 130, 999); // Customer
        setColW(trx, 3, 120, 999); // Kasir
        setColW(trx, 4, 110, 130); // Grand Total
        setColW(trx, 5, 80, 90);   // Metode
        setColW(trx, 6, 100, 110); // Status

        javax.swing.table.TableColumnModel akt = tblAktivitas.getColumnModel();
        setColW(akt, 0, 60, 70);    // Waktu
        setColW(akt, 1, 110, 120);  // Tipe
        setColW(akt, 2, 160, 999);  // Keterangan
        setColW(akt, 3, 120, 999);  // User
    }

    private void setColW(javax.swing.table.TableColumnModel model, int index, int preferred, int max) {
        javax.swing.table.TableColumn col = model.getColumn(index);
        col.setPreferredWidth(preferred);
        if (max < 999) col.setMaxWidth(max);
    }

    /**
     * Style sebuah badge: warna latar soft, warna teks, dan icon kecil di depan teks.
     * Dipakai bersama BadgeCellRenderer untuk kolom Status / Tipe pada tabel dashboard.
     */
    private static class BadgeStyle {
        final Color background;
        final Color foreground;
        final javax.swing.Icon icon;
        BadgeStyle(Color background, Color foreground, javax.swing.Icon icon) {
            this.background = background;
            this.foreground = foreground;
            this.icon = icon;
        }
    }

    /**
     * Renderer dasar untuk kolom badge (pill rounded + icon + teks) di tabel dashboard.
     * Subclass cukup mengisi styleFor(val) untuk menentukan warna & icon tiap nilai.
     * Jika styleFor mengembalikan null (nilai tak dikenal), tampil sebagai sel biasa
     * (zebra striping putih/abu, tanpa pill) supaya konsisten dengan baris lain.
     */
    private abstract class BadgeCellRenderer extends DefaultTableCellRenderer {
        protected abstract BadgeStyle styleFor(String val);

        @Override
        public java.awt.Component getTableCellRendererComponent(
                JTable t, Object val, boolean sel, boolean foc, int r, int c) {
            String text = val != null ? val.toString() : "";
            BadgeStyle style = styleFor(text);

            JLabel lbl = new JLabel(text);
            lbl.setHorizontalAlignment(SwingConstants.CENTER);
            lbl.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 11));
            lbl.setIconTextGap(6);

            if (sel) {
                lbl.setOpaque(true);
                lbl.setBackground(t.getSelectionBackground());
                lbl.setForeground(t.getSelectionForeground());
                lbl.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
                return lbl;
            }

            if (style != null) {
                lbl.setIcon(style.icon);
                lbl.setOpaque(false);
                lbl.setForeground(style.foreground);
                javax.swing.JPanel pill = new RoundedPillPanel(style.background, 14);
                pill.setLayout(new java.awt.BorderLayout());
                pill.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
                pill.add(lbl, java.awt.BorderLayout.CENTER);
                javax.swing.JPanel wrapper = new javax.swing.JPanel(new java.awt.GridBagLayout());
                wrapper.setOpaque(true);
                wrapper.setBackground(r % 2 == 0 ? Color.WHITE : new Color(250, 251, 252));
                wrapper.add(pill);
                return wrapper;
            }

            lbl.setOpaque(true);
            lbl.setBackground(r % 2 == 0 ? Color.WHITE : new Color(250, 251, 252));
            lbl.setForeground(new Color(33, 37, 41));
            return lbl;
        }
    }

    /** Panel kecil dengan sudut membulat (pill) untuk latar badge — dipakai oleh BadgeCellRenderer. */
    private static class RoundedPillPanel extends javax.swing.JPanel {
        private final Color fill;
        private final int arc;
        RoundedPillPanel(Color fill, int arc) {
            this.fill = fill;
            this.arc = arc;
            setOpaque(false);
        }
        @Override
        protected void paintComponent(java.awt.Graphics g) {
            java.awt.Graphics2D g2 = (java.awt.Graphics2D) g.create();
            g2.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING,
                    java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(fill);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), arc, arc);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private void styleBase(JTable table) {
        table.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 12));
        table.setRowHeight(30);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setGridColor(new Color(238, 240, 243));
        table.setSelectionBackground(new Color(219, 234, 254));
        table.setSelectionForeground(new Color(33, 37, 41));
        table.setBackground(Color.WHITE);
        table.setFillsViewportHeight(true);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        table.setIntercellSpacing(new java.awt.Dimension(0, 0));

        JTableHeader th = table.getTableHeader();
        th.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 12));
        th.setBackground(new Color(248, 249, 250));
        th.setForeground(new Color(33, 37, 41));
        th.setReorderingAllowed(false);
        th.setPreferredSize(new java.awt.Dimension(0, 36));

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public java.awt.Component getTableCellRendererComponent(
                    JTable t, Object val, boolean sel, boolean foc, int r, int c) {
                java.awt.Component comp =
                        super.getTableCellRendererComponent(t, val, sel, foc, r, c);
                if (!sel) {
                    comp.setBackground(r % 2 == 0 ? Color.WHITE : new Color(250, 251, 252));
                    comp.setForeground(new Color(33, 37, 41));
                }
                ((JLabel) comp).setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                return comp;
            }
        });
    }

    // ====================================================================
    //  Public API – dipanggil dari LoginForm / controller
    // ====================================================================
    public void setNamaUser(String nama) {
        this.namaUser = nama;
        lblNamaUser.setText(nama);
    }

    public void setRoleUser(String role) {
        this.roleUser = role;
        lblRoleBadge.setText(role);
    }

    public void setDataRingkasan(int totalBarang, int supplierAktif,
            int totalCustomer, String penjualanHariIni, int stokKritis) {
        lblValBarang.setText(String.valueOf(totalBarang));
        lblValSupplier.setText(String.valueOf(supplierAktif));
        lblValCustomer.setText(String.valueOf(totalCustomer));
        lblValPenjualan.setText(penjualanHariIni);
        lblValStokMin.setText(String.valueOf(stokKritis));
    }

    public javax.swing.JTabbedPane getTabbedPane() { return tabbedPane; }
    public javax.swing.JTable getTblTrxTerakhir()  { return tblTrxTerakhir; }
    public javax.swing.JTable getTblAktivitas()     { return tblAktivitas; }

    // ====================================================================
    //  initComponents  – JANGAN EDIT MANUAL
    // ====================================================================
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        headerPanel = new javax.swing.JPanel();
        pnlLogoArea = new javax.swing.JPanel();
        lblLogo = new javax.swing.JLabel();
        lblAppName = new javax.swing.JLabel();
        pnlUserArea = new javax.swing.JPanel();
        lblUserIcon = new javax.swing.JLabel();
        lblNamaUser = new javax.swing.JLabel();
        lblRoleBadge = new javax.swing.JLabel();
        lblSep1 = new javax.swing.JLabel();
        lblTanggal = new javax.swing.JLabel();
        lblSep2 = new javax.swing.JLabel();
        btnLogout = new javax.swing.JButton();
        tabbedPane = new javax.swing.JTabbedPane();
        dashboardPanel = new javax.swing.JPanel();
        lblRingkasan = new javax.swing.JLabel();
        panelSummary = new javax.swing.JPanel();
        cardBarang = new javax.swing.JPanel();
        lblIconBarang = new javax.swing.JLabel();
        lblValBarang = new javax.swing.JLabel();
        lblCapBarang = new javax.swing.JLabel();
        cardSupplier = new javax.swing.JPanel();
        lblIconSupplier = new javax.swing.JLabel();
        lblValSupplier = new javax.swing.JLabel();
        lblCapSupplier = new javax.swing.JLabel();
        cardCustomer = new javax.swing.JPanel();
        lblIconCustomer = new javax.swing.JLabel();
        lblValCustomer = new javax.swing.JLabel();
        lblCapCustomer = new javax.swing.JLabel();
        cardPenjualan = new javax.swing.JPanel();
        lblIconPenjualan = new javax.swing.JLabel();
        lblValPenjualan = new javax.swing.JLabel();
        lblCapPenjualan = new javax.swing.JLabel();
        cardStokMin = new javax.swing.JPanel();
        lblIconStokMin = new javax.swing.JLabel();
        lblValStokMin = new javax.swing.JLabel();
        lblCapStokMin = new javax.swing.JLabel();
        panelTables = new javax.swing.JPanel();
        pnlTrxCard = new javax.swing.JPanel();
        pnlTrxHeader = new javax.swing.JPanel();
        lblCbTrx = new javax.swing.JLabel();
        lblTrxTitle = new javax.swing.JLabel();
        scrollTrx = new javax.swing.JScrollPane();
        tblTrxTerakhir = new javax.swing.JTable();
        pnlAktivitasCard = new javax.swing.JPanel();
        pnlAktivitasHeader = new javax.swing.JPanel();
        lblCbAkt = new javax.swing.JLabel();
        lblAktTitle = new javax.swing.JLabel();
        scrollAktivitas = new javax.swing.JScrollPane();
        tblAktivitas = new javax.swing.JTable();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("DashboardForm \u2014 Smart Retail Management System");
        setMinimumSize(new java.awt.Dimension(960, 620));

        // ── HEADER ────────────────────────────────────────────────────────
        headerPanel.setBackground(new java.awt.Color(0, 84, 166));
        headerPanel.setPreferredSize(new java.awt.Dimension(1100, 66));
        headerPanel.setBorder(javax.swing.BorderFactory.createMatteBorder(0, 0, 3, 0, new java.awt.Color(255, 209, 0)));

        pnlLogoArea.setBackground(new java.awt.Color(0, 84, 166));
        pnlLogoArea.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 12, 12));

        lblLogo.setBackground(new java.awt.Color(0, 188, 188));
        lblLogo.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 17)); // NOI18N
        lblLogo.setForeground(new java.awt.Color(255, 255, 255));
        lblLogo.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblLogo.setText("SR");
        lblLogo.setOpaque(true);
        lblLogo.setPreferredSize(new java.awt.Dimension(42, 42));
        pnlLogoArea.add(lblLogo);

        lblAppName.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 19)); // NOI18N
        lblAppName.setForeground(new java.awt.Color(255, 255, 255));
        lblAppName.setText("Smart Retail MS");
        pnlLogoArea.add(lblAppName);

        pnlUserArea.setBackground(new java.awt.Color(0, 84, 166));
        pnlUserArea.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 8, 20));

        lblUserIcon.setForeground(new java.awt.Color(200, 220, 255));
        lblUserIcon.setText("");
        pnlUserArea.add(lblUserIcon);

        lblNamaUser.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 13)); // NOI18N
        lblNamaUser.setForeground(new java.awt.Color(255, 255, 255));
        lblNamaUser.setText("Ahmad Supriadi");
        pnlUserArea.add(lblNamaUser);

        lblRoleBadge.setBackground(new java.awt.Color(255, 209, 0));
        lblRoleBadge.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 11)); // NOI18N
        lblRoleBadge.setForeground(new java.awt.Color(30, 30, 30));
        lblRoleBadge.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblRoleBadge.setText("ADMIN");
        lblRoleBadge.setOpaque(true);
        lblRoleBadge.setPreferredSize(new java.awt.Dimension(64, 22));
        pnlUserArea.add(lblRoleBadge);

        lblSep1.setForeground(new java.awt.Color(150, 180, 220));
        lblSep1.setText("|");
        pnlUserArea.add(lblSep1);

        lblTanggal.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 13)); // NOI18N
        lblTanggal.setForeground(new java.awt.Color(255, 255, 255));
        lblTanggal.setText("20 Jun 2026");
        pnlUserArea.add(lblTanggal);

        lblSep2.setForeground(new java.awt.Color(150, 180, 220));
        lblSep2.setText("|");
        pnlUserArea.add(lblSep2);

        btnLogout.setBackground(new java.awt.Color(255, 255, 255));
        btnLogout.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 13)); // NOI18N
        btnLogout.setForeground(new java.awt.Color(0, 84, 166));
        btnLogout.setText("Logout");
        btnLogout.setFocusPainted(false);
        btnLogout.setOpaque(true);
        btnLogout.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLogoutActionPerformed(evt);
            }
        });
        pnlUserArea.add(btnLogout);

        javax.swing.GroupLayout headerPanelLayout = new javax.swing.GroupLayout(headerPanel);
        headerPanel.setLayout(headerPanelLayout);
        headerPanelLayout.setHorizontalGroup(
            headerPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(headerPanelLayout.createSequentialGroup()
                .addComponent(pnlLogoArea, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(pnlUserArea, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
        headerPanelLayout.setVerticalGroup(
            headerPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlLogoArea, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
            .addComponent(pnlUserArea, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );

        // ── DASHBOARD TAB ─────────────────────────────────────────────────
        dashboardPanel.setBackground(new java.awt.Color(245, 247, 250));

        lblRingkasan.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 14)); // NOI18N
        lblRingkasan.setForeground(new java.awt.Color(33, 37, 41));
        lblRingkasan.setText("Ringkasan Hari Ini");

        // ── PANEL SUMMARY (5 cards) ───────────────────────────────────────
        panelSummary.setOpaque(false);
        panelSummary.setLayout(new java.awt.GridLayout(1, 5, 12, 0));

        // Card Barang  (border warna diset di applyCardBorders(), bukan di sini)
        cardBarang.setBackground(java.awt.Color.WHITE);
        cardBarang.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 8, 12, 8));
        lblIconBarang.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblIconBarang.setText("\u25A1");
        lblValBarang.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 24)); // NOI18N
        lblValBarang.setForeground(new java.awt.Color(33, 37, 41));
        lblValBarang.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblValBarang.setText("0");
        lblCapBarang.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 11)); // NOI18N
        lblCapBarang.setForeground(new java.awt.Color(108, 117, 125));
        lblCapBarang.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblCapBarang.setText("Total Barang");
        javax.swing.GroupLayout cardBarangLayout = new javax.swing.GroupLayout(cardBarang);
        cardBarang.setLayout(cardBarangLayout);
        cardBarangLayout.setHorizontalGroup(
            cardBarangLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
            .addComponent(lblIconBarang, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(lblValBarang, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(lblCapBarang, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        cardBarangLayout.setVerticalGroup(
            cardBarangLayout.createSequentialGroup()
            .addComponent(lblIconBarang, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
            .addGap(8, 8, 8)
            .addComponent(lblValBarang)
            .addGap(6, 6, 6)
            .addComponent(lblCapBarang)
        );
        panelSummary.add(cardBarang);

        // Card Supplier  (border warna diset di applyCardBorders())
        cardSupplier.setBackground(java.awt.Color.WHITE);
        cardSupplier.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 8, 12, 8));
        lblIconSupplier.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblIconSupplier.setText("\u25A1");
        lblValSupplier.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 24)); // NOI18N
        lblValSupplier.setForeground(new java.awt.Color(33, 37, 41));
        lblValSupplier.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblValSupplier.setText("0");
        lblCapSupplier.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 11)); // NOI18N
        lblCapSupplier.setForeground(new java.awt.Color(108, 117, 125));
        lblCapSupplier.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblCapSupplier.setText("Supplier Aktif");
        javax.swing.GroupLayout cardSupplierLayout = new javax.swing.GroupLayout(cardSupplier);
        cardSupplier.setLayout(cardSupplierLayout);
        cardSupplierLayout.setHorizontalGroup(
            cardSupplierLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
            .addComponent(lblIconSupplier, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(lblValSupplier, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(lblCapSupplier, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        cardSupplierLayout.setVerticalGroup(
            cardSupplierLayout.createSequentialGroup()
            .addComponent(lblIconSupplier, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
            .addGap(8, 8, 8)
            .addComponent(lblValSupplier)
            .addGap(6, 6, 6)
            .addComponent(lblCapSupplier)
        );
        panelSummary.add(cardSupplier);

        // Card Customer  (border warna diset di applyCardBorders())
        cardCustomer.setBackground(java.awt.Color.WHITE);
        cardCustomer.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 8, 12, 8));
        lblIconCustomer.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblIconCustomer.setText("\u25A1");
        lblValCustomer.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 24)); // NOI18N
        lblValCustomer.setForeground(new java.awt.Color(33, 37, 41));
        lblValCustomer.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblValCustomer.setText("0");
        lblCapCustomer.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 11)); // NOI18N
        lblCapCustomer.setForeground(new java.awt.Color(108, 117, 125));
        lblCapCustomer.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblCapCustomer.setText("Customer");
        javax.swing.GroupLayout cardCustomerLayout = new javax.swing.GroupLayout(cardCustomer);
        cardCustomer.setLayout(cardCustomerLayout);
        cardCustomerLayout.setHorizontalGroup(
            cardCustomerLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
            .addComponent(lblIconCustomer, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(lblValCustomer, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(lblCapCustomer, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        cardCustomerLayout.setVerticalGroup(
            cardCustomerLayout.createSequentialGroup()
            .addComponent(lblIconCustomer, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
            .addGap(8, 8, 8)
            .addComponent(lblValCustomer)
            .addGap(6, 6, 6)
            .addComponent(lblCapCustomer)
        );
        panelSummary.add(cardCustomer);

        // Card Penjualan
        cardPenjualan.setBackground(java.awt.Color.WHITE);
        cardPenjualan.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 8, 12, 8)); // border warna diset di applyCardBorders()
        lblIconPenjualan.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblIconPenjualan.setText("\u25A1");
        lblValPenjualan.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 22)); // NOI18N
        lblValPenjualan.setForeground(new java.awt.Color(25, 135, 84));
        lblValPenjualan.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblValPenjualan.setText("Rp 0");
        lblCapPenjualan.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 11)); // NOI18N
        lblCapPenjualan.setForeground(new java.awt.Color(108, 117, 125));
        lblCapPenjualan.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblCapPenjualan.setText("Penjualan Hari Ini");
        javax.swing.GroupLayout cardPenjualanLayout = new javax.swing.GroupLayout(cardPenjualan);
        cardPenjualan.setLayout(cardPenjualanLayout);
        cardPenjualanLayout.setHorizontalGroup(
            cardPenjualanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
            .addComponent(lblIconPenjualan, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(lblValPenjualan, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(lblCapPenjualan, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        cardPenjualanLayout.setVerticalGroup(
            cardPenjualanLayout.createSequentialGroup()
            .addComponent(lblIconPenjualan, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
            .addGap(8, 8, 8)
            .addComponent(lblValPenjualan)
            .addGap(6, 6, 6)
            .addComponent(lblCapPenjualan)
        );
        panelSummary.add(cardPenjualan);

        // Card Stok Kritis
        cardStokMin.setBackground(java.awt.Color.WHITE);
        cardStokMin.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 8, 12, 8));  // border warna diset di applyCardBorders()
        lblIconStokMin.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblIconStokMin.setText("\u25A1");
        lblValStokMin.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 24)); // NOI18N
        lblValStokMin.setForeground(new java.awt.Color(220, 53, 69));
        lblValStokMin.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblValStokMin.setText("0");
        lblCapStokMin.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 11)); // NOI18N
        lblCapStokMin.setForeground(new java.awt.Color(108, 117, 125));
        lblCapStokMin.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblCapStokMin.setText("Stok Kritis");
        javax.swing.GroupLayout cardStokMinLayout = new javax.swing.GroupLayout(cardStokMin);
        cardStokMin.setLayout(cardStokMinLayout);
        cardStokMinLayout.setHorizontalGroup(
            cardStokMinLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
            .addComponent(lblIconStokMin, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(lblValStokMin, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(lblCapStokMin, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        cardStokMinLayout.setVerticalGroup(
            cardStokMinLayout.createSequentialGroup()
            .addComponent(lblIconStokMin, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
            .addGap(8, 8, 8)
            .addComponent(lblValStokMin)
            .addGap(6, 6, 6)
            .addComponent(lblCapStokMin)
        );
        panelSummary.add(cardStokMin);

        // ── PANEL TABLES ──────────────────────────────────────────────────
        panelTables.setOpaque(false);
        panelTables.setLayout(new java.awt.GridLayout(1, 2, 14, 0));

        // Kartu Transaksi Terakhir
        pnlTrxCard.setBackground(java.awt.Color.WHITE);
        pnlTrxCard.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(218, 220, 224)));
        pnlTrxHeader.setBackground(java.awt.Color.WHITE);
        pnlTrxHeader.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 6, 10));
        lblCbTrx.setForeground(new java.awt.Color(108, 117, 125));
        lblCbTrx.setText("");
        lblCbTrx.setIcon(IconUtil.get("icon-receipt", 18, 18));
        pnlTrxHeader.add(lblCbTrx);
        lblTrxTitle.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 14)); // NOI18N
        lblTrxTitle.setForeground(new java.awt.Color(33, 37, 41));
        lblTrxTitle.setText("Transaksi Terakhir");
        pnlTrxHeader.add(lblTrxTitle);
        scrollTrx.setBorder(javax.swing.BorderFactory.createEmptyBorder());
        scrollTrx.setViewportView(tblTrxTerakhir);
        javax.swing.GroupLayout pnlTrxCardLayout = new javax.swing.GroupLayout(pnlTrxCard);
        pnlTrxCard.setLayout(pnlTrxCardLayout);
        pnlTrxCardLayout.setHorizontalGroup(
            pnlTrxCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlTrxHeader, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(scrollTrx, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        pnlTrxCardLayout.setVerticalGroup(
            pnlTrxCardLayout.createSequentialGroup()
            .addComponent(pnlTrxHeader, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
            .addComponent(scrollTrx, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        panelTables.add(pnlTrxCard);

        // Kartu Aktivitas Terbaru
        pnlAktivitasCard.setBackground(java.awt.Color.WHITE);
        pnlAktivitasCard.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(218, 220, 224)));
        pnlAktivitasHeader.setBackground(java.awt.Color.WHITE);
        pnlAktivitasHeader.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 6, 10));
        lblCbAkt.setForeground(new java.awt.Color(108, 117, 125));
        lblCbAkt.setText("");
        lblCbAkt.setIcon(IconUtil.get("icon-report", 18, 18));
        pnlAktivitasHeader.add(lblCbAkt);
        lblAktTitle.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 14)); // NOI18N
        lblAktTitle.setForeground(new java.awt.Color(33, 37, 41));
        lblAktTitle.setText("Aktivitas Terbaru");
        pnlAktivitasHeader.add(lblAktTitle);
        scrollAktivitas.setBorder(javax.swing.BorderFactory.createEmptyBorder());
        scrollAktivitas.setViewportView(tblAktivitas);
        javax.swing.GroupLayout pnlAktivitasCardLayout = new javax.swing.GroupLayout(pnlAktivitasCard);
        pnlAktivitasCard.setLayout(pnlAktivitasCardLayout);
        pnlAktivitasCardLayout.setHorizontalGroup(
            pnlAktivitasCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlAktivitasHeader, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(scrollAktivitas, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        pnlAktivitasCardLayout.setVerticalGroup(
            pnlAktivitasCardLayout.createSequentialGroup()
            .addComponent(pnlAktivitasHeader, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
            .addComponent(scrollAktivitas, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        panelTables.add(pnlAktivitasCard);

        // ── Layout dashboardPanel ─────────────────────────────────────────
        javax.swing.GroupLayout dashboardPanelLayout = new javax.swing.GroupLayout(dashboardPanel);
        dashboardPanel.setLayout(dashboardPanelLayout);
        dashboardPanelLayout.setHorizontalGroup(
            dashboardPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(dashboardPanelLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(dashboardPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblRingkasan)
                    .addComponent(panelSummary, javax.swing.GroupLayout.DEFAULT_SIZE, 1068, Short.MAX_VALUE)
                    .addComponent(panelTables, javax.swing.GroupLayout.DEFAULT_SIZE, 1068, Short.MAX_VALUE))
                .addContainerGap())
        );
        dashboardPanelLayout.setVerticalGroup(
            dashboardPanelLayout.createSequentialGroup()
            .addContainerGap()
            .addComponent(lblRingkasan)
            .addGap(8, 8, 8)
            .addComponent(panelSummary, javax.swing.GroupLayout.PREFERRED_SIZE, 106, javax.swing.GroupLayout.PREFERRED_SIZE)
            .addGap(14, 14, 14)
            .addComponent(panelTables, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addContainerGap()
        );

        tabbedPane.addTab("Dashboard", dashboardPanel);
        // Tab lain ditambahkan via addExtraTabs() di constructor

        // ── Content Pane Layout ───────────────────────────────────────────
        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(headerPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(tabbedPane, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createSequentialGroup()
            .addComponent(headerPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
            .addComponent(tabbedPane, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnLogoutActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLogoutActionPerformed
        int ok = javax.swing.JOptionPane.showConfirmDialog(this,
                "Yakin ingin keluar?", "Konfirmasi Logout",
                javax.swing.JOptionPane.YES_NO_OPTION,
                javax.swing.JOptionPane.QUESTION_MESSAGE);
        if (ok == javax.swing.JOptionPane.YES_OPTION) {
            SessionManager.clear();
            new LoginForm().setVisible(true);
            dispose();
        }
    }//GEN-LAST:event_btnLogoutActionPerformed

    public static void main(String args[]) {
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(DashboardForm.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(DashboardForm.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(DashboardForm.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(DashboardForm.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                SessionManager.setUser(1, "admin", "Ahmad Supriadi", "ADMIN");
                DashboardForm f = new DashboardForm();
                f.setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnLogout;
    private javax.swing.JPanel cardBarang;
    private javax.swing.JPanel cardCustomer;
    private javax.swing.JPanel cardPenjualan;
    private javax.swing.JPanel cardStokMin;
    private javax.swing.JPanel cardSupplier;
    private javax.swing.JPanel dashboardPanel;
    private javax.swing.JPanel headerPanel;
    private javax.swing.JLabel lblAktTitle;
    private javax.swing.JLabel lblAppName;
    private javax.swing.JLabel lblCapBarang;
    private javax.swing.JLabel lblCapCustomer;
    private javax.swing.JLabel lblCapPenjualan;
    private javax.swing.JLabel lblCapStokMin;
    private javax.swing.JLabel lblCapSupplier;
    private javax.swing.JLabel lblCbAkt;
    private javax.swing.JLabel lblCbTrx;
    private javax.swing.JLabel lblIconBarang;
    private javax.swing.JLabel lblIconCustomer;
    private javax.swing.JLabel lblIconPenjualan;
    private javax.swing.JLabel lblIconStokMin;
    private javax.swing.JLabel lblIconSupplier;
    private javax.swing.JLabel lblLogo;
    private javax.swing.JLabel lblNamaUser;
    private javax.swing.JLabel lblRingkasan;
    private javax.swing.JLabel lblRoleBadge;
    private javax.swing.JLabel lblSep1;
    private javax.swing.JLabel lblSep2;
    private javax.swing.JLabel lblTanggal;
    private javax.swing.JLabel lblTrxTitle;
    private javax.swing.JLabel lblUserIcon;
    private javax.swing.JLabel lblValBarang;
    private javax.swing.JLabel lblValCustomer;
    private javax.swing.JLabel lblValPenjualan;
    private javax.swing.JLabel lblValStokMin;
    private javax.swing.JLabel lblValSupplier;
    private javax.swing.JPanel panelSummary;
    private javax.swing.JPanel panelTables;
    private javax.swing.JPanel pnlAktivitasCard;
    private javax.swing.JPanel pnlAktivitasHeader;
    private javax.swing.JPanel pnlLogoArea;
    private javax.swing.JPanel pnlTrxCard;
    private javax.swing.JPanel pnlTrxHeader;
    private javax.swing.JPanel pnlUserArea;
    private javax.swing.JScrollPane scrollAktivitas;
    private javax.swing.JScrollPane scrollTrx;
    private javax.swing.JTabbedPane tabbedPane;
    private javax.swing.JTable tblAktivitas;
    private javax.swing.JTable tblTrxTerakhir;
    // End of variables declaration//GEN-END:variables
}
