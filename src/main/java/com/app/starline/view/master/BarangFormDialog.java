package com.app.starline.view.master;

import com.app.starline.controller.BarangController;
import com.app.starline.dao.KategoriDAO;
import com.app.starline.dao.SupplierDAO;
import com.app.starline.model.Barang;
import com.app.starline.model.Kategori;
import com.app.starline.model.Supplier;
import com.app.starline.utils.CurrencyUtil;
import com.app.starline.utils.IconUtil;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.math.BigDecimal;
import java.util.List;

/**
 * BarangFormDialog — popup modal untuk Tambah / Edit data Barang.
 *
 * Dipanggil dari BarangForm:
 *   new BarangFormDialog(this, null).tampilkan();        // mode tambah
 *   new BarangFormDialog(this, barangTerpilih).tampilkan(); // mode edit
 *
 * CATATAN PENTING:
 *   • Field Stok HANYA tampil sebagai info read-only saat mode edit (TIDAK
 *     bisa diubah dari sini). Perubahan stok wajib lewat menu Stok
 *     (StokForm), supaya tidak ada dua jalur yang saling timpa.
 *   • Dialog ini dibangun programatik (bukan lewat Form Editor / Matisse)
 *     karena JDialog popup sederhana seperti ini tidak butuh drag-and-drop;
 *     pola yang sama dipakai PrintPreviewDialog di project ini.
 *   • Setelah simpan berhasil, panggil onSukses() (callback) supaya
 *     BarangForm pemanggil tahu kapan harus refresh tabel.
 *
 * @author ekoAryanto
 */
public class BarangFormDialog extends JDialog {

    private final Barang barangEdit; // null = mode tambah
    private Runnable onSukses;

    private JTextField txtKodeBarang;
    private JTextField txtNamaBarang;
    private JTextField txtPlu;
    private JTextField txtBarcode;
    private JComboBox<Kategori> cmbKategori;
    private JComboBox<Supplier> cmbSupplier;
    private JTextField txtHargaBeli;
    private JTextField txtHargaJual;
    private JTextField txtStokMinimum;
    private JTextField txtSatuan;
    private JTextArea txtDeskripsi;
    private JLabel lblInfoStok;
    private JLabel lblStatus;
    private JButton btnSimpan;

    public BarangFormDialog(JFrame parent, Barang barangEdit) {
        super(parent, true);
        this.barangEdit = barangEdit;
        setTitle(barangEdit == null ? "Tambah Barang Baru" : "Edit Barang");
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        setResizable(false);
        bangunUi();
        muatComboKategori();
        muatComboSupplier();
        if (barangEdit != null) {
            isiDariBarang(barangEdit);
        } else {
            modeTambahDefault();
        }
        pack();
        setLocationRelativeTo(parent);
    }

    /** Callback dipanggil setelah simpan berhasil — biasanya untuk refresh tabel pemanggil. */
    public void setOnSukses(Runnable onSukses) {
        this.onSukses = onSukses;
    }

    public void tampilkan() {
        setVisible(true);
    }

