/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package com.app.starline.view.master;

import com.app.starline.controller.BarangController;
import com.app.starline.model.Barang;
import com.app.starline.utils.IconUtil;

import java.util.List;
import javax.swing.table.DefaultTableModel;

/**
 * BarangForm — CRUD master data Barang (produk).
 *
 * Struktur:
 *   pnlTabelHeader → judul + total + toolbar (Tambah/Edit/Hapus/Refresh)
 *   pnlCari        → search bar (live search)
 *   scrollTabel    → tblBarang, daftar seluruh barang full-width
 *
 * Tambah & Edit dibuka lewat BarangFormDialog (popup modal), supaya tabel
 * dan form input tidak berebut tempat di satu layar. Hapus tetap lewat
 * konfirmasi langsung di form ini.
 *
 * CATATAN:
 *   • initComponents() → JANGAN diedit manual (dikelola Form Editor / Matisse).
 *   • applyIcons()      → pasang SVG icon di luar GEN section.
 *   • Kolom Stok di tabel HANYA tampilan; perubahan stok wajib lewat menu
 *     Stok (StokForm), bukan dari form ini.
 *
 * @author ekoAryanto
 */
public class BarangForm extends javax.swing.JFrame {

    public BarangForm() {
        initComponents();
        applyIcons();
        wireExtraEvents();
        muatTabel();
        setLocationRelativeTo(null);
    }

    // ====================================================================
    //  Icon SVG (di luar GEN section)
    // ====================================================================
    private void applyIcons() {
        lblIconHeader.setIcon(IconUtil.getWhite("icon-barang", 22, 22));
        lblIconHeader.setText(null);
        btnTambah.setIcon(IconUtil.getWhite("icon-add", 16, 16));
        btnEdit.setIcon(IconUtil.get("icon-edit", 16, 16));
        btnHapus.setIcon(IconUtil.getWhite("icon-delete", 16, 16));
        btnRefresh.setIcon(IconUtil.get("icon-refresh", 16, 16));
        btnCari.setIcon(IconUtil.get("icon-search", 16, 16));
    }

