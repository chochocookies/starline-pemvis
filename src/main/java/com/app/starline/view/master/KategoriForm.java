/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package com.app.starline.view.master;

import com.app.starline.controller.KategoriController;
import com.app.starline.model.Kategori;
import com.app.starline.utils.IconUtil;

import java.util.List;
import javax.swing.table.DefaultTableModel;

/**
 * KategoriForm — CRUD master data Kategori barang.
 *
 * Struktur:
 *   pnlForm  (KIRI)  → input nama kategori + deskripsi, tombol Simpan/Update/Batal/Hapus
 *   pnlTabel (KANAN) → tblKategori, klik baris untuk mengisi form (mode edit)
 *
 * CATATAN:
 *   • initComponents() → JANGAN diedit manual (dikelola Form Editor / Matisse).
 *   • applyIcons()      → pasang SVG icon di luar GEN section (FlatSVGIcon
 *     tidak dikenali sebagai property biasa oleh Form Editor, jadi dipasang
 *     lewat kode setelah initComponents() — pola yang sama dipakai di semua
 *     form lain pada proyek ini, contoh: DashboardForm.applyIcons()).
 *   • idTerpilih == 0 → mode tambah baru. idTerpilih > 0 → mode edit.
 *
 * @author ekoAryanto
 */
public class KategoriForm extends javax.swing.JFrame {

    private int idTerpilih = 0;

    public KategoriForm() {
        initComponents();
        applyIcons();
        wireExtraEvents();
        muatTabel();
        modeTambah();
        setLocationRelativeTo(null);
    }

    // ====================================================================
    //  Icon SVG (di luar GEN section)
    // ====================================================================
    private void applyIcons() {
        lblIconHeader.setIcon(IconUtil.getWhite("icon-kategori", 22, 22));
        lblIconHeader.setText(null);
        btnSimpan.setIcon(IconUtil.getWhite("icon-add", 16, 16));
        btnHapus.setIcon(IconUtil.getWhite("icon-delete", 16, 16));
        btnRefresh.setIcon(IconUtil.get("icon-refresh", 16, 16));
        btnCari.setIcon(IconUtil.get("icon-search", 16, 16));
    }

