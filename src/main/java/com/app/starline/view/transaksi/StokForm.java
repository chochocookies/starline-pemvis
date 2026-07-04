/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package com.app.starline.view.transaksi;

import com.app.starline.controller.BarangController;
import com.app.starline.model.Barang;
import com.app.starline.utils.IconUtil;

import java.util.ArrayList; // Ditambahkan untuk inisialisasi List di Java 8
import java.util.List;
import javax.swing.table.DefaultTableModel;

/**
 * StokForm — Monitoring stok seluruh barang & penyesuaian stok manual.
 *
 * Struktur:
 *   pnlTabel (KIRI/UTAMA) → tblStok berisi SEMUA barang, dengan kolom Status
 *                           (HABIS/KRITIS/RENDAH/AMAN) dan dropdown filter
 *                           cmbFilterStatus di pnlTabelHeader (GEN section).
 *   pnlForm  (KANAN)      → form penyesuaian stok untuk barang terpilih,
 *                           + tombol "Riwayat Penyesuaian" (StokHistoryDialog)
 *                           menampilkan histori perubahan stok barang tsb.
 *
 * CATATAN:
 *   • initComponents()     → JANGAN diedit manual (dikelola Form Editor / Matisse).
 *   • applyIcons()         → pasang SVG icon di luar GEN section.
 *   • idTerpilih == 0      → belum ada barang dipilih, form penyesuaian nonaktif.
 *   • Riwayat penyesuaian tersimpan di tabel `riwayat_stok` — lihat
 *     BarangDAO.updateStokDenganRiwayat() dan RiwayatStokDAO. Tabel ini baru
 *     (lihat riwayat_stok.sql), buat dulu sebelum fitur Riwayat dipakai.
 *
 * @author ekoAryanto
 */
public class StokForm extends javax.swing.JFrame {

    private int idTerpilih = 0;


    public StokForm() {
        initComponents();
        applyIcons();
        wireExtraEvents();
        muatTabel();
        kosongkanForm();
        setLocationRelativeTo(null);
    }

    // ====================================================================
    //  Icon SVG (di luar GEN section)
    // ====================================================================
    private void applyIcons() {
        // getWhite: pnlHeader & btnSimpan berlatar biru gelap, icon polos akan tenggelam
        lblIconHeader.setIcon(IconUtil.getWhite("icon-stok", 22, 22));
        lblIconHeader.setText(null);
        btnRefresh.setIcon(IconUtil.get("icon-refresh", 16, 16));
        btnSimpan.setIcon(IconUtil.getWhite("icon-edit", 16, 16));
        btnRiwayat.setIcon(IconUtil.get("icon-receipt", 16, 16));
        lblFilterCaption.setIcon(IconUtil.get("icon-filter", 14, 14));
    }



