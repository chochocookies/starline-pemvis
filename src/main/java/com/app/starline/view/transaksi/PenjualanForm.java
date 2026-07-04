/*
 * PenjualanForm v2 — Layout 3-panel (Histori | Keranjang | Bayar)
 * Perbaikan dari v1:
 *   1. Icon header putih (IconUtil.getWhite) — kontras aman di atas bg biru
 *   2. Panel histori kiri kecil (260px), keranjang tengah lebar
 *   3. Klik baris histori → dialog rincian transaksi lengkap
 *   4. Semua API 100% sesuai kode yang sudah ada di project ini
 */
package com.app.starline.view.transaksi;

import com.app.starline.config.SessionManager;
import com.app.starline.controller.PenjualanController;
import com.app.starline.dao.CustomerDAO;
import com.app.starline.dao.TransaksiDAO;
import com.app.starline.model.Barang;
import com.app.starline.model.Customer;
import com.app.starline.model.TransaksiDetail;
//import com.app.starline.utils.AppIcons;
import com.app.starline.utils.CurrencyUtil;
import com.app.starline.utils.IconUtil;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.swing.DefaultComboBoxModel;
import javax.swing.table.DefaultTableModel;

/**
 * PenjualanForm — Kasir/POS untuk transaksi penjualan barang ke customer.
 *
 * Struktur:
 *   pnlHistori (KIRI, 260px)  → riwayat 20 penjualan terakhir, klik baris untuk rincian
 *   pnlTengah  (TENGAH, flex) → cari barang + qty, lalu tabel keranjang
 *   pnlKanan   (KANAN)        → customer, ringkasan total, metode bayar, tombol proses
 *
 * CATATAN:
 *   • initComponents() → JANGAN diedit manual (Form Editor / Matisse).
 *   • applyIcons(), wireExtraEvents(), muatHistori(), dst → di luar GEN section.
 *
 * @author ekoAryanto
 */
public class PenjualanForm extends javax.swing.JFrame {

    private final List<TransaksiDetail> keranjang = new ArrayList<>();

    public PenjualanForm() {
        initComponents();
        applyIcons();
        wireExtraEvents();
        muatComboCustomer();
        isiInfoSession();
        muatHistori();
        refreshSemua();
        setLocationRelativeTo(null);
    }

    // ====================================================================
    //  Icons
    // ====================================================================
    private void applyIcons() {
        // getWhite dipakai untuk semua icon yang duduk di atas tombol/panel berlatar
        // gelap (header biru, btnTambahItem hijau, btnHapusItem merah, btnProses biru)
        // supaya tidak tenggelam. icoReset tetap get() karena btnReset berlatar terang.
        javax.swing.Icon icoHeader = IconUtil.getWhite("icon-penjualan", 22, 22);
        if (icoHeader != null) { lblIconHeader.setIcon(icoHeader); lblIconHeader.setText(null); }
        javax.swing.Icon icoAdd    = IconUtil.getWhite("icon-add",        16, 16);
        javax.swing.Icon icoDel    = IconUtil.getWhite("icon-delete",     16, 16);
        javax.swing.Icon icoProses = IconUtil.getWhite("icon-penjualan",  18, 18);
        javax.swing.Icon icoReset  = IconUtil.get("icon-refresh",    16, 16);
        if (icoAdd    != null) btnTambahItem.setIcon(icoAdd);
        if (icoDel    != null) btnHapusItem.setIcon(icoDel);
        if (icoProses != null) btnProses.setIcon(icoProses);
        if (icoReset  != null) btnReset.setIcon(icoReset);
    }

    // ====================================================================
    //  Load histori 20 transaksi terakhir ke panel kiri
    // ====================================================================
    private void muatHistori() {
        DefaultTableModel mdl = (DefaultTableModel) tblHistori.getModel();
        mdl.setRowCount(0);
        List<TransaksiDAO.RingkasanPenjualan> list =
                TransaksiDAO.getRiwayatPenjualan(20);
        for (TransaksiDAO.RingkasanPenjualan r : list) {
            mdl.addRow(new Object[]{
                r.noTransaksi,
                r.tanggal,
                String.format("Rp %,.0f", r.grandTotal),
                r.status
            });
        }
        // Atur lebar kolom agar rapi di panel 260px
        if (tblHistori.getColumnModel().getColumnCount() >= 4) {
            tblHistori.getColumnModel().getColumn(0).setPreferredWidth(95);
            tblHistori.getColumnModel().getColumn(1).setPreferredWidth(80);
            tblHistori.getColumnModel().getColumn(2).setPreferredWidth(55);
            tblHistori.getColumnModel().getColumn(3).setPreferredWidth(45);
        }
    }