    // ====================================================================
    //  Event tambahan
    // ====================================================================
    private void wireExtraEvents() {
        tblBarang.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;
            boolean adaTerpilih = tblBarang.getSelectedRow() >= 0;
            btnEdit.setEnabled(adaTerpilih);
            btnHapus.setEnabled(adaTerpilih);
        });

        // Double click baris = langsung buka dialog edit, mempercepat alur kerja.
        tblBarang.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (evt.getClickCount() == 2 && tblBarang.getSelectedRow() >= 0) {
                    bukaDialogEdit();
                }
            }
        });

        txtCari.addActionListener(evt -> btnCariActionPerformed(evt));

        // Live search: tabel terfilter otomatis setiap kali user mengetik,
        // tanpa perlu klik tombol "Cari". Debounce kecil (250ms) agar tidak
        // query ke DB di setiap keystroke saat mengetik cepat.
        com.app.starline.utils.LiveSearchUtil.attach(txtCari, keyword ->
                muatTabelDenganData(BarangController.search(keyword)));
    }

    // ====================================================================
    //  Muat ulang data tabel dari database
    // ====================================================================
    private void muatTabel() {
        muatTabelDenganData(BarangController.getAll());
    }

    private void muatTabelDenganData(List<Barang> data) {
        DefaultTableModel model = new DefaultTableModel(
                new Object[]{"ID", "Kode", "Nama Barang", "Kategori", "Harga Jual", "Stok", "Satuan", "Status"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
            @Override public Class<?> getColumnClass(int c) {
                if (c == 0 || c == 5) return Integer.class; // ID dan Stok → sort numerik benar
                return String.class;
            }
        };
        for (Barang b : data) {
            model.addRow(new Object[]{
                    b.getId(), b.getKodeBarang(), b.getNamaBarang(),
                    b.getNamaKategori() != null ? b.getNamaKategori() : "-",
                    "Rp " + String.format("%,.0f", b.getHargaJual()),
                    b.getStok(), b.getSatuan(),
                    com.app.starline.view.component.TableRenderer.statusStok(b.getStok(), b.getStokMinimum())
            });
        }
        tblBarang.setModel(model);

        // Sortable: klik header kolom apa pun untuk mengurutkan tabel
        // (misal stok terkecil dulu, atau nama A-Z), tanpa query ulang ke DB.
        javax.swing.table.TableRowSorter<DefaultTableModel> sorter =
                new javax.swing.table.TableRowSorter<>(model);
        tblBarang.setRowSorter(sorter);

        tblBarang.getColumnModel().getColumn(0).setMinWidth(0);
        tblBarang.getColumnModel().getColumn(0).setMaxWidth(0);
        tblBarang.getColumnModel().getColumn(0).setPreferredWidth(0); // kolom ID disembunyikan, tetap ada untuk lookup

        // PENTING: AUTO_RESIZE_ALL_COLUMNS membuat Swing mendistribusikan
        // ulang lebar SEMUA kolom secara proporsional setiap kali viewport
        // resize (termasuk saat window di-maximize) — lebih konsisten
        // daripada AUTO_RESIZE_SUBSEQUENT_COLUMNS untuk kasus jumlah kolom
        // yang berubah (penambahan kolom Status).
        tblBarang.setAutoResizeMode(javax.swing.JTable.AUTO_RESIZE_ALL_COLUMNS);
        tblBarang.getColumnModel().getColumn(1).setPreferredWidth(80);  // Kode
        tblBarang.getColumnModel().getColumn(2).setPreferredWidth(220); // Nama Barang (paling lebar)
        tblBarang.getColumnModel().getColumn(3).setPreferredWidth(120); // Kategori
        tblBarang.getColumnModel().getColumn(4).setPreferredWidth(90);  // Harga Jual
        tblBarang.getColumnModel().getColumn(5).setPreferredWidth(60);  // Stok
        tblBarang.getColumnModel().getColumn(6).setPreferredWidth(70);  // Satuan
        tblBarang.getColumnModel().getColumn(7).setPreferredWidth(90);  // Status

        com.app.starline.view.component.TableRenderer.terapkanZebra(tblBarang);
        tblBarang.getColumnModel().getColumn(4).setCellRenderer(com.app.starline.view.component.TableRenderer.rataKanan());
        tblBarang.getColumnModel().getColumn(5).setCellRenderer(
                com.app.starline.view.component.TableRenderer.kolomStok(
                        modelRow -> data.get(modelRow).getStokMinimum()));
        tblBarang.getColumnModel().getColumn(7).setCellRenderer(
                com.app.starline.view.component.StatusBadge.presetStokSrms());

        lblTotal.setText("Total: " + data.size() + " barang");

        // Selection hilang setiap kali tabel di-refresh; tombol Edit/Hapus
        // harus ikut nonaktif supaya tidak merujuk ke baris yang sudah tidak ada.
        btnEdit.setEnabled(false);
        btnHapus.setEnabled(false);
    }

    // ====================================================================
    //  Ambil Barang dari baris terpilih (lookup ulang by ID ke DB, supaya
    //  data yang dipakai dialog selalu data terbaru — bukan cache tabel)
    // ====================================================================
    private Barang ambilBarangTerpilih() {
        int row = tblBarang.getSelectedRow();
        if (row < 0) return null;
        int modelRow = tblBarang.convertRowIndexToModel(row);
        int id = (int) tblBarang.getModel().getValueAt(modelRow, 0);
        return com.app.starline.dao.BarangDAO.getById(id);
    }

    // ====================================================================
    //  Tombol toolbar
    // ====================================================================
    private void btnTambahActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTambahActionPerformed
        BarangFormDialog dialog = new BarangFormDialog(this, null);
        dialog.setOnSukses(this::muatTabel);
        dialog.tampilkan();
    }//GEN-LAST:event_btnTambahActionPerformed

    private void btnEditActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEditActionPerformed
        bukaDialogEdit();
    }//GEN-LAST:event_btnEditActionPerformed

    private void bukaDialogEdit() {
        Barang b = ambilBarangTerpilih();
        if (b == null) return;
        BarangFormDialog dialog = new BarangFormDialog(this, b);
        dialog.setOnSukses(this::muatTabel);
        dialog.tampilkan();
    }

    private void btnHapusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHapusActionPerformed
        Barang b = ambilBarangTerpilih();
        if (b == null) return;

        int konfirmasi = javax.swing.JOptionPane.showConfirmDialog(this,
                "Yakin ingin menghapus barang \"" + b.getNamaBarang() + "\"?",
                "Konfirmasi Hapus",
                javax.swing.JOptionPane.YES_NO_OPTION,
                javax.swing.JOptionPane.WARNING_MESSAGE);
        if (konfirmasi != javax.swing.JOptionPane.YES_OPTION) return;

        BarangController.Result hasil = BarangController.hapus(b.getId());
        if (hasil.success) {
            muatTabel();
        } else {
            javax.swing.JOptionPane.showMessageDialog(this, hasil.message, "Gagal", javax.swing.JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnHapusActionPerformed

    private void btnRefreshActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefreshActionPerformed
        txtCari.setText("");
        muatTabel();
    }//GEN-LAST:event_btnRefreshActionPerformed

    private void btnCariActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCariActionPerformed
        String keyword = txtCari.getText();
        muatTabelDenganData(BarangController.search(keyword));
    }//GEN-LAST:event_btnCariActionPerformed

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
        lblDaftarBarang = new javax.swing.JLabel();
        lblTotal = new javax.swing.JLabel();
        btnTambah = new javax.swing.JButton();
        btnEdit = new javax.swing.JButton();
        btnHapus = new javax.swing.JButton();
        btnRefresh = new javax.swing.JButton();
        pnlCari = new javax.swing.JPanel();
        txtCari = new javax.swing.JTextField();
        btnCari = new javax.swing.JButton();
        scrollTabel = new javax.swing.JScrollPane();
        tblBarang = new javax.swing.JTable();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Starline - Data Barang");
        setMinimumSize(new java.awt.Dimension(1000, 600));

        pnlHeader.setBackground(new java.awt.Color(0, 84, 166));
        pnlHeader.setPreferredSize(new java.awt.Dimension(1000, 56));

        lblIconHeader.setText("●");
        lblIconHeader.setForeground(new java.awt.Color(255, 255, 255));

        lblFormTitleHeader.setFont(new java.awt.Font("SansSerif", 1, 16));
        lblFormTitleHeader.setForeground(new java.awt.Color(255, 255, 255));
        lblFormTitleHeader.setText("Manajemen Data Barang");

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
            pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHeaderLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lblIconHeader)
                    .addComponent(lblFormTitleHeader))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        pnlBody.setBackground(new java.awt.Color(245, 246, 248));

        pnlTabel.setBackground(new java.awt.Color(255, 255, 255));
        pnlTabel.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(222, 226, 222)));

        pnlTabelHeader.setBackground(new java.awt.Color(255, 255, 255));

        lblDaftarBarang.setFont(new java.awt.Font("SansSerif", 1, 14));
        lblDaftarBarang.setText("Daftar Barang");

        lblTotal.setForeground(new java.awt.Color(108, 117, 125));
        lblTotal.setText("Total: 0 barang");

        btnTambah.setBackground(new java.awt.Color(0, 84, 166));
        btnTambah.setForeground(new java.awt.Color(255, 255, 255));
        btnTambah.setText("Tambah");
        btnTambah.setFocusPainted(false);
        btnTambah.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTambahActionPerformed(evt);
            }
        });

        btnEdit.setText("Edit");
        btnEdit.setFocusPainted(false);
        btnEdit.setEnabled(false);
        btnEdit.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEditActionPerformed(evt);
            }
        });

        btnHapus.setBackground(new java.awt.Color(220, 53, 69));
        btnHapus.setForeground(new java.awt.Color(255, 255, 255));
        btnHapus.setText("Hapus");
        btnHapus.setFocusPainted(false);
        btnHapus.setEnabled(false);
        btnHapus.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnHapusActionPerformed(evt);
            }
        });

        btnRefresh.setText("Refresh");
        btnRefresh.setFocusPainted(false);
        btnRefresh.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRefreshActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout pnlTabelHeaderLayout = new javax.swing.GroupLayout(pnlTabelHeader);
        pnlTabelHeader.setLayout(pnlTabelHeaderLayout);
        pnlTabelHeaderLayout.setHorizontalGroup(
            pnlTabelHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTabelHeaderLayout.createSequentialGroup()
                .addComponent(lblDaftarBarang)
                .addGap(12, 12, 12)
                .addComponent(lblTotal)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnTambah)
                .addGap(8, 8, 8)
                .addComponent(btnEdit)
                .addGap(8, 8, 8)
                .addComponent(btnHapus)
                .addGap(8, 8, 8)
                .addComponent(btnRefresh))
        );
        pnlTabelHeaderLayout.setVerticalGroup(
            pnlTabelHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
            .addComponent(lblDaftarBarang)
            .addComponent(lblTotal)
            .addComponent(btnTambah, javax.swing.GroupLayout.DEFAULT_SIZE, 30, Short.MAX_VALUE)
            .addComponent(btnEdit, javax.swing.GroupLayout.DEFAULT_SIZE, 30, Short.MAX_VALUE)
            .addComponent(btnHapus, javax.swing.GroupLayout.DEFAULT_SIZE, 30, Short.MAX_VALUE)
            .addComponent(btnRefresh, javax.swing.GroupLayout.DEFAULT_SIZE, 30, Short.MAX_VALUE)
        );

        pnlCari.setBackground(new java.awt.Color(255, 255, 255));

        txtCari.setToolTipText("Cari nama, kode, PLU, atau barcode...");

        btnCari.setText("Cari");
        btnCari.setFocusPainted(false);
        btnCari.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCariActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout pnlCariLayout = new javax.swing.GroupLayout(pnlCari);
        pnlCari.setLayout(pnlCariLayout);
        pnlCariLayout.setHorizontalGroup(
            pnlCariLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlCariLayout.createSequentialGroup()
                .addComponent(txtCari, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(8, 8, 8)
                .addComponent(btnCari, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
        pnlCariLayout.setVerticalGroup(
            pnlCariLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(txtCari, javax.swing.GroupLayout.DEFAULT_SIZE, 32, Short.MAX_VALUE)
            .addComponent(btnCari, javax.swing.GroupLayout.DEFAULT_SIZE, 32, Short.MAX_VALUE)
        );

        tblBarang.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {},
            new String [] {"ID", "Kode", "Nama Barang", "Kategori", "Harga Jual", "Stok", "Satuan"}
        ));
        tblBarang.setRowHeight(28);
        tblBarang.setSelectionBackground(new java.awt.Color(207, 226, 255));
        scrollTabel.setViewportView(tblBarang);

        javax.swing.GroupLayout pnlTabelLayout = new javax.swing.GroupLayout(pnlTabel);
        pnlTabel.setLayout(pnlTabelLayout);
        pnlTabelLayout.setHorizontalGroup(
            pnlTabelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTabelLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlTabelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(pnlTabelHeader, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(pnlCari, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(scrollTabel, javax.swing.GroupLayout.DEFAULT_SIZE, 600, Short.MAX_VALUE))
                .addContainerGap())
        );
        pnlTabelLayout.setVerticalGroup(
            pnlTabelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTabelLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(pnlTabelHeader, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(pnlCari, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(scrollTabel, javax.swing.GroupLayout.DEFAULT_SIZE, 470, Short.MAX_VALUE)
                .addContainerGap())
        );

        javax.swing.GroupLayout pnlBodyLayout = new javax.swing.GroupLayout(pnlBody);
        pnlBody.setLayout(pnlBodyLayout);
        pnlBodyLayout.setHorizontalGroup(
            pnlBodyLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlBodyLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(pnlTabel, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE, Short.MAX_VALUE)
                .addGap(16, 16, 16))
        );
        pnlBodyLayout.setVerticalGroup(
            pnlBodyLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlBodyLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(pnlTabel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(16, 16, 16))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlHeader, javax.swing.GroupLayout.DEFAULT_SIZE, 1000, Short.MAX_VALUE)
            .addComponent(pnlBody, javax.swing.GroupLayout.DEFAULT_SIZE, 1000, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(pnlHeader, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addComponent(pnlBody, javax.swing.GroupLayout.DEFAULT_SIZE, 544, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new BarangForm().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCari;
    private javax.swing.JButton btnEdit;
    private javax.swing.JButton btnHapus;
    private javax.swing.JButton btnRefresh;
    private javax.swing.JButton btnTambah;
    private javax.swing.JLabel lblDaftarBarang;
    private javax.swing.JLabel lblFormTitleHeader;
    private javax.swing.JLabel lblIconHeader;
    private javax.swing.JLabel lblTotal;
    private javax.swing.JPanel pnlBody;
    private javax.swing.JPanel pnlCari;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JPanel pnlTabel;
    private javax.swing.JPanel pnlTabelHeader;
    private javax.swing.JScrollPane scrollTabel;
    private javax.swing.JTable tblBarang;
    private javax.swing.JTextField txtCari;
    // End of variables declaration//GEN-END:variables
}