    // ====================================================================
    //  Event tambahan: klik baris tabel → isi form untuk edit
    // ====================================================================
    private void wireExtraEvents() {
        tblKategori.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;
            int row = tblKategori.getSelectedRow();
            if (row < 0) return;
            idTerpilih = (int) tblKategori.getValueAt(row, 0);
            txtNamaKategori.setText(String.valueOf(tblKategori.getValueAt(row, 1)));
            Object deskripsi = tblKategori.getValueAt(row, 2);
            txtDeskripsi.setText(deskripsi != null ? deskripsi.toString() : "");
            modeEdit();
        });

        txtCari.addActionListener(evt -> btnCariActionPerformed(evt));

        // Live search: tabel terfilter otomatis setiap kali user mengetik.
        com.app.starline.utils.LiveSearchUtil.attach(txtCari, keyword ->
                muatTabelDenganData(KategoriController.search(keyword)));
    }

    // ====================================================================
    //  Muat ulang data tabel dari database
    // ====================================================================
    private void muatTabel() {
        muatTabelDenganData(KategoriController.getAll());
    }

    private void muatTabelDenganData(List<Kategori> data) {
        DefaultTableModel model = new DefaultTableModel(
                new Object[]{"ID", "Nama Kategori", "Deskripsi"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
            @Override public Class<?> getColumnClass(int c) { return c == 0 ? Integer.class : String.class; }
        };
        for (Kategori k : data) {
            model.addRow(new Object[]{k.getId(), k.getNamaKategori(), k.getDeskripsi()});
        }
        tblKategori.setModel(model);
        tblKategori.getColumnModel().getColumn(0).setMaxWidth(50);
        lblTotal.setText("Total: " + data.size() + " kategori");
    }

    private void modeTambah() {
        idTerpilih = 0;
        txtNamaKategori.setText("");
        txtDeskripsi.setText("");
        lblFormTitle.setText("Tambah Kategori Baru");
        btnSimpan.setText("Simpan");
        btnHapus.setEnabled(false);
        tblKategori.clearSelection();
        txtNamaKategori.requestFocus();
    }

    private void modeEdit() {
        lblFormTitle.setText("Edit Kategori");
        btnSimpan.setText("Update");
        btnHapus.setEnabled(true);
    }

    private void btnSimpanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSimpanActionPerformed
        String nama = txtNamaKategori.getText();
        String deskripsi = txtDeskripsi.getText();

        KategoriController.Result hasil = KategoriController.simpan(idTerpilih, nama, deskripsi);
        lblStatus.setForeground(hasil.success
                ? new java.awt.Color(25, 135, 84) : new java.awt.Color(204, 51, 51));
        lblStatus.setText(hasil.message);
        lblStatus.setVisible(true);

        if (hasil.success) {
            muatTabel();
            modeTambah();
        }
    }//GEN-LAST:event_btnSimpanActionPerformed

    private void btnHapusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHapusActionPerformed
        if (idTerpilih <= 0) return;
        int konfirmasi = javax.swing.JOptionPane.showConfirmDialog(this,
                "Yakin ingin menghapus kategori \"" + txtNamaKategori.getText() + "\"?",
                "Konfirmasi Hapus",
                javax.swing.JOptionPane.YES_NO_OPTION,
                javax.swing.JOptionPane.WARNING_MESSAGE);
        if (konfirmasi != javax.swing.JOptionPane.YES_OPTION) return;

        KategoriController.Result hasil = KategoriController.hapus(idTerpilih);
        lblStatus.setForeground(hasil.success
                ? new java.awt.Color(25, 135, 84) : new java.awt.Color(204, 51, 51));
        lblStatus.setText(hasil.message);
        lblStatus.setVisible(true);

        if (hasil.success) {
            muatTabel();
            modeTambah();
        }
    }//GEN-LAST:event_btnHapusActionPerformed

    private void btnBatalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBatalActionPerformed
        modeTambah();
        lblStatus.setVisible(false);
    }//GEN-LAST:event_btnBatalActionPerformed

    private void btnRefreshActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefreshActionPerformed
        txtCari.setText("");
        muatTabel();
        modeTambah();
        lblStatus.setVisible(false);
    }//GEN-LAST:event_btnRefreshActionPerformed

    private void btnCariActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCariActionPerformed
        muatTabelDenganData(KategoriController.search(txtCari.getText()));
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
        pnlForm = new javax.swing.JPanel();
        lblFormTitle = new javax.swing.JLabel();
        lblNamaKategori = new javax.swing.JLabel();
        txtNamaKategori = new javax.swing.JTextField();
        lblDeskripsi = new javax.swing.JLabel();
        scrollDeskripsi = new javax.swing.JScrollPane();
        txtDeskripsi = new javax.swing.JTextArea();
        lblStatus = new javax.swing.JLabel();
        pnlTombol = new javax.swing.JPanel();
        btnSimpan = new javax.swing.JButton();
        btnHapus = new javax.swing.JButton();
        btnBatal = new javax.swing.JButton();
        pnlTabel = new javax.swing.JPanel();
        pnlTabelHeader = new javax.swing.JPanel();
        lblDaftarKategori = new javax.swing.JLabel();
        lblTotal = new javax.swing.JLabel();
        btnRefresh = new javax.swing.JButton();
        pnlCari = new javax.swing.JPanel();
        txtCari = new javax.swing.JTextField();
        btnCari = new javax.swing.JButton();
        scrollTabel = new javax.swing.JScrollPane();
        tblKategori = new javax.swing.JTable();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Starline - Kategori Barang");
        setMinimumSize(new java.awt.Dimension(1000, 600));

        pnlHeader.setBackground(new java.awt.Color(0, 84, 166));
        pnlHeader.setPreferredSize(new java.awt.Dimension(1000, 56));

        lblIconHeader.setText("●");
        lblIconHeader.setForeground(new java.awt.Color(255, 255, 255));
        lblIconHeader.setPreferredSize(new java.awt.Dimension(24, 24));

        lblFormTitleHeader.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 16));
        lblFormTitleHeader.setForeground(new java.awt.Color(255, 255, 255));
        lblFormTitleHeader.setText("Manajemen Kategori Barang");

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

        pnlForm.setBackground(new java.awt.Color(255, 255, 255));
        pnlForm.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(222, 226, 230)));
        pnlForm.setPreferredSize(new java.awt.Dimension(300, 400));

        lblFormTitle.setFont(new java.awt.Font("SansSerif", 1, 14));
        lblFormTitle.setText("Tambah Kategori Baru");

        lblNamaKategori.setText("Nama Kategori *");

        lblDeskripsi.setText("Deskripsi");

        txtDeskripsi.setColumns(20);
        txtDeskripsi.setLineWrap(true);
        txtDeskripsi.setRows(5);
        txtDeskripsi.setWrapStyleWord(true);
        scrollDeskripsi.setViewportView(txtDeskripsi);

        lblStatus.setForeground(new java.awt.Color(204, 51, 51));
        lblStatus.setText(" ");
        lblStatus.setVisible(false);

        pnlTombol.setBackground(new java.awt.Color(255, 255, 255));

        btnSimpan.setBackground(new java.awt.Color(0, 84, 166));
        btnSimpan.setForeground(new java.awt.Color(255, 255, 255));
        btnSimpan.setText("Simpan");
        btnSimpan.setFocusPainted(false);
        btnSimpan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSimpanActionPerformed(evt);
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

        btnBatal.setText("Batal");
        btnBatal.setFocusPainted(false);
        btnBatal.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBatalActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout pnlTombolLayout = new javax.swing.GroupLayout(pnlTombol);
        pnlTombol.setLayout(pnlTombolLayout);
        pnlTombolLayout.setHorizontalGroup(
            pnlTombolLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTombolLayout.createSequentialGroup()
                .addComponent(btnSimpan, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(8, 8, 8)
                .addComponent(btnHapus, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(8, 8, 8)
                .addComponent(btnBatal, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        pnlTombolLayout.setVerticalGroup(
            pnlTombolLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(btnSimpan, javax.swing.GroupLayout.DEFAULT_SIZE, 36, Short.MAX_VALUE)
            .addComponent(btnHapus, javax.swing.GroupLayout.DEFAULT_SIZE, 36, Short.MAX_VALUE)
            .addComponent(btnBatal, javax.swing.GroupLayout.DEFAULT_SIZE, 36, Short.MAX_VALUE)
        );

        javax.swing.GroupLayout pnlFormLayout = new javax.swing.GroupLayout(pnlForm);
        pnlForm.setLayout(pnlFormLayout);
        pnlFormLayout.setHorizontalGroup(
            pnlFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFormLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblFormTitle)
                    .addComponent(lblNamaKategori)
                    .addComponent(txtNamaKategori)
                    .addComponent(lblDeskripsi)
                    .addComponent(scrollDeskripsi, javax.swing.GroupLayout.DEFAULT_SIZE, 260, Short.MAX_VALUE)
                    .addComponent(lblStatus, javax.swing.GroupLayout.DEFAULT_SIZE, 260, Short.MAX_VALUE)
                    .addComponent(pnlTombol, javax.swing.GroupLayout.DEFAULT_SIZE, 260, Short.MAX_VALUE))
                .addContainerGap())
        );
        pnlFormLayout.setVerticalGroup(
            pnlFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFormLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblFormTitle)
                .addGap(18, 18, 18)
                .addComponent(lblNamaKategori)
                .addGap(4, 4, 4)
                .addComponent(txtNamaKategori, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(14, 14, 14)
                .addComponent(lblDeskripsi)
                .addGap(4, 4, 4)
                .addComponent(scrollDeskripsi, javax.swing.GroupLayout.DEFAULT_SIZE, 110, Short.MAX_VALUE)
                .addGap(10, 10, 10)
                .addComponent(lblStatus)
                .addGap(10, 10, 10)
                .addComponent(pnlTombol, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        pnlTabel.setBackground(new java.awt.Color(255, 255, 255));
        pnlTabel.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(222, 226, 230)));

        pnlTabelHeader.setBackground(new java.awt.Color(255, 255, 255));

        lblDaftarKategori.setFont(new java.awt.Font("SansSerif", 1, 14));
        lblDaftarKategori.setText("Daftar Kategori");

        lblTotal.setForeground(new java.awt.Color(108, 117, 125));
        lblTotal.setText("Total: 0 kategori");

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
                .addComponent(lblDaftarKategori)
                .addGap(12, 12, 12)
                .addComponent(lblTotal)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnRefresh))
        );
        pnlTabelHeaderLayout.setVerticalGroup(
            pnlTabelHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
            .addComponent(lblDaftarKategori)
            .addComponent(lblTotal)
            .addComponent(btnRefresh, javax.swing.GroupLayout.DEFAULT_SIZE, 30, Short.MAX_VALUE)
        );

        pnlCari.setBackground(new java.awt.Color(255, 255, 255));

        txtCari.setToolTipText("Cari nama atau deskripsi kategori...");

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

        tblKategori.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {},
            new String [] {"ID", "Nama Kategori", "Deskripsi"}
        ));
        tblKategori.setRowHeight(28);
        tblKategori.setSelectionBackground(new java.awt.Color(207, 226, 255));
        scrollTabel.setViewportView(tblKategori);

        javax.swing.GroupLayout pnlTabelLayout = new javax.swing.GroupLayout(pnlTabel);
        pnlTabel.setLayout(pnlTabelLayout);
        pnlTabelLayout.setHorizontalGroup(
            pnlTabelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTabelLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlTabelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(pnlTabelHeader, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(pnlCari, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(scrollTabel, javax.swing.GroupLayout.DEFAULT_SIZE, 420, Short.MAX_VALUE))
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
                .addComponent(scrollTabel, javax.swing.GroupLayout.DEFAULT_SIZE, 370, Short.MAX_VALUE)
                .addContainerGap())
        );

        javax.swing.GroupLayout pnlBodyLayout = new javax.swing.GroupLayout(pnlBody);
        pnlBody.setLayout(pnlBodyLayout);
        pnlBodyLayout.setHorizontalGroup(
            pnlBodyLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlBodyLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(pnlForm, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(16, 16, 16)
                .addComponent(pnlTabel, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE, Short.MAX_VALUE)
                .addGap(16, 16, 16))
        );
        pnlBodyLayout.setVerticalGroup(
            pnlBodyLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlBodyLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(pnlBodyLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(pnlForm, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(pnlTabel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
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
                new KategoriForm().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBatal;
    private javax.swing.JButton btnCari;
    private javax.swing.JButton btnHapus;
    private javax.swing.JButton btnRefresh;
    private javax.swing.JButton btnSimpan;
    private javax.swing.JLabel lblDaftarKategori;
    private javax.swing.JLabel lblDeskripsi;
    private javax.swing.JLabel lblFormTitle;
    private javax.swing.JLabel lblFormTitleHeader;
    private javax.swing.JLabel lblIconHeader;
    private javax.swing.JLabel lblNamaKategori;
    private javax.swing.JLabel lblStatus;
    private javax.swing.JLabel lblTotal;
    private javax.swing.JPanel pnlBody;
    private javax.swing.JPanel pnlCari;
    private javax.swing.JPanel pnlForm;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JPanel pnlTabel;
    private javax.swing.JPanel pnlTabelHeader;
    private javax.swing.JPanel pnlTombol;
    private javax.swing.JScrollPane scrollDeskripsi;
    private javax.swing.JScrollPane scrollTabel;
    private javax.swing.JTable tblKategori;
    private javax.swing.JTextArea txtDeskripsi;
    private javax.swing.JTextField txtCari;
    private javax.swing.JTextField txtNamaKategori;
    // End of variables declaration//GEN-END:variables
}