    // ====================================================================
    //  Dialog rincian transaksi (klik baris histori)
    // ====================================================================
    private void tampilkanRincianHistori(String noTransaksi) {
        TransaksiDAO.DetailPenjualan detail =
                TransaksiDAO.getDetailPenjualan(noTransaksi);
        if (detail == null) {
            javax.swing.JOptionPane.showMessageDialog(this,
                "Data transaksi tidak ditemukan.", "Info",
                javax.swing.JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        javax.swing.JDialog dlg = new javax.swing.JDialog(this,
                "Rincian — " + noTransaksi, true);
        dlg.setLayout(new java.awt.BorderLayout(0, 0));
        dlg.setSize(500, 420);
        dlg.setLocationRelativeTo(this);

        // --- Info header ---
        javax.swing.JPanel pInfo = new javax.swing.JPanel(
                new java.awt.GridLayout(0, 2, 4, 2));
        pInfo.setBorder(javax.swing.BorderFactory.createCompoundBorder(
            javax.swing.BorderFactory.createMatteBorder(0, 0, 1, 0,
                new java.awt.Color(222, 226, 230)),
            javax.swing.BorderFactory.createEmptyBorder(10, 14, 10, 14)));
        pInfo.setBackground(new java.awt.Color(245, 246, 248));
        addInfoRow(pInfo, "No. Transaksi", detail.noTransaksi);
        addInfoRow(pInfo, "Tanggal",       detail.tanggal);
        addInfoRow(pInfo, "Customer",      detail.namaCustomer);
        addInfoRow(pInfo, "Metode",        detail.metodeBayar);
        addInfoRow(pInfo, "Status",        detail.status);
        addInfoRow(pInfo, "Grand Total",
                String.format("Rp %,.0f", detail.grandTotal));
        addInfoRow(pInfo, "Bayar",
                String.format("Rp %,.0f", detail.bayar));
        addInfoRow(pInfo, "Kembalian",
                String.format("Rp %,.0f", detail.kembalian));

        // --- Tabel items ---
        DefaultTableModel mdl = new DefaultTableModel(
                new String[]{"Nama Barang","Qty","Harga","Subtotal"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        for (String[] row : detail.items) mdl.addRow(row);

        javax.swing.JTable tbl = new javax.swing.JTable(mdl);
        tbl.setRowHeight(24);
        tbl.setSelectionBackground(new java.awt.Color(207, 226, 255));
        tbl.getTableHeader().setBackground(new java.awt.Color(0, 84, 166));
        tbl.getTableHeader().setForeground(java.awt.Color.WHITE);
        tbl.getTableHeader().setFont(new java.awt.Font("SansSerif",
                java.awt.Font.BOLD, 12));

        // --- Tutup ---
        javax.swing.JButton btnTutup = new javax.swing.JButton("Tutup");
        btnTutup.setFocusPainted(false);
        btnTutup.addActionListener(e -> dlg.dispose());
        javax.swing.JPanel pBottom = new javax.swing.JPanel(
                new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 12, 8));
        pBottom.setBorder(javax.swing.BorderFactory.createMatteBorder(
                1, 0, 0, 0, new java.awt.Color(222, 226, 230)));
        pBottom.add(btnTutup);

        dlg.add(pInfo, java.awt.BorderLayout.NORTH);
        dlg.add(new javax.swing.JScrollPane(tbl), java.awt.BorderLayout.CENTER);
        dlg.add(pBottom, java.awt.BorderLayout.SOUTH);
        dlg.setVisible(true);
    }

    private void addInfoRow(javax.swing.JPanel p, String lbl, String val) {
        javax.swing.JLabel l = new javax.swing.JLabel(lbl + ":");
        l.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 12));
        l.setForeground(new java.awt.Color(80, 90, 100));
        javax.swing.JLabel v = new javax.swing.JLabel(val != null ? val : "-");
        v.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 12));
        p.add(l);
        p.add(v);
    }

    // ====================================================================
    //  Event tambahan (di luar initComponents)
    // ====================================================================
    private void wireExtraEvents() {
        // Enter di cari barang → tambah
        txtCariBarang.addActionListener(e -> btnTambahItemActionPerformed(null));

        // Live autocomplete
        new com.app.starline.utils.LiveSearchAutocomplete<>(
                txtCariBarang,
                PenjualanController::cariBarangList,
                b -> b.getKodeBarang() + "  —  " + b.getNamaBarang()
                        + "  (Stok: " + b.getStok() + ")",
                this::tambahBarangKeKeranjang
        );

        // Enter di bayar → hitung kembalian
        txtBayar.addActionListener(e -> hitungKembalian());
        txtDiskon.addActionListener(e -> refreshSemua());

        // Live-format ribuan: titik muncul langsung saat diketik
        CurrencyUtil.attachLiveFormat(txtDiskon);
        CurrencyUtil.attachLiveFormat(txtBayar);

        // Diskon berubah → refresh totals
        txtDiskon.addActionListener(e -> refreshSemua());

        // Klik baris histori → tampilkan rincian
        tblHistori.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                int row = tblHistori.getSelectedRow();
                if (row < 0) return;
                Object noTrx = tblHistori.getValueAt(row, 0);
                if (noTrx != null) tampilkanRincianHistori(noTrx.toString());
            }
        });

        // Edit qty langsung di kolom 3 tabel keranjang
        tblKeranjang.getModel().addTableModelListener(e -> {
            if (e.getType() == javax.swing.event.TableModelEvent.UPDATE
                    && e.getColumn() == 3) {
                int row = e.getFirstRow();
                if (row < 0 || row >= keranjang.size()) return;
                try {
                    int qty = Integer.parseInt(
                            tblKeranjang.getValueAt(row, 3).toString().trim());
                    if (qty <= 0) {
                        keranjang.remove(row);
                    } else if (qty > keranjang.get(row).getStokTersedia()) {
                        javax.swing.JOptionPane.showMessageDialog(this,
                            "Stok tersedia hanya "
                                + keranjang.get(row).getStokTersedia(),
                            "Stok Tidak Cukup",
                            javax.swing.JOptionPane.WARNING_MESSAGE);
                        keranjang.get(row).setQty(
                                keranjang.get(row).getStokTersedia());
                    } else {
                        keranjang.get(row).setQty(qty);
                    }
                } catch (NumberFormatException ex) { /* abaikan */ }
                refreshTabelKeranjang();
                refreshTotals();
            }
        });
    }

    // ====================================================================
    //  Combo customer
    // ====================================================================
    private void muatComboCustomer() {
        List<Customer> data = CustomerDAO.getAll();
        DefaultComboBoxModel<Customer> model = new DefaultComboBoxModel<>();
        for (Customer c : data) model.addElement(c);
        cmbCustomer.setModel(model);
        if (cmbCustomer.getItemCount() > 0) cmbCustomer.setSelectedIndex(0);
    }

    // ====================================================================
    //  Info kasir + tanggal
    // ====================================================================
    private void isiInfoSession() {
        lblKasir.setText(SessionManager.getNamaLengkap()
                + " · " + SessionManager.getRole());
        lblTanggal.setText(LocalDate.now()
                .format(DateTimeFormatter.ofPattern("dd MMM yyyy")));
    }

    // ====================================================================
    //  Tambah item ke keranjang
    // ====================================================================
    private void btnTambahItemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTambahItemActionPerformed
        String kw = txtCariBarang.getText().trim();
        if (kw.isEmpty()) return;
        Barang b = PenjualanController.cariBarang(kw);
        if (b == null) {
            tampilkanStatus(false, "Barang \"" + kw + "\" tidak ditemukan");
            return;
        }
        tambahBarangKeKeranjang(b);
    }//GEN-LAST:event_btnTambahItemActionPerformed

    private void tambahBarangKeKeranjang(Barang b) {
        if (b.getStok() <= 0) {
            tampilkanStatus(false, "Stok \"" + b.getNamaBarang() + "\" habis");
            return;
        }
        for (TransaksiDetail d : keranjang) {
            if (d.getBarangId() == b.getId()) {
                int baru = d.getQty() + 1;
                if (baru > b.getStok()) {
                    tampilkanStatus(false, "Stok tersedia hanya " + b.getStok());
                    return;
                }
                d.setQty(baru);
                txtCariBarang.setText("");
                lblStatus.setVisible(false);
                refreshTabelKeranjang();
                refreshTotals();
                return;
            }
        }
        TransaksiDetail item = new TransaksiDetail();
        item.setBarangId(b.getId());
        item.setKodeBarang(b.getKodeBarang());
        item.setNamaBarang(b.getNamaBarang());
        item.setHargaSatuan(b.getHargaJual());
        item.setQty(1);
        item.setStokTersedia(b.getStok());
        item.setSatuan(b.getSatuan());
        item.setDiskon(BigDecimal.ZERO);
        keranjang.add(item);
        txtCariBarang.setText("");
        lblStatus.setVisible(false);
        refreshTabelKeranjang();
        refreshTotals();
        txtCariBarang.requestFocus();
    }

    // ====================================================================
    //  Hapus item
    // ====================================================================
    private void btnHapusItemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHapusItemActionPerformed
        int row = tblKeranjang.getSelectedRow();
        if (row < 0 || row >= keranjang.size()) return;
        keranjang.remove(row);
        refreshTabelKeranjang();
        refreshTotals();
    }//GEN-LAST:event_btnHapusItemActionPerformed

    // ====================================================================
    //  Proses transaksi
    // ====================================================================
    private void btnProsesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnProsesActionPerformed
        if (keranjang.isEmpty()) {
            tampilkanStatus(false, "Keranjang masih kosong");
            return;
        }
        BigDecimal diskon = PenjualanController.parseNominal(txtDiskon.getText());
        BigDecimal bayar  = PenjualanController.parseNominal(txtBayar.getText());
        if (bayar == null || diskon == null) {
            tampilkanStatus(false, "Format angka tidak valid");
            return;
        }
        Customer cust = (Customer) cmbCustomer.getSelectedItem();
        int custId = (cust != null) ? cust.getId() : 1;

        String metode = "TUNAI";
        if (rbKartu.isSelected())    metode = "KARTU";
        if (rbTransfer.isSelected()) metode = "TRANSFER";

        PenjualanController.Result hasil = PenjualanController.prosesPenjualan(
                custId, keranjang, diskon, BigDecimal.ZERO,
                bayar, metode, txtCatatan.getText().trim());

        if (hasil.success) {
            BigDecimal gt   = PenjualanController.hitungGrandTotal(
                    keranjang, diskon, BigDecimal.ZERO);
            BigDecimal kemb = PenjualanController.hitungKembalian(bayar, gt);
            javax.swing.JOptionPane.showMessageDialog(this,
                    "Transaksi BERHASIL!\n\n"
                    + "No. Transaksi : " + hasil.noTransaksi + "\n"
                    + "Grand Total   : " + CurrencyUtil.format(gt) + "\n"
                    + "Bayar         : " + CurrencyUtil.format(bayar) + "\n"
                    + "Kembalian     : " + CurrencyUtil.format(kemb),
                    "Berhasil", javax.swing.JOptionPane.INFORMATION_MESSAGE);
            resetForm();
            muatHistori(); // refresh histori setelah transaksi baru masuk
        } else {
            tampilkanStatus(false, hasil.message);
        }
    }//GEN-LAST:event_btnProsesActionPerformed

    // ====================================================================
    //  Reset
    // ====================================================================
    private void btnResetActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnResetActionPerformed
        resetForm();
    }//GEN-LAST:event_btnResetActionPerformed

    private void resetForm() {
        keranjang.clear();
        refreshTabelKeranjang();
        txtCariBarang.setText("");
        txtDiskon.setText("0");
        txtBayar.setText("");
        txtCatatan.setText("");
        rbTunai.setSelected(true);
        lblStatus.setVisible(false);
        if (cmbCustomer.getItemCount() > 0) cmbCustomer.setSelectedIndex(0);
        refreshTotals();
        txtCariBarang.requestFocus();
    }

    // ====================================================================
    //  Refresh tabel keranjang
    // ====================================================================
    private void refreshTabelKeranjang() {
        DefaultTableModel mdl = new DefaultTableModel(
                new Object[]{"#","Kode","Nama Barang","Qty","Harga","Subtotal"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return c == 3; }
        };
        for (int i = 0; i < keranjang.size(); i++) {
            TransaksiDetail d = keranjang.get(i);
            mdl.addRow(new Object[]{
                i + 1, d.getKodeBarang(), d.getNamaBarang(), d.getQty(),
                CurrencyUtil.format(d.getHargaSatuan()),
                CurrencyUtil.format(d.getSubtotal())
            });
        }
        tblKeranjang.setModel(mdl);
        // re-attach listener setelah model diganti
        mdl.addTableModelListener(e -> {
            if (e.getType() == javax.swing.event.TableModelEvent.UPDATE
                    && e.getColumn() == 3) {
                int row = e.getFirstRow();
                if (row < 0 || row >= keranjang.size()) return;
                try {
                    int qty = Integer.parseInt(
                            tblKeranjang.getValueAt(row, 3).toString().trim());
                    if (qty <= 0) keranjang.remove(row);
                    else if (qty > keranjang.get(row).getStokTersedia()) {
                        javax.swing.JOptionPane.showMessageDialog(
                            PenjualanForm.this,
                            "Stok tersedia hanya "
                                + keranjang.get(row).getStokTersedia(),
                            "Stok Tidak Cukup",
                            javax.swing.JOptionPane.WARNING_MESSAGE);
                        keranjang.get(row).setQty(
                                keranjang.get(row).getStokTersedia());
                    } else {
                        keranjang.get(row).setQty(qty);
                    }
                } catch (NumberFormatException ex) { /* abaikan */ }
                javax.swing.SwingUtilities.invokeLater(() -> {
                    refreshTabelKeranjang();
                    refreshTotals();
                });
            }
        });
        tblKeranjang.getColumnModel().getColumn(0).setMaxWidth(32);
        tblKeranjang.getColumnModel().getColumn(1).setPreferredWidth(75);
        tblKeranjang.getColumnModel().getColumn(3).setMaxWidth(50);
        lblJumlahItem.setText(keranjang.size() + " item");
    }

    // ====================================================================
    //  Refresh totals
    // ====================================================================
    private void refreshTotals() {
        BigDecimal diskon = PenjualanController.parseNominal(txtDiskon.getText());
        if (diskon == null) diskon = BigDecimal.ZERO;
        BigDecimal total = PenjualanController.hitungTotalHarga(keranjang);
        BigDecimal gt    = PenjualanController.hitungGrandTotal(
                keranjang, diskon, BigDecimal.ZERO);
        lblNilaiSubtotal.setText(CurrencyUtil.format(total));
        lblNilaiDiskonVal.setText("- " + CurrencyUtil.format(diskon));
        lblNilaiGrandTotal.setText(CurrencyUtil.format(gt));
        hitungKembalian();
    }

    private void hitungKembalian() {
        BigDecimal diskon = PenjualanController.parseNominal(txtDiskon.getText());
        if (diskon == null) diskon = BigDecimal.ZERO;
        BigDecimal gt    = PenjualanController.hitungGrandTotal(
                keranjang, diskon, BigDecimal.ZERO);
        BigDecimal bayar = PenjualanController.parseNominal(txtBayar.getText());
        if (bayar == null) bayar = BigDecimal.ZERO;
        BigDecimal kemb  = PenjualanController.hitungKembalian(bayar, gt);
        lblNilaiKembalian.setText(CurrencyUtil.format(kemb));
        lblNilaiKembalian.setForeground(
                kemb.compareTo(BigDecimal.ZERO) >= 0
                ? new java.awt.Color(25, 135, 84)
                : new java.awt.Color(220, 53, 69));
    }

    private void refreshSemua() { refreshTabelKeranjang(); refreshTotals(); }

    private void tampilkanStatus(boolean sukses, String pesan) {
        lblStatus.setForeground(sukses
                ? new java.awt.Color(25, 135, 84)
                : new java.awt.Color(204, 51, 51));
        lblStatus.setText(pesan);
        lblStatus.setVisible(true);
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        bgMetode = new javax.swing.ButtonGroup();
        pnlHeader = new javax.swing.JPanel();
        lblIconHeader = new javax.swing.JLabel();
        lblJudulHeader = new javax.swing.JLabel();
        lblSep = new javax.swing.JLabel();
        lblKasir = new javax.swing.JLabel();
        lblTanggal = new javax.swing.JLabel();
        pnlBody = new javax.swing.JPanel();
        pnlHistori = new javax.swing.JPanel();
        pnlHistoriHead = new javax.swing.JPanel();
        lblHistoriJudul = new javax.swing.JLabel();
        btnRefreshHistori = new javax.swing.JButton();
        scrollHistori = new javax.swing.JScrollPane();
        tblHistori = new javax.swing.JTable();
        lblHistoriHint = new javax.swing.JLabel();
        pnlTengah = new javax.swing.JPanel();
        pnlCari = new javax.swing.JPanel();
        lblCariBarang = new javax.swing.JLabel();
        txtCariBarang = new javax.swing.JTextField();
        btnTambahItem = new javax.swing.JButton();
        lblStatus = new javax.swing.JLabel();
        pnlKeranjang = new javax.swing.JPanel();
        pnlKeranjangHead = new javax.swing.JPanel();
        lblKeranjang = new javax.swing.JLabel();
        lblJumlahItem = new javax.swing.JLabel();
        btnHapusItem = new javax.swing.JButton();
        scrollKeranjang = new javax.swing.JScrollPane();
        tblKeranjang = new javax.swing.JTable();
        pnlKanan = new javax.swing.JPanel();
        lblCustomer = new javax.swing.JLabel();
        cmbCustomer = new javax.swing.JComboBox<>();
        pnlRingkasan = new javax.swing.JPanel();
        lblSubtotal = new javax.swing.JLabel();
        lblNilaiSubtotal = new javax.swing.JLabel();
        lblDiskon = new javax.swing.JLabel();
        lblNilaiDiskonVal = new javax.swing.JLabel();
        txtDiskon = new javax.swing.JTextField();
        sepTotal = new javax.swing.JSeparator();
        lblGrandTotal = new javax.swing.JLabel();
        lblNilaiGrandTotal = new javax.swing.JLabel();
        lblMetodeBayar = new javax.swing.JLabel();
        pnlMetode = new javax.swing.JPanel();
        rbTunai = new javax.swing.JRadioButton();
        rbKartu = new javax.swing.JRadioButton();
        rbTransfer = new javax.swing.JRadioButton();
        lblBayar = new javax.swing.JLabel();
        txtBayar = new javax.swing.JTextField();
        lblKembalian = new javax.swing.JLabel();
        lblNilaiKembalian = new javax.swing.JLabel();
        lblCatatan = new javax.swing.JLabel();
        txtCatatan = new javax.swing.JTextField();
        pnlTombol = new javax.swing.JPanel();
        btnProses = new javax.swing.JButton();
        btnReset = new javax.swing.JButton();

        bgMetode.add(rbTunai);
        bgMetode.add(rbKartu);
        bgMetode.add(rbTransfer);

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Starline SRMS — POS Penjualan");
        setMinimumSize(new java.awt.Dimension(1180, 640));

        // ── HEADER (tinggi 56px — samakan dengan seluruh form lain) ───────
        pnlHeader.setBackground(new java.awt.Color(0, 84, 166));
        pnlHeader.setPreferredSize(new java.awt.Dimension(1180, 56));

        // Teks fallback "●" putih — diganti icon SVG asli di applyIcons()
        lblIconHeader.setText("\u25CF");
        lblIconHeader.setForeground(new java.awt.Color(255, 255, 255));
        lblIconHeader.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 18));
        lblIconHeader.setPreferredSize(new java.awt.Dimension(24, 24));

        lblJudulHeader.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 16));
        lblJudulHeader.setForeground(new java.awt.Color(255, 255, 255));
        lblJudulHeader.setText("POS Penjualan");

        lblSep.setForeground(new java.awt.Color(100, 140, 200));
        lblSep.setText("|");

        lblKasir.setForeground(new java.awt.Color(207, 226, 255));
        lblKasir.setText("Kasir: -");

        lblTanggal.setForeground(new java.awt.Color(207, 226, 255));
        lblTanggal.setText("-");

        javax.swing.GroupLayout pnlHeaderLayout = new javax.swing.GroupLayout(pnlHeader);
        pnlHeader.setLayout(pnlHeaderLayout);
        pnlHeaderLayout.setHorizontalGroup(
            pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHeaderLayout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addComponent(lblIconHeader)
                .addGap(10, 10, 10)
                .addComponent(lblJudulHeader)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(lblKasir)
                .addGap(10, 10, 10)
                .addComponent(lblSep)
                .addGap(10, 10, 10)
                .addComponent(lblTanggal)
                .addGap(20, 20, 20))
        );
        pnlHeaderLayout.setVerticalGroup(
            pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
            .addComponent(lblIconHeader)
            .addComponent(lblJudulHeader)
            .addComponent(lblKasir)
            .addComponent(lblSep)
            .addComponent(lblTanggal)
        );

        // ── BODY ────────────────────────────────────────────────────────
        pnlBody.setBackground(new java.awt.Color(240, 242, 245));

        // ── HISTORI (kiri, 260px) ────────────────────────────────────────
        pnlHistori.setBackground(new java.awt.Color(255, 255, 255));
        pnlHistori.setBorder(javax.swing.BorderFactory.createLineBorder(
                new java.awt.Color(218, 224, 232)));

        pnlHistoriHead.setBackground(new java.awt.Color(0, 84, 166));

        lblHistoriJudul.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 12));
        lblHistoriJudul.setForeground(new java.awt.Color(255, 255, 255));
        lblHistoriJudul.setText("Histori Penjualan");

        btnRefreshHistori.setText("\u21BB");
        btnRefreshHistori.setForeground(new java.awt.Color(255, 255, 255));
        btnRefreshHistori.setBackground(new java.awt.Color(0, 70, 150));
        btnRefreshHistori.setFocusPainted(false);
        btnRefreshHistori.setBorderPainted(false);
        btnRefreshHistori.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 14));
        btnRefreshHistori.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                muatHistori();
            }
        });

        javax.swing.GroupLayout pnlHistoriHeadLayout = new javax.swing.GroupLayout(pnlHistoriHead);
        pnlHistoriHead.setLayout(pnlHistoriHeadLayout);
        pnlHistoriHeadLayout.setHorizontalGroup(
            pnlHistoriHeadLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHistoriHeadLayout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addComponent(lblHistoriJudul)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnRefreshHistori, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
        pnlHistoriHeadLayout.setVerticalGroup(
            pnlHistoriHeadLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
            .addComponent(lblHistoriJudul)
            .addComponent(btnRefreshHistori, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
        );

        tblHistori.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {},
            new String [] {"No. Trx", "Tanggal", "Total", "Status"}
        ) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        });
        tblHistori.setRowHeight(25);
        tblHistori.setSelectionBackground(new java.awt.Color(207, 226, 255));
        tblHistori.setShowGrid(false);
        tblHistori.setIntercellSpacing(new java.awt.Dimension(0, 1));
        tblHistori.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 11));
        tblHistori.getTableHeader().setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 11));
        tblHistori.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        scrollHistori.setViewportView(tblHistori);

        lblHistoriHint.setFont(new java.awt.Font("SansSerif", java.awt.Font.ITALIC, 10));
        lblHistoriHint.setForeground(new java.awt.Color(130, 140, 155));
        lblHistoriHint.setText("Klik baris untuk lihat detail");
        lblHistoriHint.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);

        javax.swing.GroupLayout pnlHistoriLayout = new javax.swing.GroupLayout(pnlHistori);
        pnlHistori.setLayout(pnlHistoriLayout);
        pnlHistoriLayout.setHorizontalGroup(
            pnlHistoriLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlHistoriHead, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(scrollHistori, javax.swing.GroupLayout.DEFAULT_SIZE, 260, Short.MAX_VALUE)
            .addComponent(lblHistoriHint, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        pnlHistoriLayout.setVerticalGroup(
            pnlHistoriLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHistoriLayout.createSequentialGroup()
                .addComponent(pnlHistoriHead, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addComponent(scrollHistori, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(3, 3, 3)
                .addComponent(lblHistoriHint)
                .addGap(3, 3, 3))
        );

        // ── TENGAH (cari + keranjang, flex) ─────────────────────────────
        pnlTengah.setBackground(new java.awt.Color(240, 242, 245));

        pnlCari.setBackground(new java.awt.Color(255, 255, 255));
        pnlCari.setBorder(javax.swing.BorderFactory.createLineBorder(
                new java.awt.Color(218, 224, 232)));

        lblCariBarang.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 12));
        lblCariBarang.setText("Cari / Scan Barang");

        txtCariBarang.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 14));
        txtCariBarang.setToolTipText("Ketik kode, PLU, atau nama barang lalu tekan Enter");

        btnTambahItem.setBackground(new java.awt.Color(25, 135, 84));
        btnTambahItem.setForeground(new java.awt.Color(255, 255, 255));
        btnTambahItem.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 13));
        btnTambahItem.setText("Tambah");
        btnTambahItem.setFocusPainted(false);
        btnTambahItem.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTambahItemActionPerformed(evt);
            }
        });

        lblStatus.setForeground(new java.awt.Color(204, 51, 51));
        lblStatus.setText(" ");
        lblStatus.setVisible(false);
        lblStatus.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 11));

        javax.swing.GroupLayout pnlCariLayout = new javax.swing.GroupLayout(pnlCari);
        pnlCari.setLayout(pnlCariLayout);
        pnlCariLayout.setHorizontalGroup(
            pnlCariLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlCariLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlCariLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblCariBarang)
                    .addGroup(pnlCariLayout.createSequentialGroup()
                        .addComponent(txtCariBarang, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGap(8, 8, 8)
                        .addComponent(btnTambahItem, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(lblStatus, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        pnlCariLayout.setVerticalGroup(
            pnlCariLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlCariLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblCariBarang)
                .addGap(5, 5, 5)
                .addGroup(pnlCariLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(txtCariBarang, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnTambahItem, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(3, 3, 3)
                .addComponent(lblStatus)
                .addContainerGap())
        );

        pnlKeranjang.setBackground(new java.awt.Color(255, 255, 255));
        pnlKeranjang.setBorder(javax.swing.BorderFactory.createLineBorder(
                new java.awt.Color(218, 224, 232)));

        pnlKeranjangHead.setBackground(new java.awt.Color(248, 249, 252));
        pnlKeranjangHead.setBorder(javax.swing.BorderFactory.createMatteBorder(
                0, 0, 1, 0, new java.awt.Color(218, 224, 232)));

        lblKeranjang.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 13));
        lblKeranjang.setText("Keranjang Belanja");

        lblJumlahItem.setForeground(new java.awt.Color(108, 117, 125));
        lblJumlahItem.setText("0 item");
        lblJumlahItem.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 12));

        btnHapusItem.setBackground(new java.awt.Color(220, 53, 69));
        btnHapusItem.setForeground(new java.awt.Color(255, 255, 255));
        btnHapusItem.setText("Hapus Item");
        btnHapusItem.setFocusPainted(false);
        btnHapusItem.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 12));
        btnHapusItem.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnHapusItemActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout pnlKeranjangHeadLayout = new javax.swing.GroupLayout(pnlKeranjangHead);
        pnlKeranjangHead.setLayout(pnlKeranjangHeadLayout);
        pnlKeranjangHeadLayout.setHorizontalGroup(
            pnlKeranjangHeadLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlKeranjangHeadLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(lblKeranjang)
                .addGap(10, 10, 10)
                .addComponent(lblJumlahItem)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnHapusItem)
                .addGap(8, 8, 8))
        );
        pnlKeranjangHeadLayout.setVerticalGroup(
            pnlKeranjangHeadLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
            .addComponent(lblKeranjang)
            .addComponent(lblJumlahItem)
            .addComponent(btnHapusItem, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
        );

        tblKeranjang.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {},
            new String [] {"#", "Kode", "Nama Barang", "Qty", "Harga", "Subtotal"}
        ));
        tblKeranjang.setRowHeight(28);
        tblKeranjang.setSelectionBackground(new java.awt.Color(207, 226, 255));
        tblKeranjang.setShowGrid(false);
        tblKeranjang.setIntercellSpacing(new java.awt.Dimension(0, 1));
        scrollKeranjang.setViewportView(tblKeranjang);

        javax.swing.GroupLayout pnlKeranjangLayout = new javax.swing.GroupLayout(pnlKeranjang);
        pnlKeranjang.setLayout(pnlKeranjangLayout);
        pnlKeranjangLayout.setHorizontalGroup(
            pnlKeranjangLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlKeranjangHead, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(scrollKeranjang, javax.swing.GroupLayout.DEFAULT_SIZE, 400, Short.MAX_VALUE)
        );
        pnlKeranjangLayout.setVerticalGroup(
            pnlKeranjangLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlKeranjangLayout.createSequentialGroup()
                .addComponent(pnlKeranjangHead, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addComponent(scrollKeranjang, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout pnlTengahLayout = new javax.swing.GroupLayout(pnlTengah);
        pnlTengah.setLayout(pnlTengahLayout);
        pnlTengahLayout.setHorizontalGroup(
            pnlTengahLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlCari, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(pnlKeranjang, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        pnlTengahLayout.setVerticalGroup(
            pnlTengahLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTengahLayout.createSequentialGroup()
                .addComponent(pnlCari, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(pnlKeranjang, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        // ── KANAN (pembayaran, 295px) ────────────────────────────────────
        pnlKanan.setBackground(new java.awt.Color(255, 255, 255));
        pnlKanan.setBorder(javax.swing.BorderFactory.createLineBorder(
                new java.awt.Color(218, 224, 232)));
        pnlKanan.setPreferredSize(new java.awt.Dimension(295, 580));

        lblCustomer.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 12));
        lblCustomer.setText("Customer");

        cmbCustomer.setPreferredSize(new java.awt.Dimension(100, 30));

        // Ringkasan total
        pnlRingkasan.setBackground(new java.awt.Color(245, 247, 250));
        pnlRingkasan.setBorder(javax.swing.BorderFactory.createLineBorder(
                new java.awt.Color(218, 224, 232)));

        lblSubtotal.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 12));
        lblSubtotal.setForeground(new java.awt.Color(90, 100, 115));
        lblSubtotal.setText("Subtotal");

        lblNilaiSubtotal.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 14));
        lblNilaiSubtotal.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lblNilaiSubtotal.setText("Rp 0");

        lblDiskon.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 12));
        lblDiskon.setForeground(new java.awt.Color(90, 100, 115));
        lblDiskon.setText("Diskon (Rp)");

        lblNilaiDiskonVal.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 13));
        lblNilaiDiskonVal.setForeground(new java.awt.Color(220, 53, 69));
        lblNilaiDiskonVal.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lblNilaiDiskonVal.setText("- Rp 0");

        txtDiskon.setText("0");
        txtDiskon.setHorizontalAlignment(javax.swing.JTextField.RIGHT);
        txtDiskon.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 13));

        sepTotal.setForeground(new java.awt.Color(218, 224, 232));

        lblGrandTotal.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 13));
        lblGrandTotal.setText("TOTAL BAYAR");

        lblNilaiGrandTotal.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 22));
        lblNilaiGrandTotal.setForeground(new java.awt.Color(0, 84, 166));
        lblNilaiGrandTotal.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lblNilaiGrandTotal.setText("Rp 0");

        javax.swing.GroupLayout pnlRingkasanLayout = new javax.swing.GroupLayout(pnlRingkasan);
        pnlRingkasan.setLayout(pnlRingkasanLayout);
        pnlRingkasanLayout.setHorizontalGroup(
            pnlRingkasanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlRingkasanLayout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addGroup(pnlRingkasanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlRingkasanLayout.createSequentialGroup()
                        .addComponent(lblSubtotal)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(lblNilaiSubtotal))
                    .addGroup(pnlRingkasanLayout.createSequentialGroup()
                        .addComponent(lblDiskon)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(lblNilaiDiskonVal))
                    .addComponent(txtDiskon, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(sepTotal, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(lblGrandTotal)
                    .addComponent(lblNilaiGrandTotal, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(10, 10, 10))
        );
        pnlRingkasanLayout.setVerticalGroup(
            pnlRingkasanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlRingkasanLayout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addGroup(pnlRingkasanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblSubtotal)
                    .addComponent(lblNilaiSubtotal))
                .addGap(6, 6, 6)
                .addGroup(pnlRingkasanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblDiskon)
                    .addComponent(lblNilaiDiskonVal))
                .addGap(4, 4, 4)
                .addComponent(txtDiskon, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(sepTotal, javax.swing.GroupLayout.PREFERRED_SIZE, 2, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(6, 6, 6)
                .addComponent(lblGrandTotal)
                .addGap(4, 4, 4)
                .addComponent(lblNilaiGrandTotal)
                .addGap(10, 10, 10))
        );

        lblMetodeBayar.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 12));
        lblMetodeBayar.setText("Metode Pembayaran");

        pnlMetode.setBackground(new java.awt.Color(255, 255, 255));
        rbTunai.setBackground(new java.awt.Color(255, 255, 255));
        rbTunai.setSelected(true);
        rbTunai.setText("Tunai");
        rbKartu.setBackground(new java.awt.Color(255, 255, 255));
        rbKartu.setText("Kartu");
        rbTransfer.setBackground(new java.awt.Color(255, 255, 255));
        rbTransfer.setText("Transfer");

        javax.swing.GroupLayout pnlMetodeLayout = new javax.swing.GroupLayout(pnlMetode);
        pnlMetode.setLayout(pnlMetodeLayout);
        pnlMetodeLayout.setHorizontalGroup(
            pnlMetodeLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlMetodeLayout.createSequentialGroup()
                .addComponent(rbTunai).addGap(12, 12, 12)
                .addComponent(rbKartu).addGap(12, 12, 12)
                .addComponent(rbTransfer)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        pnlMetodeLayout.setVerticalGroup(
            pnlMetodeLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
            .addComponent(rbTunai).addComponent(rbKartu).addComponent(rbTransfer)
        );

        lblBayar.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 12));
        lblBayar.setText("Jumlah Bayar (Rp)");

        txtBayar.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 18));
        txtBayar.setHorizontalAlignment(javax.swing.JTextField.RIGHT);
        txtBayar.setToolTipText("Masukkan jumlah uang yang diterima");

        lblKembalian.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 12));
        lblKembalian.setText("Kembalian");

        lblNilaiKembalian.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 24));
        lblNilaiKembalian.setForeground(new java.awt.Color(25, 135, 84));
        lblNilaiKembalian.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lblNilaiKembalian.setText("Rp 0");

        lblCatatan.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 12));
        lblCatatan.setText("Catatan (opsional)");
        txtCatatan.setToolTipText("Catatan opsional");

        pnlTombol.setBackground(new java.awt.Color(255, 255, 255));

        btnProses.setBackground(new java.awt.Color(0, 84, 166));
        btnProses.setForeground(new java.awt.Color(255, 255, 255));
        btnProses.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 14));
        btnProses.setText("PROSES TRANSAKSI");
        btnProses.setFocusPainted(false);
        btnProses.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnProsesActionPerformed(evt);
            }
        });

        btnReset.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 12));
        btnReset.setForeground(new java.awt.Color(100, 100, 100));
        btnReset.setText("Reset Form");
        btnReset.setFocusPainted(false);
        btnReset.setBorder(javax.swing.BorderFactory.createLineBorder(
                new java.awt.Color(210, 215, 220)));
        btnReset.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnResetActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout pnlTombolLayout = new javax.swing.GroupLayout(pnlTombol);
        pnlTombol.setLayout(pnlTombolLayout);
        pnlTombolLayout.setHorizontalGroup(
            pnlTombolLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(btnProses, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(btnReset, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        pnlTombolLayout.setVerticalGroup(
            pnlTombolLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTombolLayout.createSequentialGroup()
                .addComponent(btnProses, javax.swing.GroupLayout.PREFERRED_SIZE, 46, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(btnReset, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        // Layout pnlKanan
        javax.swing.GroupLayout pnlKananLayout = new javax.swing.GroupLayout(pnlKanan);
        pnlKanan.setLayout(pnlKananLayout);
        pnlKananLayout.setHorizontalGroup(
            pnlKananLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlKananLayout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addGroup(pnlKananLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblCustomer)
                    .addComponent(cmbCustomer, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(pnlRingkasan, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(lblMetodeBayar)
                    .addComponent(pnlMetode, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(lblBayar)
                    .addComponent(txtBayar, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(lblKembalian)
                    .addComponent(lblNilaiKembalian, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(lblCatatan)
                    .addComponent(txtCatatan, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(pnlTombol, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(14, 14, 14))
        );
        pnlKananLayout.setVerticalGroup(
            pnlKananLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlKananLayout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(lblCustomer)
                .addGap(4, 4, 4)
                .addComponent(cmbCustomer, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(pnlRingkasan, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(lblMetodeBayar)
                .addGap(6, 6, 6)
                .addComponent(pnlMetode, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(lblBayar)
                .addGap(4, 4, 4)
                .addComponent(txtBayar, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(lblKembalian)
                .addGap(4, 4, 4)
                .addComponent(lblNilaiKembalian)
                .addGap(10, 10, 10)
                .addComponent(lblCatatan)
                .addGap(4, 4, 4)
                .addComponent(txtCatatan, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(pnlTombol, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(14, 14, 14))
        );

        // ── BODY layout 3-kolom ─────────────────────────────────────────
        javax.swing.GroupLayout pnlBodyLayout = new javax.swing.GroupLayout(pnlBody);
        pnlBody.setLayout(pnlBodyLayout);
        pnlBodyLayout.setHorizontalGroup(
            pnlBodyLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlBodyLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(pnlHistori, javax.swing.GroupLayout.PREFERRED_SIZE, 260, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(pnlTengah, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(10, 10, 10)
                .addComponent(pnlKanan, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12))
        );
        pnlBodyLayout.setVerticalGroup(
            pnlBodyLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlBodyLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(pnlBodyLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(pnlHistori, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(pnlTengah, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(pnlKanan, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(12, 12, 12))
        );

        // ── ROOT ────────────────────────────────────────────────────────
        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlHeader, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(pnlBody, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(pnlHeader, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addComponent(pnlBody, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(() -> new PenjualanForm().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.ButtonGroup bgMetode;
    private javax.swing.JButton btnHapusItem;
    private javax.swing.JButton btnProses;
    private javax.swing.JButton btnReset;
    private javax.swing.JButton btnRefreshHistori;
    private javax.swing.JButton btnTambahItem;
    private javax.swing.JComboBox<Customer> cmbCustomer;
    private javax.swing.JLabel lblBayar;
    private javax.swing.JLabel lblCariBarang;
    private javax.swing.JLabel lblCatatan;
    private javax.swing.JLabel lblCustomer;
    private javax.swing.JLabel lblDiskon;
    private javax.swing.JLabel lblGrandTotal;
    private javax.swing.JLabel lblHistoriHint;
    private javax.swing.JLabel lblHistoriJudul;
    private javax.swing.JLabel lblIconHeader;
    private javax.swing.JLabel lblJudulHeader;
    private javax.swing.JLabel lblJumlahItem;
    private javax.swing.JLabel lblKasir;
    private javax.swing.JLabel lblKembalian;
    private javax.swing.JLabel lblKeranjang;
    private javax.swing.JLabel lblMetodeBayar;
    private javax.swing.JLabel lblNilaiDiskonVal;
    private javax.swing.JLabel lblNilaiGrandTotal;
    private javax.swing.JLabel lblNilaiKembalian;
    private javax.swing.JLabel lblNilaiSubtotal;
    private javax.swing.JLabel lblSep;
    private javax.swing.JLabel lblStatus;
    private javax.swing.JLabel lblSubtotal;
    private javax.swing.JLabel lblTanggal;
    private javax.swing.JPanel pnlBody;
    private javax.swing.JPanel pnlCari;
    private javax.swing.JPanel pnlHistori;
    private javax.swing.JPanel pnlHistoriHead;
    private javax.swing.JPanel pnlKanan;
    private javax.swing.JPanel pnlKeranjang;
    private javax.swing.JPanel pnlKeranjangHead;
    private javax.swing.JPanel pnlMetode;
    private javax.swing.JPanel pnlRingkasan;
    private javax.swing.JPanel pnlTengah;
    private javax.swing.JPanel pnlTombol;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JRadioButton rbKartu;
    private javax.swing.JRadioButton rbTransfer;
    private javax.swing.JRadioButton rbTunai;
    private javax.swing.JScrollPane scrollHistori;
    private javax.swing.JScrollPane scrollKeranjang;
    private javax.swing.JSeparator sepTotal;
    private javax.swing.JTable tblHistori;
    private javax.swing.JTable tblKeranjang;
    private javax.swing.JTextField txtBayar;
    private javax.swing.JTextField txtCariBarang;
    private javax.swing.JTextField txtCatatan;
    private javax.swing.JTextField txtDiskon;
    // End of variables declaration//GEN-END:variables
}
