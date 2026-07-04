/*
 * PembelianForm v3 — Layout 3-panel (Histori | Item | Bayar), MIRIP PenjualanForm
 * persis sesuai permintaan: histori riwayat pembelian di panel kiri (klik baris
 * untuk lihat rincian), input cari+qty+harga di tengah, ringkasan+pembayaran
 * di kanan. Semua API 100% memakai kode yang sudah ada di project ini
 * (TransaksiDAO.insertPembelian() sudah benar sesuai skema tabel `transaksi`
 * tipe PEMBELIAN — tidak perlu perubahan database).
 */
package com.app.starline.view.transaksi;

import com.app.starline.config.SessionManager;
import com.app.starline.controller.PembelianController;
import com.app.starline.dao.SupplierDAO;
import com.app.starline.dao.TransaksiDAO;
import com.app.starline.model.Barang;
import com.app.starline.model.Supplier;
import com.app.starline.model.TransaksiDetail;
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
 * PembelianForm — Input pembelian barang dari supplier (stok masuk).
 *
 * Struktur (identik pola PenjualanForm):
 *   pnlHistori (KIRI, 260px) → riwayat 20 pembelian terakhir, klik baris untuk rincian
 *   pnlTengah  (TENGAH, flex) → cari barang + qty + harga beli, lalu tabel item
 *   pnlKanan   (KANAN, 300px) → supplier, ringkasan total, metode bayar, tombol proses
 *
 * Alur:
 *   1. Pilih supplier (opsional)
 *   2. Cari barang (live autocomplete), masukkan qty & harga beli
 *   3. Klik Tambah → masuk tabel item
 *   4. Isi jumlah bayar & metode, klik Proses Pembelian
 *   5. Stok barang bertambah secara atomik (TransaksiDAO.insertPembelian)
 *
 * CATATAN:
 *   • initComponents() → JANGAN diedit manual (Form Editor / Matisse).
 *   • applyIcons(), wireExtraEvents(), muatHistori(), dst → di luar GEN section.
 *
 * @author ekoAryanto
 */
public class PembelianForm extends javax.swing.JFrame {

    private final List<TransaksiDetail> items = new ArrayList<>();

    /** Barang yang baru dipilih lewat dropdown live search — lihat pilihBarangUntukDibeli(). */
    private Barang barangTerpilihDariDropdown = null;

    public PembelianForm() {
        initComponents();
        applyIcons();
        wireExtraEvents();
        muatComboSupplier();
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
        javax.swing.Icon icoHeader = IconUtil.getWhite("icon-pembelian", 22, 22);
        if (icoHeader != null) { lblIconHeader.setIcon(icoHeader); lblIconHeader.setText(null); }
        javax.swing.Icon icoAdd    = IconUtil.getWhite("icon-add",       16, 16);
        javax.swing.Icon icoDel    = IconUtil.getWhite("icon-delete",    16, 16);
        javax.swing.Icon icoProses = IconUtil.getWhite("icon-pembelian", 18, 18);
        javax.swing.Icon icoReset  = IconUtil.get("icon-refresh",   16, 16);
        if (icoAdd    != null) btnTambahItem.setIcon(icoAdd);
        if (icoDel    != null) btnHapusItem.setIcon(icoDel);
        if (icoProses != null) btnProses.setIcon(icoProses);
        if (icoReset  != null) btnReset.setIcon(icoReset);
    }