    // ====================================================================
    //  UI
    // ====================================================================
    private void bangunUi() {
        JPanel pnlRoot = new JPanel(new BorderLayout(0, 0));
        pnlRoot.setBackground(Color.WHITE);

        // ---- Header ----
        JPanel pnlHeader = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 14));
        pnlHeader.setBackground(new Color(0, 84, 166));
        JLabel lblIcon = new JLabel(IconUtil.getWhite(barangEdit == null ? "icon-add" : "icon-edit", 18, 18));
        JLabel lblTitle = new JLabel(barangEdit == null ? "Tambah Barang Baru" : "Edit Barang");
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 15));
        lblTitle.setForeground(Color.WHITE);
        pnlHeader.add(lblIcon);
        pnlHeader.add(lblTitle);
        pnlRoot.add(pnlHeader, BorderLayout.NORTH);

        // ---- Form body ----
        JPanel pnlForm = new JPanel();
        pnlForm.setBackground(Color.WHITE);
        pnlForm.setBorder(new EmptyBorder(18, 22, 10, 22));
        pnlForm.setLayout(new BoxLayout(pnlForm, BoxLayout.Y_AXIS));

        txtKodeBarang = new JTextField();
        txtKodeBarang.setEditable(false);
        txtKodeBarang.setBackground(new Color(245, 246, 248));
        pnlForm.add(baris("Kode Barang", txtKodeBarang));
        pnlForm.add(spasi());

        txtNamaBarang = new JTextField();
        pnlForm.add(baris("Nama Barang *", txtNamaBarang));
        pnlForm.add(spasi());

        JPanel pnlDua1 = new JPanel(new GridLayout(1, 2, 12, 0));
        pnlDua1.setOpaque(false);
        txtPlu = new JTextField();
        txtBarcode = new JTextField();
        pnlDua1.add(baris("PLU", txtPlu));
        pnlDua1.add(baris("Barcode", txtBarcode));
        pnlForm.add(pnlDua1);
        pnlForm.add(spasi());

        cmbKategori = new JComboBox<>();
        pnlForm.add(baris("Kategori *", cmbKategori));
        pnlForm.add(spasi());

        cmbSupplier = new JComboBox<>();
        pnlForm.add(baris("Supplier", cmbSupplier));
        pnlForm.add(spasi());

        JPanel pnlDua2 = new JPanel(new GridLayout(1, 2, 12, 0));
        pnlDua2.setOpaque(false);
        txtHargaBeli = new JTextField();
        txtHargaJual = new JTextField();
        CurrencyUtil.attachLiveFormat(txtHargaBeli);
        CurrencyUtil.attachLiveFormat(txtHargaJual);
        pnlDua2.add(baris("Harga Beli", txtHargaBeli));
        pnlDua2.add(baris("Harga Jual", txtHargaJual));
        pnlForm.add(pnlDua2);
        pnlForm.add(spasi());

        JPanel pnlDua3 = new JPanel(new GridLayout(1, 2, 12, 0));
        pnlDua3.setOpaque(false);
        txtStokMinimum = new JTextField();
        txtSatuan = new JTextField();
        pnlDua3.add(baris("Stok Minimum", txtStokMinimum));
        pnlDua3.add(baris("Satuan", txtSatuan));
        pnlForm.add(pnlDua3);
        pnlForm.add(spasi());

        // Info stok read-only — hanya tampil di mode edit, supaya jelas
        // bahwa stok TIDAK bisa diubah dari sini.
        if (barangEdit != null) {
            JPanel pnlInfoStok = new JPanel(new BorderLayout());
            pnlInfoStok.setOpaque(false);
            pnlInfoStok.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(222, 226, 230)),
                    new EmptyBorder(8, 10, 8, 10)));
            JLabel lblCaption = new JLabel("Stok Saat Ini");
            lblCaption.setForeground(new Color(108, 117, 125));
            lblCaption.setFont(lblCaption.getFont().deriveFont(11f));
            lblInfoStok = new JLabel();
            lblInfoStok.setFont(new Font("SansSerif", Font.BOLD, 14));
            JPanel pnlTeks = new JPanel();
            pnlTeks.setOpaque(false);
            pnlTeks.setLayout(new BoxLayout(pnlTeks, BoxLayout.Y_AXIS));
            pnlTeks.add(lblCaption);
            pnlTeks.add(lblInfoStok);
            pnlInfoStok.add(pnlTeks, BorderLayout.CENTER);
            JLabel lblKet = new JLabel("<html><i>Ubah lewat menu Stok</i></html>");
            lblKet.setForeground(new Color(108, 117, 125));
            lblKet.setFont(lblKet.getFont().deriveFont(10.5f));
            pnlInfoStok.add(lblKet, BorderLayout.EAST);
            pnlForm.add(pnlInfoStok);
            pnlForm.add(spasi());
        }

        txtDeskripsi = new JTextArea(3, 20);
        txtDeskripsi.setLineWrap(true);
        txtDeskripsi.setWrapStyleWord(true);
        JScrollPane scrollDeskripsi = new JScrollPane(txtDeskripsi);
        scrollDeskripsi.setPreferredSize(new Dimension(100, 64));
        JLabel lblDeskripsiCaption = new JLabel("Deskripsi");
        lblDeskripsiCaption.setForeground(new Color(73, 80, 87));
        lblDeskripsiCaption.setFont(lblDeskripsiCaption.getFont().deriveFont(12f));
        JPanel pnlDeskripsi = new JPanel(new BorderLayout(0, 4));
        pnlDeskripsi.setOpaque(false);
        pnlDeskripsi.add(lblDeskripsiCaption, BorderLayout.NORTH);
        pnlDeskripsi.add(scrollDeskripsi, BorderLayout.CENTER);
        pnlForm.add(pnlDeskripsi);
        pnlForm.add(spasi());

        lblStatus = new JLabel(" ");
        lblStatus.setForeground(new Color(204, 51, 51));
        lblStatus.setVisible(false);
        pnlForm.add(lblStatus);

        JScrollPane scrollForm = new JScrollPane(pnlForm);
        scrollForm.setBorder(null);
        scrollForm.getVerticalScrollBar().setUnitIncrement(14);
        scrollForm.setPreferredSize(new Dimension(360, 480));
        pnlRoot.add(scrollForm, BorderLayout.CENTER);

        // ---- Toolbar tombol ----
        JPanel pnlTombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 12));
        pnlTombol.setBackground(new Color(245, 246, 248));
        pnlTombol.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(222, 226, 230)));

        JButton btnBatal = new JButton("Batal");
        btnBatal.setFocusPainted(false);
        btnBatal.addActionListener(e -> dispose());

        btnSimpan = new JButton(barangEdit == null ? "Simpan" : "Update");
        btnSimpan.setIcon(IconUtil.getWhite(barangEdit == null ? "icon-add" : "icon-edit", 14, 14));
        btnSimpan.setBackground(new Color(0, 84, 166));
        btnSimpan.setForeground(Color.WHITE);
        btnSimpan.setFocusPainted(false);
        btnSimpan.addActionListener(e -> simpan());

        pnlTombol.add(btnBatal);
        pnlTombol.add(btnSimpan);
        pnlRoot.add(pnlTombol, BorderLayout.SOUTH);

        setContentPane(pnlRoot);
    }

    private JPanel baris(String labelTeks, JComponent input) {
        JPanel pnl = new JPanel(new BorderLayout(0, 4));
        pnl.setOpaque(false);
        JLabel lbl = new JLabel(labelTeks);
        lbl.setForeground(new Color(73, 80, 87));
        lbl.setFont(lbl.getFont().deriveFont(12f));
        pnl.add(lbl, BorderLayout.NORTH);
        input.setPreferredSize(new Dimension(100, 32));
        pnl.add(input, BorderLayout.CENTER);
        return pnl;
    }

    private Component spasi() {
        return Box.createVerticalStrut(12);
    }

    // ====================================================================
    //  Data combo
    // ====================================================================
    private void muatComboKategori() {
        List<Kategori> data = KategoriDAO.getAll();
        DefaultComboBoxModel<Kategori> model = new DefaultComboBoxModel<>();
        for (Kategori k : data) model.addElement(k);
        cmbKategori.setModel(model);
    }

    private void muatComboSupplier() {
        List<Supplier> data = SupplierDAO.getAllAktif();
        DefaultComboBoxModel<Supplier> model = new DefaultComboBoxModel<>();
        model.addElement(null); // opsional, boleh kosong
        for (Supplier s : data) model.addElement(s);
        cmbSupplier.setModel(model);
        cmbSupplier.setSelectedItem(null);
    }

    private void pilihKategoriById(int id) {
        for (int i = 0; i < cmbKategori.getItemCount(); i++) {
            Kategori k = cmbKategori.getItemAt(i);
            if (k != null && k.getId() == id) { cmbKategori.setSelectedIndex(i); return; }
        }
    }

    private void pilihSupplierById(int id) {
        for (int i = 0; i < cmbSupplier.getItemCount(); i++) {
            Supplier s = cmbSupplier.getItemAt(i);
            if (s != null && s.getId() == id) { cmbSupplier.setSelectedIndex(i); return; }
        }
        cmbSupplier.setSelectedItem(null);
    }

    // ====================================================================
    //  Isi form
    // ====================================================================
    private void modeTambahDefault() {
        txtKodeBarang.setText(BarangController.generateKodeBarang());
        txtHargaBeli.setText("0");
        txtHargaJual.setText("0");
        txtStokMinimum.setText("5");
        txtSatuan.setText("pcs");
        if (cmbKategori.getItemCount() > 0) cmbKategori.setSelectedIndex(0);
    }

    private void isiDariBarang(Barang b) {
        txtKodeBarang.setText(b.getKodeBarang());
        txtNamaBarang.setText(b.getNamaBarang());
        txtPlu.setText(b.getPlu() != null ? b.getPlu() : "");
        txtBarcode.setText(b.getBarcode() != null ? b.getBarcode() : "");
        txtHargaBeli.setText(b.getHargaBeli() != null ? CurrencyUtil.formatInput(b.getHargaBeli()) : "0");
        txtHargaJual.setText(b.getHargaJual() != null ? CurrencyUtil.formatInput(b.getHargaJual()) : "0");
        txtStokMinimum.setText(String.valueOf(b.getStokMinimum()));
        txtSatuan.setText(b.getSatuan() != null ? b.getSatuan() : "pcs");
        txtDeskripsi.setText(b.getDeskripsi() != null ? b.getDeskripsi() : "");
        if (lblInfoStok != null) {
            lblInfoStok.setText(b.getStok() + " " + (b.getSatuan() != null ? b.getSatuan() : ""));
        }
        pilihKategoriById(b.getKategoriId());
        pilihSupplierById(b.getSupplierId());
    }

    // ====================================================================
    //  Simpan
    // ====================================================================
    private void simpan() {
        BigDecimal hargaBeli = BarangController.parseHarga(txtHargaBeli.getText());
        BigDecimal hargaJual = BarangController.parseHarga(txtHargaJual.getText());
        Integer stokMinimum = BarangController.parseInt(txtStokMinimum.getText());

        if (hargaBeli == null || hargaJual == null) {
            tampilkanStatus("Format harga tidak valid, gunakan angka saja");
            return;
        }
        if (stokMinimum == null) {
            tampilkanStatus("Format stok minimum tidak valid, gunakan angka saja");
            return;
        }

        Barang b = new Barang();
        b.setId(barangEdit != null ? barangEdit.getId() : 0);
        b.setKodeBarang(txtKodeBarang.getText());
        b.setPlu(txtPlu.getText());
        b.setBarcode(txtBarcode.getText());
        b.setNamaBarang(txtNamaBarang.getText());
        Kategori k = (Kategori) cmbKategori.getSelectedItem();
        b.setKategoriId(k != null ? k.getId() : 0);
        Supplier s = (Supplier) cmbSupplier.getSelectedItem();
        b.setSupplierId(s != null ? s.getId() : 0);
        b.setHargaBeli(hargaBeli);
        b.setHargaJual(hargaJual);
        // Stok TIDAK pernah diambil dari form ini. Mode tambah → mulai dari 0
        // (barang baru memang belum punya stok, ditambahkan lewat menu Stok
        // setelah barang dibuat). Mode edit → pertahankan stok yang sudah
        // ada di database, supaya tidak ke-overwrite oleh dialog ini.
        b.setStok(barangEdit != null ? barangEdit.getStok() : 0);
        b.setStokMinimum(stokMinimum);
        b.setSatuan(txtSatuan.getText());
        b.setDeskripsi(txtDeskripsi.getText());

        BarangController.Result hasil = BarangController.simpan(b);

        if (hasil.success) {
            if (onSukses != null) onSukses.run();
            JOptionPane.showMessageDialog(this, hasil.message, "Berhasil", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } else {
            tampilkanStatus(hasil.message);
        }
    }

    private void tampilkanStatus(String pesan) {
        lblStatus.setText(pesan);
        lblStatus.setVisible(true);
    }
}