    // ====================================================================
    //  Event tambahan
    // ====================================================================
    private void wireExtraEvents() {
        tblStok.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;
            int row = tblStok.getSelectedRow();
            if (row < 0) return;
            // Mengirim indeks row tampilan asli, konversi ditangani di dalam isiFormDariBaris
            isiFormDariBaris(row);
        });
    }

    // ====================================================================
    //  Muat ulang data stok (semua barang, dengan filter status opsional)
    // ====================================================================
    private void muatTabel() {
        List<Barang> semua = BarangController.getAll();

        String filter = (String) cmbFilterStatus.getSelectedItem();

        List<Barang> data = new ArrayList<>();
        for (Barang b : semua) {
            String status = com.app.starline.view.component.TableRenderer.statusStok(b.getStok(), b.getStokMinimum());
            if (filter == null || filter.equals("Semua Status") || filter.equals(status)) {
                data.add(b);
            }
        }

        DefaultTableModel model = new DefaultTableModel(
                new Object[]{"ID", "Kode", "Nama Barang", "Kategori", "Stok", "Stok Min", "Satuan", "Status"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
            @Override public Class<?> getColumnClass(int c) {
                // Kolom angka diberi Integer agar sort numerik benar (bukan sort teks "10" < "9")
                if (c == 0 || c == 4 || c == 5) return Integer.class;
                return String.class;
            }
        };
        for (Barang b : data) {
            model.addRow(new Object[]{
                    b.getId(), b.getKodeBarang(), b.getNamaBarang(),
                    b.getNamaKategori() != null ? b.getNamaKategori() : "-",
                    b.getStok(), b.getStokMinimum(),
                    b.getSatuan(),
                    com.app.starline.view.component.TableRenderer.statusStok(b.getStok(), b.getStokMinimum())
            });
        }
        tblStok.setModel(model);

        tblStok.getColumnModel().getColumn(0).setMinWidth(0);
        tblStok.getColumnModel().getColumn(0).setMaxWidth(0);
        tblStok.getColumnModel().getColumn(0).setPreferredWidth(0); // ID disembunyikan, tetap dipakai untuk lookup

        // Sortable: klik header kolom apa pun untuk urutkan (stok terkecil,
        // nama A-Z, dst). Diurutkan ulang setiap refresh karena setModel() di
        // atas membuat TableModel baru.
        javax.swing.table.TableRowSorter<DefaultTableModel> sorter =
                new javax.swing.table.TableRowSorter<>(model);
        sorter.setSortKeys(java.util.Arrays.asList(
                new javax.swing.RowSorter.SortKey(4, javax.swing.SortOrder.ASCENDING))); // default: stok tersedikit dulu
        tblStok.setRowSorter(sorter);

        com.app.starline.view.component.TableRenderer.terapkanZebra(tblStok);
        tblStok.getColumnModel().getColumn(4).setCellRenderer(
                com.app.starline.view.component.TableRenderer.kolomStok(
                        modelRow -> data.get(modelRow).getStokMinimum()));
        tblStok.getColumnModel().getColumn(5).setCellRenderer(com.app.starline.view.component.TableRenderer.rataKanan());
        tblStok.getColumnModel().getColumn(7).setCellRenderer(
                com.app.starline.view.component.StatusBadge.presetStokSrms());

        int jumlahKritis = 0;
        for (Barang b : semua) {
            if (b.getStok() <= b.getStokMinimum()) jumlahKritis++;
        }

        if (jumlahKritis == 0) {
            lblTotal.setText("Total: " + data.size() + " barang ditampilkan — semua stok aman ✓");
            lblTotal.setForeground(new java.awt.Color(25, 135, 84));
        } else {
            lblTotal.setText("Total: " + data.size() + " barang ditampilkan  |  " + jumlahKritis + " butuh restock segera");
            lblTotal.setForeground(new java.awt.Color(204, 51, 51));
        }
    }

    private void isiFormDariBaris(int viewRow) {
        // PERBAIKAN BUG KEDUA: Konversi index view ke model sebelum mengambil nilai dari JTable menggunakan getValueAt()
        int modelRow = tblStok.convertRowIndexToModel(viewRow);
        
        idTerpilih = (int) tblStok.getModel().getValueAt(modelRow, 0);
        lblNamaBarangTerpilih.setText(String.valueOf(tblStok.getModel().getValueAt(modelRow, 2)));
        lblStokSaatIni.setText(String.valueOf(tblStok.getModel().getValueAt(modelRow, 4)) + " " + tblStok.getModel().getValueAt(modelRow, 6));
        txtStokBaru.setText(String.valueOf(tblStok.getModel().getValueAt(modelRow, 4)));
        txtAlasan.setText("");
        btnSimpan.setEnabled(true);
        btnRiwayat.setEnabled(true);
        txtStokBaru.requestFocus();
    }

    private void kosongkanForm() {
        idTerpilih = 0;
        lblNamaBarangTerpilih.setText("- Pilih barang dari tabel -");
        lblStokSaatIni.setText("-");
        txtStokBaru.setText("");
        txtAlasan.setText("");
        btnSimpan.setEnabled(false);
        btnRiwayat.setEnabled(false);
        tblStok.clearSelection();
    }

    private void btnSimpanActionPerformed(java.awt.event.ActionEvent evt) {                                          
        if (idTerpilih <= 0) return;

        Integer stokBaru = BarangController.parseInt(txtStokBaru.getText());
        if (stokBaru == null) {
            tampilkanStatus(false, "Format stok tidak valid, gunakan angka saja");
            return;
        }

        String alasan = txtAlasan.getText();
        if (alasan == null || alasan.trim().isEmpty()) {
            tampilkanStatus(false, "Alasan penyesuaian wajib diisi");
            txtAlasan.requestFocus();
            return;
        }

        BarangController.Result hasil = BarangController.adjustStokDenganAlasan(idTerpilih, stokBaru, alasan);
        tampilkanStatus(hasil.success, hasil.message);

        if (hasil.success) {
            muatTabel();
            kosongkanForm();
        }
    }                                         

    private void cmbFilterStatusActionPerformed(java.awt.event.ActionEvent evt) {
        muatTabel();
    }

    private void btnRiwayatActionPerformed(java.awt.event.ActionEvent evt) {
        if (idTerpilih <= 0) return;
        new StokHistoryDialog(this, idTerpilih, lblNamaBarangTerpilih.getText()).tampilkan();
    }

    private void btnRefreshActionPerformed(java.awt.event.ActionEvent evt) {                                           
        muatTabel();
        kosongkanForm();
        lblStatus.setVisible(false);
    }                                          

    private void tampilkanStatus(boolean sukses, String pesan) {
        lblStatus.setForeground(sukses
                ? new java.awt.Color(25, 135, 84) : new java.awt.Color(204, 51, 51));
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

        pnlHeader = new javax.swing.JPanel();
        lblIconHeader = new javax.swing.JLabel();
        lblFormTitleHeader = new javax.swing.JLabel();
        pnlBody = new javax.swing.JPanel();
        pnlTabel = new javax.swing.JPanel();
        pnlTabelHeader = new javax.swing.JPanel();
        pnlFilterKiri = new javax.swing.JPanel();
        lblDaftarStok = new javax.swing.JLabel();
        lblFilterCaption = new javax.swing.JLabel();
        cmbFilterStatus = new javax.swing.JComboBox<>();
        lblTotal = new javax.swing.JLabel();
        pnlFilterKanan = new javax.swing.JPanel();
        btnRefresh = new javax.swing.JButton();
        scrollTabel = new javax.swing.JScrollPane();
        tblStok = new javax.swing.JTable();
        pnlForm = new javax.swing.JPanel();
        lblFormTitle = new javax.swing.JLabel();
        lblBarangTerpilih = new javax.swing.JLabel();
        lblNamaBarangTerpilih = new javax.swing.JLabel();
        lblStokSaatIniCaption = new javax.swing.JLabel();
        lblStokSaatIni = new javax.swing.JLabel();
        lblStokBaru = new javax.swing.JLabel();
        txtStokBaru = new javax.swing.JTextField();
        lblAlasan = new javax.swing.JLabel();
        scrollAlasan = new javax.swing.JScrollPane();
        txtAlasan = new javax.swing.JTextArea();
        lblStatus = new javax.swing.JLabel();
        btnSimpan = new javax.swing.JButton();
        btnRiwayat = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Starline - Monitor Stok");
        setMinimumSize(new java.awt.Dimension(900, 560));

        pnlHeader.setBackground(new java.awt.Color(0, 84, 166));
        pnlHeader.setPreferredSize(new java.awt.Dimension(900, 56));

        lblIconHeader.setText("●");
        lblIconHeader.setForeground(new java.awt.Color(255, 255, 255));
        lblIconHeader.setPreferredSize(new java.awt.Dimension(24, 24));

        lblFormTitleHeader.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 16));
        lblFormTitleHeader.setForeground(new java.awt.Color(255, 255, 255));
        lblFormTitleHeader.setText("Monitor Stok Kritis");

        javax.swing.GroupLayout pnlHeaderLayout = new javax.swing.GroupLayout(pnlHeader);
        pnlHeader.setLayout(pnlHeaderLayout);
        pnlHeaderLayout.setHorizontalGroup(
            pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHeaderLayout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addComponent(lblIconHeader)
                .addGap(10, 10, 10)
                .addComponent(lblFormTitleHeader)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        pnlHeaderLayout.setVerticalGroup(
            pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
            .addComponent(lblIconHeader)
            .addComponent(lblFormTitleHeader)
        );

        pnlBody.setBackground(new java.awt.Color(245, 246, 248));

        pnlTabel.setBackground(new java.awt.Color(255, 255, 255));
        pnlTabel.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(222, 226, 230)));

        pnlTabelHeader.setBackground(new java.awt.Color(255, 255, 255));

        // pnlFilterKiri — Monitoring Stok | Filter: [ComboBox] | lblTotal
        pnlFilterKiri.setBackground(new java.awt.Color(255, 255, 255));

        lblDaftarStok.setFont(new java.awt.Font("SansSerif", 1, 13));
        lblDaftarStok.setText("Monitoring Stok");

        lblFilterCaption.setForeground(new java.awt.Color(108, 117, 125));
        lblFilterCaption.setText("Filter:");
        lblFilterCaption.setIconTextGap(4);

        cmbFilterStatus.setModel(new javax.swing.DefaultComboBoxModel<>(
                new String[]{"Semua Status", "HABIS", "KRITIS", "RENDAH", "AMAN"}));
        cmbFilterStatus.setPreferredSize(new java.awt.Dimension(130, 28));
        cmbFilterStatus.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbFilterStatusActionPerformed(evt);
            }
        });

        lblTotal.setForeground(new java.awt.Color(220, 53, 69));
        lblTotal.setText("Total: 0 barang ditampilkan");

        javax.swing.GroupLayout pnlFilterKiriLayout = new javax.swing.GroupLayout(pnlFilterKiri);
        pnlFilterKiri.setLayout(pnlFilterKiriLayout);
        pnlFilterKiriLayout.setHorizontalGroup(
            pnlFilterKiriLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFilterKiriLayout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addComponent(lblDaftarStok)
                .addGap(10, 10, 10)
                .addComponent(lblFilterCaption)
                .addGap(6, 6, 6)
                .addComponent(cmbFilterStatus, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(lblTotal)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        pnlFilterKiriLayout.setVerticalGroup(
            pnlFilterKiriLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
            .addComponent(lblDaftarStok)
            .addComponent(lblFilterCaption)
            .addComponent(cmbFilterStatus, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
            .addComponent(lblTotal)
        );

        // pnlFilterKanan — tombol Refresh
        pnlFilterKanan.setBackground(new java.awt.Color(255, 255, 255));

        btnRefresh.setText("Refresh");
        btnRefresh.setFocusPainted(false);
        btnRefresh.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRefreshActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout pnlFilterKananLayout = new javax.swing.GroupLayout(pnlFilterKanan);
        pnlFilterKanan.setLayout(pnlFilterKananLayout);
        pnlFilterKananLayout.setHorizontalGroup(
            pnlFilterKananLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFilterKananLayout.createSequentialGroup()
                .addComponent(btnRefresh))
        );
        pnlFilterKananLayout.setVerticalGroup(
            pnlFilterKananLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
            .addComponent(btnRefresh, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
        );

        javax.swing.GroupLayout pnlTabelHeaderLayout = new javax.swing.GroupLayout(pnlTabelHeader);
        pnlTabelHeader.setLayout(pnlTabelHeaderLayout);
        pnlTabelHeaderLayout.setHorizontalGroup(
            pnlTabelHeaderLayout.createSequentialGroup()
                .addComponent(pnlFilterKiri, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(pnlFilterKanan, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );
        pnlTabelHeaderLayout.setVerticalGroup(
            pnlTabelHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                .addComponent(pnlFilterKiri, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(pnlFilterKanan, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        tblStok.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {},
            new String [] {"ID", "Kode", "Nama Barang", "Kategori", "Stok", "Stok Min", "Satuan", "Status"}
        ));
        tblStok.setRowHeight(28);
        tblStok.setSelectionBackground(new java.awt.Color(207, 226, 255));
        scrollTabel.setViewportView(tblStok);

        javax.swing.GroupLayout pnlTabelLayout = new javax.swing.GroupLayout(pnlTabel);
        pnlTabel.setLayout(pnlTabelLayout);
        pnlTabelLayout.setHorizontalGroup(
            pnlTabelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTabelLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlTabelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(pnlTabelHeader, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(scrollTabel, javax.swing.GroupLayout.DEFAULT_SIZE, 540, Short.MAX_VALUE))
                .addContainerGap())
        );
        pnlTabelLayout.setVerticalGroup(
            pnlTabelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTabelLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(pnlTabelHeader, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(scrollTabel, javax.swing.GroupLayout.DEFAULT_SIZE, 420, Short.MAX_VALUE)
                .addContainerGap())
        );

        pnlForm.setBackground(new java.awt.Color(255, 255, 255));
        pnlForm.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(222, 226, 230)));
        pnlForm.setPreferredSize(new java.awt.Dimension(280, 560));
        pnlForm.setMinimumSize(new java.awt.Dimension(280, 200));

        lblFormTitle.setFont(new java.awt.Font("SansSerif", 1, 14));
        lblFormTitle.setText("Sesuaikan Stok");

        lblBarangTerpilih.setText("Barang Terpilih");

        lblNamaBarangTerpilih.setFont(new java.awt.Font("SansSerif", 1, 13));
        lblNamaBarangTerpilih.setText("- Pilih barang dari tabel -");

        lblStokSaatIniCaption.setText("Stok Saat Ini");

        lblStokSaatIni.setFont(new java.awt.Font("SansSerif", 1, 13));
        lblStokSaatIni.setText("-");

        lblStokBaru.setText("Stok Baru *");

        lblAlasan.setText("Alasan Penyesuaian *");

        txtAlasan.setColumns(20);
        txtAlasan.setRows(3);
        txtAlasan.setLineWrap(true);
        txtAlasan.setWrapStyleWord(true);
        txtAlasan.setToolTipText("Contoh: stok opname, barang rusak, retur supplier, dll.");
        scrollAlasan.setViewportView(txtAlasan);

        lblStatus.setForeground(new java.awt.Color(204, 51, 51));
        lblStatus.setText(" ");
        lblStatus.setVisible(false);

        btnSimpan.setBackground(new java.awt.Color(0, 84, 166));
        btnSimpan.setForeground(new java.awt.Color(255, 255, 255));
        btnSimpan.setText("Simpan Penyesuaian");
        btnSimpan.setFocusPainted(false);
        btnSimpan.setEnabled(false);
        btnSimpan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSimpanActionPerformed(evt);
            }
        });

        btnRiwayat.setText("Riwayat Penyesuaian");
        btnRiwayat.setFocusPainted(false);
        btnRiwayat.setEnabled(false);
        btnRiwayat.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRiwayatActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout pnlFormLayout = new javax.swing.GroupLayout(pnlForm);
        pnlForm.setLayout(pnlFormLayout);
        pnlFormLayout.setHorizontalGroup(
            pnlFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFormLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblFormTitle)
                    .addComponent(lblBarangTerpilih)
                    .addComponent(lblNamaBarangTerpilih, javax.swing.GroupLayout.DEFAULT_SIZE, 230, Short.MAX_VALUE)
                    .addComponent(lblStokSaatIniCaption)
                    .addComponent(lblStokSaatIni)
                    .addComponent(lblStokBaru)
                    .addComponent(txtStokBaru)
                    .addComponent(lblAlasan)
                    .addComponent(scrollAlasan, javax.swing.GroupLayout.DEFAULT_SIZE, 230, Short.MAX_VALUE)
                    .addComponent(lblStatus, javax.swing.GroupLayout.DEFAULT_SIZE, 230, Short.MAX_VALUE)
                    .addComponent(btnSimpan, javax.swing.GroupLayout.DEFAULT_SIZE, 230, Short.MAX_VALUE)
                    .addComponent(btnRiwayat, javax.swing.GroupLayout.DEFAULT_SIZE, 230, Short.MAX_VALUE))
                .addContainerGap())
        );
        pnlFormLayout.setVerticalGroup(
            pnlFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFormLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblFormTitle)
                .addGap(18, 18, 18)
                .addComponent(lblBarangTerpilih)
                .addGap(4, 4, 4)
                .addComponent(lblNamaBarangTerpilih)
                .addGap(14, 14, 14)
                .addComponent(lblStokSaatIniCaption)
                .addGap(4, 4, 4)
                .addComponent(lblStokSaatIni)
                .addGap(14, 14, 14)
                .addComponent(lblStokBaru)
                .addGap(4, 4, 4)
                .addComponent(txtStokBaru, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(14, 14, 14)
                .addComponent(lblAlasan)
                .addGap(4, 4, 4)
                .addComponent(scrollAlasan, javax.swing.GroupLayout.PREFERRED_SIZE, 64, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(14, 14, 14)
                .addComponent(lblStatus)
                .addGap(14, 14, 14)
                .addComponent(btnSimpan, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(btnRiwayat, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout pnlBodyLayout = new javax.swing.GroupLayout(pnlBody);
        pnlBody.setLayout(pnlBodyLayout);
        pnlBodyLayout.setHorizontalGroup(
            pnlBodyLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlBodyLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(pnlTabel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(16, 16, 16)
                .addComponent(pnlForm, javax.swing.GroupLayout.PREFERRED_SIZE, 280, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(16, 16, 16))
        );
        pnlBodyLayout.setVerticalGroup(
            pnlBodyLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlBodyLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(pnlBodyLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(pnlTabel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(pnlForm, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(16, 16, 16))
        );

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

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new StokForm().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnRefresh;
    private javax.swing.JButton btnRiwayat;
    private javax.swing.JButton btnSimpan;
    private javax.swing.JComboBox<String> cmbFilterStatus;
    private javax.swing.JLabel lblAlasan;
    private javax.swing.JLabel lblBarangTerpilih;
    private javax.swing.JLabel lblDaftarStok;
    private javax.swing.JLabel lblFilterCaption;
    private javax.swing.JLabel lblFormTitle;
    private javax.swing.JLabel lblFormTitleHeader;
    private javax.swing.JLabel lblIconHeader;
    private javax.swing.JLabel lblNamaBarangTerpilih;
    private javax.swing.JLabel lblStatus;
    private javax.swing.JLabel lblStokBaru;
    private javax.swing.JLabel lblStokSaatIni;
    private javax.swing.JLabel lblStokSaatIniCaption;
    private javax.swing.JLabel lblTotal;
    private javax.swing.JPanel pnlBody;
    private javax.swing.JPanel pnlFilterKanan;
    private javax.swing.JPanel pnlFilterKiri;
    private javax.swing.JPanel pnlForm;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JPanel pnlTabel;
    private javax.swing.JPanel pnlTabelHeader;
    private javax.swing.JScrollPane scrollAlasan;
    private javax.swing.JScrollPane scrollTabel;
    private javax.swing.JTable tblStok;
    private javax.swing.JTextArea txtAlasan;
    private javax.swing.JTextField txtStokBaru;
    // End of variables declaration//GEN-END:variables
}