    // ====================================================================
    //  Load histori 20 pembelian terakhir ke panel kiri
    // ====================================================================
    private void muatHistori() {
        DefaultTableModel mdl = (DefaultTableModel) tblHistori.getModel();
        mdl.setRowCount(0);
        List<TransaksiDAO.RingkasanPembelian> list =
                TransaksiDAO.getRiwayatPembelian(20);
        for (TransaksiDAO.RingkasanPembelian r : list) {
            mdl.addRow(new Object[]{
                r.noTransaksi,
                r.tanggal,
                String.format("Rp %,.0f", r.grandTotal),
                r.status
            });
        }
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
        TransaksiDAO.DetailPembelian detail =
                TransaksiDAO.getDetailPembelian(noTransaksi);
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

        javax.swing.JPanel pInfo = new javax.swing.JPanel(
                new java.awt.GridLayout(0, 2, 4, 2));
        pInfo.setBorder(javax.swing.BorderFactory.createCompoundBorder(
            javax.swing.BorderFactory.createMatteBorder(0, 0, 1, 0,
                new java.awt.Color(222, 226, 230)),
            javax.swing.BorderFactory.createEmptyBorder(10, 14, 10, 14)));
        pInfo.setBackground(new java.awt.Color(245, 246, 248));
        addInfoRow(pInfo, "No. Pembelian", detail.noTransaksi);
        addInfoRow(pInfo, "Tanggal",       detail.tanggal);
        addInfoRow(pInfo, "Supplier",      detail.namaSupplier);
        addInfoRow(pInfo, "Metode",        detail.metodeBayar);
        addInfoRow(pInfo, "Status",        detail.status);
        addInfoRow(pInfo, "Grand Total",
                String.format("Rp %,.0f", detail.grandTotal));
        addInfoRow(pInfo, "Bayar",
                String.format("Rp %,.0f", detail.bayar));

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
        txtCariBarang.addActionListener(e -> btnTambahItemActionPerformed(null));

        // Live search autocomplete: dropdown saran barang muncul di bawah field.
        // Memilih satu akan mengisi nama barang & harga beli default dari
        // master, lalu fokus pindah ke qty.
        new com.app.starline.utils.LiveSearchAutocomplete<>(
                txtCariBarang,
                PembelianController::cariBarangList,
                b -> b.getKodeBarang() + "  —  " + b.getNamaBarang()
                        + "  (Stok: " + b.getStok() + ")",
                this::pilihBarangUntukDibeli
        );

        // Kalau teks diubah lagi setelah barang dipilih dari dropdown,
        // batalkan "ingatan" barang terpilih supaya btnTambahItem mencari
        // ulang dari teks, bukan memakai barang lama.
        txtCariBarang.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override public void insertUpdate(javax.swing.event.DocumentEvent e) { cekTeksBerubah(); }
            @Override public void removeUpdate(javax.swing.event.DocumentEvent e) { cekTeksBerubah(); }
            @Override public void changedUpdate(javax.swing.event.DocumentEvent e) { cekTeksBerubah(); }
            private void cekTeksBerubah() {
                if (barangTerpilihDariDropdown == null) return;
                // Cukup cek apakah field masih dimulai dengan kode barang terpilih.
                // Ini aman untuk semua format tampilan (autocomplete / manual ketik).
                String teks = txtCariBarang.getText();
                if (!teks.startsWith(barangTerpilihDariDropdown.getKodeBarang())) {
                    barangTerpilihDariDropdown = null;
                }
            }
        });

        txtBayar.addActionListener(e -> refreshTotals());
        txtDiskon.addActionListener(e -> refreshTotals());

        // Live-format ribuan: titik muncul langsung saat diketik
        CurrencyUtil.attachLiveFormat(txtHargaBeli);
        CurrencyUtil.attachLiveFormat(txtDiskon);
        CurrencyUtil.attachLiveFormat(txtBayar);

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

        tblItem.getModel().addTableModelListener(e -> {
            if (e.getType() == javax.swing.event.TableModelEvent.UPDATE && e.getColumn() == 3) {
                updateItemFromTable(e.getFirstRow());
            }
        });
    }

    /**
     * Dipanggil saat petugas memilih barang dari dropdown live search.
     * Mengisi nama barang & harga beli default ke field, lalu memindahkan
     * fokus ke qty (qty & harga beli untuk Pembelian harus dikonfirmasi
     * petugas dulu, karena bisa berubah setiap kali beli dari supplier).
     */
    private void pilihBarangUntukDibeli(Barang b) {
        barangTerpilihDariDropdown = b;
        txtCariBarang.setText(b.getKodeBarang() + " - " + b.getNamaBarang());
        if (b.getHargaBeli() != null) {
            txtHargaBeli.setText(CurrencyUtil.formatInput(b.getHargaBeli()));
        }
        txtQtyBeli.setText("1");
        txtQtyBeli.requestFocus();
        txtQtyBeli.selectAll();
    }

    private void muatComboSupplier() {
        List<Supplier> data = SupplierDAO.getAllAktif();
        DefaultComboBoxModel<Supplier> model = new DefaultComboBoxModel<>();
        model.addElement(null); // opsional
        for (Supplier s : data) model.addElement(s);
        cmbSupplier.setModel(model);
        cmbSupplier.setSelectedItem(null);
    }

    private void isiInfoSession() {
        lblPetugas.setText(SessionManager.getNamaLengkap()
                + " · " + SessionManager.getRole());
        lblTanggal.setText(LocalDate.now()
                .format(DateTimeFormatter.ofPattern("dd MMM yyyy")));
    }

    // ====================================================================
    //  Tambah item
    // ====================================================================
    private void btnTambahItemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTambahItemActionPerformed
        String keyword = txtCariBarang.getText().trim();
        if (keyword.isEmpty()) return;

        Barang b;
        if (barangTerpilihDariDropdown != null) {
            b = barangTerpilihDariDropdown;
        } else {
            // Jika keyword berformat "BRG-005 - Nama Barang" (dari autocomplete yg gagal tersimpan),
            // ekstrak hanya kode barang sebelum " - " untuk pencarian yang akurat.
            String searchKey = keyword;
            if (keyword.contains(" - ")) {
                searchKey = keyword.substring(0, keyword.indexOf(" - ")).trim();
            }
            b = PembelianController.cariBarang(searchKey);
        }
        barangTerpilihDariDropdown = null;

        if (b == null) {
            tampilkanStatus(false, "Barang \"" + keyword + "\" tidak ditemukan");
            return;
        }

        Integer qty = PembelianController.parseInt(txtQtyBeli.getText());
        BigDecimal harga = PembelianController.parseNominal(txtHargaBeli.getText());
        if (qty == null || qty <= 0) {
            tampilkanStatus(false, "Qty harus berupa angka lebih dari 0");
            return;
        }
        if (harga == null || harga.compareTo(BigDecimal.ZERO) < 0) {
            tampilkanStatus(false, "Harga beli tidak valid");
            return;
        }
        if (harga.compareTo(BigDecimal.ZERO) == 0 && b.getHargaBeli() != null) {
            harga = b.getHargaBeli();
        }

        for (TransaksiDetail d : items) {
            if (d.getBarangId() == b.getId()) {
                d.setQty(d.getQty() + qty);
                d.setHargaSatuan(harga);
                txtCariBarang.setText("");
                txtQtyBeli.setText("1");
                lblStatus.setVisible(false);
                refreshTabelItem();
                refreshTotals();
                txtCariBarang.requestFocus();
                return;
            }
        }

        TransaksiDetail item = new TransaksiDetail();
        item.setBarangId(b.getId());
        item.setKodeBarang(b.getKodeBarang());
        item.setNamaBarang(b.getNamaBarang());
        item.setHargaSatuan(harga);
        item.setQty(qty);
        item.setDiskon(BigDecimal.ZERO);
        item.setSatuan(b.getSatuan());
        item.setStokTersedia(b.getStok());
        items.add(item);

        txtCariBarang.setText("");
        txtQtyBeli.setText("1");
        txtHargaBeli.setText("0");
        lblStatus.setVisible(false);
        refreshTabelItem();
        refreshTotals();
        txtCariBarang.requestFocus();
    }//GEN-LAST:event_btnTambahItemActionPerformed

    private void btnHapusItemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHapusItemActionPerformed
        int row = tblItem.getSelectedRow();
        if (row < 0 || row >= items.size()) return;
        items.remove(row);
        refreshTabelItem();
        refreshTotals();
    }//GEN-LAST:event_btnHapusItemActionPerformed

    // ====================================================================
    //  Proses pembelian
    // ====================================================================
    private void btnProsesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnProsesActionPerformed
        if (items.isEmpty()) { tampilkanStatus(false, "Daftar item masih kosong"); return; }

        BigDecimal diskon = PembelianController.parseNominal(txtDiskon.getText());
        BigDecimal bayar  = PembelianController.parseNominal(txtBayar.getText());
        if (diskon == null || bayar == null) { tampilkanStatus(false, "Format angka tidak valid"); return; }

        Supplier sup = (Supplier) cmbSupplier.getSelectedItem();
        int supplierId = (sup != null) ? sup.getId() : 0;

        String metode = rbKartu.isSelected() ? "KARTU" : rbTransfer.isSelected() ? "TRANSFER" : "TUNAI";

        PembelianController.Result hasil = PembelianController.prosesPembelian(
                supplierId, items, diskon, bayar, metode, txtCatatan.getText().trim());

        if (hasil.success) {
            BigDecimal total = PembelianController.hitungTotal(items);
            BigDecimal grandTotal = total.subtract(diskon != null ? diskon : BigDecimal.ZERO).max(BigDecimal.ZERO);
            javax.swing.JOptionPane.showMessageDialog(this,
                    "Pembelian BERHASIL!\n\n"
                    + "No. Pembelian : " + hasil.noPembelian + "\n"
                    + "Grand Total   : " + CurrencyUtil.format(grandTotal) + "\n"
                    + "Bayar         : " + CurrencyUtil.format(bayar),
                    "Berhasil", javax.swing.JOptionPane.INFORMATION_MESSAGE);
            resetForm();
            muatHistori(); // refresh histori setelah pembelian baru masuk
        } else {
            tampilkanStatus(false, hasil.message);
        }
    }//GEN-LAST:event_btnProsesActionPerformed

    private void btnResetActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnResetActionPerformed
        resetForm();
    }//GEN-LAST:event_btnResetActionPerformed

    private void resetForm() {
        items.clear();
        refreshTabelItem();
        txtCariBarang.setText("");
        txtQtyBeli.setText("1");
        txtHargaBeli.setText("0");
        txtDiskon.setText("0");
        txtBayar.setText("0");
        txtCatatan.setText("");
        rbTunai.setSelected(true);
        lblStatus.setVisible(false);
        cmbSupplier.setSelectedItem(null);
        refreshTotals();
        txtCariBarang.requestFocus();
    }

    private void refreshTabelItem() {
        DefaultTableModel model = new DefaultTableModel(
                new Object[]{"#", "Kode", "Nama Barang", "Qty", "Harga Beli", "Subtotal"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return c == 3; }
        };
        for (int i = 0; i < items.size(); i++) {
            TransaksiDetail d = items.get(i);
            model.addRow(new Object[]{
                i + 1, d.getKodeBarang(), d.getNamaBarang(), d.getQty(),
                CurrencyUtil.format(d.getHargaSatuan()),
                CurrencyUtil.format(d.getSubtotal())
            });
        }
        tblItem.setModel(model);
        model.addTableModelListener(e -> {
            if (e.getType() == javax.swing.event.TableModelEvent.UPDATE && e.getColumn() == 3)
                javax.swing.SwingUtilities.invokeLater(() -> {
                    updateItemFromTable(e.getFirstRow());
                    refreshTabelItem();
                    refreshTotals();
                });
        });
        tblItem.getColumnModel().getColumn(0).setMaxWidth(35);
        tblItem.getColumnModel().getColumn(1).setPreferredWidth(80);
        tblItem.getColumnModel().getColumn(3).setMaxWidth(60);

        com.app.starline.view.component.TableRenderer.terapkanZebra(tblItem);
        tblItem.getColumnModel().getColumn(3).setCellRenderer(com.app.starline.view.component.TableRenderer.rataKanan());
        tblItem.getColumnModel().getColumn(4).setCellRenderer(com.app.starline.view.component.TableRenderer.rataKanan());
        tblItem.getColumnModel().getColumn(5).setCellRenderer(com.app.starline.view.component.TableRenderer.rataKanan());

        lblJumlahItem.setText(items.size() + " item");
    }

    private void updateItemFromTable(int row) {
        if (row < 0 || row >= items.size()) return;
        try {
            int qty = Integer.parseInt(tblItem.getValueAt(row, 3).toString().trim());
            if (qty <= 0) items.remove(row);
            else items.get(row).setQty(qty);
        } catch (NumberFormatException ex) { /* abaikan */ }
    }

    private void refreshTotals() {
        BigDecimal diskon = PembelianController.parseNominal(txtDiskon.getText());
        if (diskon == null) diskon = BigDecimal.ZERO;
        BigDecimal total = PembelianController.hitungTotal(items);
        BigDecimal grandTotal = total.subtract(diskon);
        lblNilaiSubtotal.setText(CurrencyUtil.format(total));
        lblNilaiDiskonVal.setText("- " + CurrencyUtil.format(diskon));
        lblNilaiGrandTotal.setText(CurrencyUtil.format(grandTotal.max(BigDecimal.ZERO)));
    }

    private void refreshSemua() { refreshTabelItem(); refreshTotals(); }

    private void tampilkanStatus(boolean sukses, String pesan) {
        lblStatus.setForeground(sukses ? new java.awt.Color(25, 135, 84) : new java.awt.Color(204, 51, 51));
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
        lblPetugas = new javax.swing.JLabel();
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
        lblQtyBeli = new javax.swing.JLabel();
        txtQtyBeli = new javax.swing.JTextField();
        lblHargaBeliInput = new javax.swing.JLabel();
        txtHargaBeli = new javax.swing.JTextField();
        btnTambahItem = new javax.swing.JButton();
        lblStatus = new javax.swing.JLabel();
        pnlItem = new javax.swing.JPanel();
        pnlItemHeader = new javax.swing.JPanel();
        lblDaftarItem = new javax.swing.JLabel();
        lblJumlahItem = new javax.swing.JLabel();
        btnHapusItem = new javax.swing.JButton();
        scrollItem = new javax.swing.JScrollPane();
        tblItem = new javax.swing.JTable();
        pnlKanan = new javax.swing.JPanel();
        lblSupplier = new javax.swing.JLabel();
        cmbSupplier = new javax.swing.JComboBox<>();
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
        lblCatatan = new javax.swing.JLabel();
        txtCatatan = new javax.swing.JTextField();
        pnlTombol = new javax.swing.JPanel();
        btnProses = new javax.swing.JButton();
        btnReset = new javax.swing.JButton();

        bgMetode.add(rbTunai);
        bgMetode.add(rbKartu);
        bgMetode.add(rbTransfer);

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Starline SRMS — Pembelian Barang");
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
        lblJudulHeader.setText("Pembelian Barang (Stok Masuk)");

        lblSep.setForeground(new java.awt.Color(100, 140, 200));
        lblSep.setText("|");

        lblPetugas.setForeground(new java.awt.Color(207, 226, 255));
        lblPetugas.setText("Petugas: -");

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
                .addComponent(lblPetugas)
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
            .addComponent(lblPetugas)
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
        lblHistoriJudul.setText("Histori Pembelian");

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

        // ── TENGAH (cari + daftar item, flex) ────────────────────────────
        pnlTengah.setBackground(new java.awt.Color(240, 242, 245));

        pnlCari.setBackground(new java.awt.Color(255, 255, 255));
        pnlCari.setBorder(javax.swing.BorderFactory.createLineBorder(
                new java.awt.Color(218, 224, 232)));

        lblCariBarang.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 12));
        lblCariBarang.setText("Cari Barang");

        txtCariBarang.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 14));
        txtCariBarang.setToolTipText("Ketik kode, PLU, atau nama barang");

        lblQtyBeli.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 12));
        lblQtyBeli.setText("Qty");

        txtQtyBeli.setText("1");
        txtQtyBeli.setHorizontalAlignment(javax.swing.JTextField.RIGHT);
        txtQtyBeli.setPreferredSize(new java.awt.Dimension(70, 30));

        lblHargaBeliInput.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 12));
        lblHargaBeliInput.setText("Harga Beli (Rp)");

        txtHargaBeli.setText("0");
        txtHargaBeli.setHorizontalAlignment(javax.swing.JTextField.RIGHT);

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
                        .addComponent(lblQtyBeli)
                        .addGap(4, 4, 4)
                        .addComponent(txtQtyBeli, javax.swing.GroupLayout.PREFERRED_SIZE, 60, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(pnlCariLayout.createSequentialGroup()
                        .addComponent(lblHargaBeliInput)
                        .addGap(8, 8, 8)
                        .addComponent(txtHargaBeli, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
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
                    .addComponent(lblQtyBeli)
                    .addComponent(txtQtyBeli, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(8, 8, 8)
                .addGroup(pnlCariLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lblHargaBeliInput)
                    .addComponent(txtHargaBeli, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnTambahItem, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(3, 3, 3)
                .addComponent(lblStatus)
                .addContainerGap())
        );

        pnlItem.setBackground(new java.awt.Color(255, 255, 255));
        pnlItem.setBorder(javax.swing.BorderFactory.createLineBorder(
                new java.awt.Color(218, 224, 232)));

        pnlItemHeader.setBackground(new java.awt.Color(248, 249, 252));
        pnlItemHeader.setBorder(javax.swing.BorderFactory.createMatteBorder(
                0, 0, 1, 0, new java.awt.Color(218, 224, 232)));

        lblDaftarItem.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 13));
        lblDaftarItem.setText("Daftar Item Pembelian");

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

        javax.swing.GroupLayout pnlItemHeaderLayout = new javax.swing.GroupLayout(pnlItemHeader);
        pnlItemHeader.setLayout(pnlItemHeaderLayout);
        pnlItemHeaderLayout.setHorizontalGroup(
            pnlItemHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlItemHeaderLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(lblDaftarItem)
                .addGap(10, 10, 10)
                .addComponent(lblJumlahItem)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnHapusItem)
                .addGap(8, 8, 8))
        );
        pnlItemHeaderLayout.setVerticalGroup(
            pnlItemHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
            .addComponent(lblDaftarItem)
            .addComponent(lblJumlahItem)
            .addComponent(btnHapusItem, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
        );

        tblItem.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {},
            new String [] {"#", "Kode", "Nama Barang", "Qty", "Harga Beli", "Subtotal"}
        ));
        tblItem.setRowHeight(28);
        tblItem.setSelectionBackground(new java.awt.Color(207, 226, 255));
        tblItem.setShowGrid(false);
        tblItem.setIntercellSpacing(new java.awt.Dimension(0, 1));
        scrollItem.setViewportView(tblItem);

        javax.swing.GroupLayout pnlItemLayout = new javax.swing.GroupLayout(pnlItem);
        pnlItem.setLayout(pnlItemLayout);
        pnlItemLayout.setHorizontalGroup(
            pnlItemLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlItemHeader, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(scrollItem, javax.swing.GroupLayout.DEFAULT_SIZE, 400, Short.MAX_VALUE)
        );
        pnlItemLayout.setVerticalGroup(
            pnlItemLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlItemLayout.createSequentialGroup()
                .addComponent(pnlItemHeader, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addComponent(scrollItem, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout pnlTengahLayout = new javax.swing.GroupLayout(pnlTengah);
        pnlTengah.setLayout(pnlTengahLayout);
        pnlTengahLayout.setHorizontalGroup(
            pnlTengahLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlCari, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(pnlItem, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        pnlTengahLayout.setVerticalGroup(
            pnlTengahLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTengahLayout.createSequentialGroup()
                .addComponent(pnlCari, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(pnlItem, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        // ── KANAN (pembayaran, 295px) ────────────────────────────────────
        pnlKanan.setBackground(new java.awt.Color(255, 255, 255));
        pnlKanan.setBorder(javax.swing.BorderFactory.createLineBorder(
                new java.awt.Color(218, 224, 232)));
        pnlKanan.setPreferredSize(new java.awt.Dimension(295, 580));

        lblSupplier.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 12));
        lblSupplier.setText("Supplier (opsional)");

        cmbSupplier.setPreferredSize(new java.awt.Dimension(100, 30));

        pnlRingkasan.setBackground(new java.awt.Color(245, 247, 250));
        pnlRingkasan.setBorder(javax.swing.BorderFactory.createLineBorder(
                new java.awt.Color(218, 224, 232)));

        lblSubtotal.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 12));
        lblSubtotal.setForeground(new java.awt.Color(90, 100, 115));
        lblSubtotal.setText("Total Item");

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
        lblGrandTotal.setText("TOTAL PEMBELIAN");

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
        txtBayar.setText("0");
        txtBayar.setToolTipText("Masukkan jumlah uang yang dibayarkan ke supplier");

        lblCatatan.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 12));
        lblCatatan.setText("Catatan / No. Faktur");
        txtCatatan.setToolTipText("Opsional — isi nomor faktur supplier");

        pnlTombol.setBackground(new java.awt.Color(255, 255, 255));

        btnProses.setBackground(new java.awt.Color(0, 84, 166));
        btnProses.setForeground(new java.awt.Color(255, 255, 255));
        btnProses.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 14));
        btnProses.setText("PROSES PEMBELIAN");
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

        javax.swing.GroupLayout pnlKananLayout = new javax.swing.GroupLayout(pnlKanan);
        pnlKanan.setLayout(pnlKananLayout);
        pnlKananLayout.setHorizontalGroup(
            pnlKananLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlKananLayout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addGroup(pnlKananLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblSupplier)
                    .addComponent(cmbSupplier, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(pnlRingkasan, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(lblMetodeBayar)
                    .addComponent(pnlMetode, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(lblBayar)
                    .addComponent(txtBayar, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(lblCatatan)
                    .addComponent(txtCatatan, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(pnlTombol, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(14, 14, 14))
        );
        pnlKananLayout.setVerticalGroup(
            pnlKananLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlKananLayout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(lblSupplier)
                .addGap(4, 4, 4)
                .addComponent(cmbSupplier, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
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
        java.awt.EventQueue.invokeLater(() -> new PembelianForm().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.ButtonGroup bgMetode;
    private javax.swing.JButton btnHapusItem;
    private javax.swing.JButton btnProses;
    private javax.swing.JButton btnReset;
    private javax.swing.JButton btnRefreshHistori;
    private javax.swing.JButton btnTambahItem;
    private javax.swing.JComboBox<Supplier> cmbSupplier;
    private javax.swing.JLabel lblBayar;
    private javax.swing.JLabel lblCariBarang;
    private javax.swing.JLabel lblCatatan;
    private javax.swing.JLabel lblDaftarItem;
    private javax.swing.JLabel lblDiskon;
    private javax.swing.JLabel lblGrandTotal;
    private javax.swing.JLabel lblHargaBeliInput;
    private javax.swing.JLabel lblHistoriHint;
    private javax.swing.JLabel lblHistoriJudul;
    private javax.swing.JLabel lblIconHeader;
    private javax.swing.JLabel lblJudulHeader;
    private javax.swing.JLabel lblJumlahItem;
    private javax.swing.JLabel lblMetodeBayar;
    private javax.swing.JLabel lblNilaiDiskonVal;
    private javax.swing.JLabel lblNilaiGrandTotal;
    private javax.swing.JLabel lblNilaiSubtotal;
    private javax.swing.JLabel lblPetugas;
    private javax.swing.JLabel lblQtyBeli;
    private javax.swing.JLabel lblSep;
    private javax.swing.JLabel lblStatus;
    private javax.swing.JLabel lblSubtotal;
    private javax.swing.JLabel lblSupplier;
    private javax.swing.JLabel lblTanggal;
    private javax.swing.JPanel pnlBody;
    private javax.swing.JPanel pnlCari;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JPanel pnlHistori;
    private javax.swing.JPanel pnlHistoriHead;
    private javax.swing.JPanel pnlItem;
    private javax.swing.JPanel pnlItemHeader;
    private javax.swing.JPanel pnlKanan;
    private javax.swing.JPanel pnlMetode;
    private javax.swing.JPanel pnlRingkasan;
    private javax.swing.JPanel pnlTengah;
    private javax.swing.JPanel pnlTombol;
    private javax.swing.JRadioButton rbKartu;
    private javax.swing.JRadioButton rbTransfer;
    private javax.swing.JRadioButton rbTunai;
    private javax.swing.JScrollPane scrollHistori;
    private javax.swing.JScrollPane scrollItem;
    private javax.swing.JSeparator sepTotal;
    private javax.swing.JTable tblHistori;
    private javax.swing.JTable tblItem;
    private javax.swing.JTextField txtBayar;
    private javax.swing.JTextField txtCariBarang;
    private javax.swing.JTextField txtCatatan;
    private javax.swing.JTextField txtDiskon;
    private javax.swing.JTextField txtHargaBeli;
    private javax.swing.JTextField txtQtyBeli;
    // End of variables declaration//GEN-END:variables
}
