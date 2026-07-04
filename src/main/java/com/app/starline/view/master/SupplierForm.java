/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package com.app.starline.view.master;

import com.app.starline.controller.SupplierController;
import com.app.starline.model.Supplier;
import com.app.starline.utils.IconUtil;

import java.util.List;
import javax.swing.table.DefaultTableModel;

/**
 * SupplierForm — CRUD master data Supplier.
 *
 * Struktur:
 *   pnlForm  (KIRI)  → input kode, nama, telepon, email, alamat, contact, aktif
 *   pnlTabel (KANAN) → tblSupplier, klik baris untuk mode edit
 *
 * @author ekoAryanto
 */
public class SupplierForm extends javax.swing.JFrame {

    private int idTerpilih = 0;

    public SupplierForm() {
        initComponents();
        applyIcons();
        wireExtraEvents();
        muatTabel();
        modeTambah();
        setLocationRelativeTo(null);
    }

    private void applyIcons() {
        lblIconHeader.setIcon(IconUtil.getWhite("icon-supplier", 22, 22));
        lblIconHeader.setText(null);
        btnSimpan.setIcon(IconUtil.getWhite("icon-add", 16, 16));
        btnHapus.setIcon(IconUtil.getWhite("icon-delete", 16, 16));
        btnRefresh.setIcon(IconUtil.get("icon-refresh", 16, 16));
        btnCari.setIcon(IconUtil.get("icon-search", 16, 16));
    }

    private void wireExtraEvents() {
        tblSupplier.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;
            int row = tblSupplier.getSelectedRow();
            if (row < 0) return;
            int id = (int) tblSupplier.getValueAt(row, 0);
            Supplier s = com.app.starline.dao.SupplierDAO.getById(id);
            if (s == null) return;
            idTerpilih = s.getId();
            txtKodeSupplier.setText(s.getKodeSupplier() != null ? s.getKodeSupplier() : "");
            txtNamaSupplier.setText(s.getNamaSupplier());
            txtTelepon.setText(s.getTelepon() != null ? s.getTelepon() : "");
            txtEmail.setText(s.getEmail() != null ? s.getEmail() : "");
            txtAlamat.setText(s.getAlamat() != null ? s.getAlamat() : "");
            txtContactPerson.setText(s.getContactPerson() != null ? s.getContactPerson() : "");
            chkAktif.setSelected(s.isAktif());
            modeEdit();
        });

        txtCari.addActionListener(evt -> btnCariActionPerformed(evt));

        // Live search: tabel terfilter otomatis setiap kali user mengetik.
        com.app.starline.utils.LiveSearchUtil.attach(txtCari, keyword ->
                muatTabelDenganData(SupplierController.search(keyword)));
    }

    private void muatTabel() {
        muatTabelDenganData(SupplierController.getAll());
    }

    private void muatTabelDenganData(List<Supplier> data) {
        DefaultTableModel model = new DefaultTableModel(
                new Object[]{"ID", "Kode", "Nama Supplier", "Telepon", "Email", "Status"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        for (Supplier s : data) {
            model.addRow(new Object[]{
                s.getId(), s.getKodeSupplier(), s.getNamaSupplier(),
                s.getTelepon(), s.getEmail(),
                s.isAktif() ? "Aktif" : "Nonaktif"
            });
        }
        tblSupplier.setModel(model);
        tblSupplier.getColumnModel().getColumn(0).setMaxWidth(45);
        tblSupplier.getColumnModel().getColumn(1).setPreferredWidth(70);
        tblSupplier.getColumnModel().getColumn(5).setPreferredWidth(70);
        lblTotal.setText("Total: " + data.size() + " supplier");
    }

    private void modeTambah() {
        idTerpilih = 0;
        txtKodeSupplier.setText(SupplierController.generateKode());
        txtNamaSupplier.setText("");
        txtTelepon.setText("");
        txtEmail.setText("");
        txtAlamat.setText("");
        txtContactPerson.setText("");
        chkAktif.setSelected(true);
        lblFormTitle.setText("Tambah Supplier Baru");
        btnSimpan.setText("Simpan");
        btnHapus.setEnabled(false);
        lblStatus.setVisible(false);
        tblSupplier.clearSelection();
        txtNamaSupplier.requestFocus();
    }

    private void modeEdit() {
        lblFormTitle.setText("Edit Supplier");
        btnSimpan.setText("Update");
        btnHapus.setEnabled(true);
        lblStatus.setVisible(false);
    }

    private void btnSimpanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSimpanActionPerformed
        Supplier s = new Supplier();
        s.setId(idTerpilih);
        s.setKodeSupplier(txtKodeSupplier.getText().trim());
        s.setNamaSupplier(txtNamaSupplier.getText().trim());
        s.setTelepon(txtTelepon.getText().trim());
        s.setEmail(txtEmail.getText().trim());
        s.setAlamat(txtAlamat.getText().trim());
        s.setContactPerson(txtContactPerson.getText().trim());
        s.setAktif(chkAktif.isSelected());

        SupplierController.Result hasil = SupplierController.simpan(s);
        lblStatus.setForeground(hasil.success ? new java.awt.Color(25, 135, 84) : new java.awt.Color(204, 51, 51));
        lblStatus.setText(hasil.message);
        lblStatus.setVisible(true);
        if (hasil.success) { muatTabel(); modeTambah(); }
    }//GEN-LAST:event_btnSimpanActionPerformed

    private void btnHapusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHapusActionPerformed
        if (idTerpilih <= 0) return;
        int ok = javax.swing.JOptionPane.showConfirmDialog(this,
                "Hapus supplier \"" + txtNamaSupplier.getText() + "\"?",
                "Konfirmasi", javax.swing.JOptionPane.YES_NO_OPTION, javax.swing.JOptionPane.WARNING_MESSAGE);
        if (ok != javax.swing.JOptionPane.YES_OPTION) return;
        SupplierController.Result hasil = SupplierController.hapus(idTerpilih);
        lblStatus.setForeground(hasil.success ? new java.awt.Color(25, 135, 84) : new java.awt.Color(204, 51, 51));
        lblStatus.setText(hasil.message);
        lblStatus.setVisible(true);
        if (hasil.success) { muatTabel(); modeTambah(); }
    }//GEN-LAST:event_btnHapusActionPerformed

    private void btnBatalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBatalActionPerformed
        modeTambah();
    }//GEN-LAST:event_btnBatalActionPerformed

    private void btnRefreshActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefreshActionPerformed
        txtCari.setText("");
        muatTabel(); modeTambah();
    }//GEN-LAST:event_btnRefreshActionPerformed

    private void btnCariActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCariActionPerformed
        muatTabelDenganData(SupplierController.search(txtCari.getText()));
    }//GEN-LAST:event_btnCariActionPerformed

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlHeader = new javax.swing.JPanel();
        lblIconHeader = new javax.swing.JLabel();
        lblFormTitleHeader = new javax.swing.JLabel();
        pnlBody = new javax.swing.JPanel();
        pnlForm = new javax.swing.JPanel();
        lblFormTitle = new javax.swing.JLabel();
        lblKodeSupplier = new javax.swing.JLabel();
        txtKodeSupplier = new javax.swing.JTextField();
        lblNamaSupplier = new javax.swing.JLabel();
        txtNamaSupplier = new javax.swing.JTextField();
        lblTelepon = new javax.swing.JLabel();
        txtTelepon = new javax.swing.JTextField();
        lblEmail = new javax.swing.JLabel();
        txtEmail = new javax.swing.JTextField();
        lblContactPerson = new javax.swing.JLabel();
        txtContactPerson = new javax.swing.JTextField();
        lblAlamat = new javax.swing.JLabel();
        scrollAlamat = new javax.swing.JScrollPane();
        txtAlamat = new javax.swing.JTextArea();
        chkAktif = new javax.swing.JCheckBox();
        lblStatus = new javax.swing.JLabel();
        pnlTombol = new javax.swing.JPanel();
        btnSimpan = new javax.swing.JButton();
        btnHapus = new javax.swing.JButton();
        btnBatal = new javax.swing.JButton();
        pnlTabel = new javax.swing.JPanel();
        pnlTabelHeader = new javax.swing.JPanel();
        lblDaftarSupplier = new javax.swing.JLabel();
        lblTotal = new javax.swing.JLabel();
        btnRefresh = new javax.swing.JButton();
        pnlCari = new javax.swing.JPanel();
        txtCari = new javax.swing.JTextField();
        btnCari = new javax.swing.JButton();
        scrollTabel = new javax.swing.JScrollPane();
        tblSupplier = new javax.swing.JTable();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Starline - Data Supplier");
        setMinimumSize(new java.awt.Dimension(1000, 600));

        pnlHeader.setBackground(new java.awt.Color(0, 84, 166));
        pnlHeader.setPreferredSize(new java.awt.Dimension(1000, 56));

        lblIconHeader.setText("●");
        lblIconHeader.setForeground(new java.awt.Color(255, 255, 255));
        lblIconHeader.setPreferredSize(new java.awt.Dimension(24, 24));

        lblFormTitleHeader.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 16));
        lblFormTitleHeader.setForeground(new java.awt.Color(255, 255, 255));
        lblFormTitleHeader.setText("Manajemen Data Supplier");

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
        pnlForm.setPreferredSize(new java.awt.Dimension(310, 500));

        lblFormTitle.setFont(new java.awt.Font("SansSerif", 1, 14));
        lblFormTitle.setText("Tambah Supplier Baru");

        lblKodeSupplier.setText("Kode Supplier *");
        lblNamaSupplier.setText("Nama Supplier *");
        lblTelepon.setText("Telepon");
        lblEmail.setText("Email");
        lblContactPerson.setText("Contact Person");
        lblAlamat.setText("Alamat");

        txtAlamat.setColumns(20);
        txtAlamat.setRows(3);
        txtAlamat.setLineWrap(true);
        txtAlamat.setWrapStyleWord(true);
        scrollAlamat.setViewportView(txtAlamat);

        chkAktif.setBackground(new java.awt.Color(255, 255, 255));
        chkAktif.setSelected(true);
        chkAktif.setText("Aktif");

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
                .addComponent(btnSimpan, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(8, 8, 8)
                .addComponent(btnHapus, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(8, 8, 8)
                .addComponent(btnBatal, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        pnlTombolLayout.setVerticalGroup(
            pnlTombolLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(btnSimpan, 0, 36, Short.MAX_VALUE)
            .addComponent(btnHapus, 0, 36, Short.MAX_VALUE)
            .addComponent(btnBatal, 0, 36, Short.MAX_VALUE)
        );

        javax.swing.GroupLayout pnlFormLayout = new javax.swing.GroupLayout(pnlForm);
        pnlForm.setLayout(pnlFormLayout);
        pnlFormLayout.setHorizontalGroup(
            pnlFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFormLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblFormTitle)
                    .addComponent(lblKodeSupplier)
                    .addComponent(txtKodeSupplier)
                    .addComponent(lblNamaSupplier)
                    .addComponent(txtNamaSupplier)
                    .addComponent(lblTelepon)
                    .addComponent(txtTelepon)
                    .addComponent(lblEmail)
                    .addComponent(txtEmail)
                    .addComponent(lblContactPerson)
                    .addComponent(txtContactPerson)
                    .addComponent(lblAlamat)
                    .addComponent(scrollAlamat, 0, 270, Short.MAX_VALUE)
                    .addComponent(chkAktif)
                    .addComponent(lblStatus, 0, 270, Short.MAX_VALUE)
                    .addComponent(pnlTombol, 0, 270, Short.MAX_VALUE))
                .addContainerGap())
        );
        pnlFormLayout.setVerticalGroup(
            pnlFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFormLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblFormTitle)
                .addGap(14, 14, 14)
                .addComponent(lblKodeSupplier)
                .addGap(4, 4, 4)
                .addComponent(txtKodeSupplier, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(lblNamaSupplier)
                .addGap(4, 4, 4)
                .addComponent(txtNamaSupplier, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(lblTelepon)
                .addGap(4, 4, 4)
                .addComponent(txtTelepon, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(lblEmail)
                .addGap(4, 4, 4)
                .addComponent(txtEmail, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(lblContactPerson)
                .addGap(4, 4, 4)
                .addComponent(txtContactPerson, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(lblAlamat)
                .addGap(4, 4, 4)
                .addComponent(scrollAlamat, javax.swing.GroupLayout.PREFERRED_SIZE, 80, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(chkAktif)
                .addGap(10, 10, 10)
                .addComponent(lblStatus)
                .addGap(10, 10, 10)
                .addComponent(pnlTombol, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        pnlTabel.setBackground(new java.awt.Color(255, 255, 255));
        pnlTabel.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(222, 226, 230)));

        pnlTabelHeader.setBackground(new java.awt.Color(255, 255, 255));

        lblDaftarSupplier.setFont(new java.awt.Font("SansSerif", 1, 14));
        lblDaftarSupplier.setText("Daftar Supplier");

        lblTotal.setForeground(new java.awt.Color(108, 117, 125));
        lblTotal.setText("Total: 0 supplier");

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
                .addComponent(lblDaftarSupplier)
                .addGap(12, 12, 12)
                .addComponent(lblTotal)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnRefresh))
        );
        pnlTabelHeaderLayout.setVerticalGroup(
            pnlTabelHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
            .addComponent(lblDaftarSupplier)
            .addComponent(lblTotal)
            .addComponent(btnRefresh, 0, 30, Short.MAX_VALUE)
        );

        pnlCari.setBackground(new java.awt.Color(255, 255, 255));

        txtCari.setToolTipText("Cari nama, kode, telepon, atau contact person...");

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

        tblSupplier.setModel(new javax.swing.table.DefaultTableModel(
            new Object[][]{},
            new String[]{"ID", "Kode", "Nama Supplier", "Telepon", "Email", "Status"}
        ));
        tblSupplier.setRowHeight(28);
        tblSupplier.setSelectionBackground(new java.awt.Color(207, 226, 255));
        scrollTabel.setViewportView(tblSupplier);

        javax.swing.GroupLayout pnlTabelLayout = new javax.swing.GroupLayout(pnlTabel);
        pnlTabel.setLayout(pnlTabelLayout);
        pnlTabelLayout.setHorizontalGroup(
            pnlTabelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTabelLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlTabelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(pnlTabelHeader, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(pnlCari, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(scrollTabel, 0, 460, Short.MAX_VALUE))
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
                .addComponent(scrollTabel, 0, 410, Short.MAX_VALUE)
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
                .addComponent(pnlTabel, 0, Short.MAX_VALUE, Short.MAX_VALUE)
                .addGap(16, 16, 16))
        );
        pnlBodyLayout.setVerticalGroup(
            pnlBodyLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlBodyLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(pnlBodyLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(pnlForm, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(pnlTabel, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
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

    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(() -> new SupplierForm().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBatal;
    private javax.swing.JButton btnCari;
    private javax.swing.JButton btnHapus;
    private javax.swing.JButton btnRefresh;
    private javax.swing.JButton btnSimpan;
    private javax.swing.JCheckBox chkAktif;
    private javax.swing.JLabel lblAlamat;
    private javax.swing.JLabel lblContactPerson;
    private javax.swing.JLabel lblDaftarSupplier;
    private javax.swing.JLabel lblEmail;
    private javax.swing.JLabel lblFormTitle;
    private javax.swing.JLabel lblFormTitleHeader;
    private javax.swing.JLabel lblIconHeader;
    private javax.swing.JLabel lblKodeSupplier;
    private javax.swing.JLabel lblNamaSupplier;
    private javax.swing.JLabel lblStatus;
    private javax.swing.JLabel lblTelepon;
    private javax.swing.JLabel lblTotal;
    private javax.swing.JPanel pnlBody;
    private javax.swing.JPanel pnlCari;
    private javax.swing.JPanel pnlForm;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JPanel pnlTabel;
    private javax.swing.JPanel pnlTabelHeader;
    private javax.swing.JPanel pnlTombol;
    private javax.swing.JScrollPane scrollAlamat;
    private javax.swing.JScrollPane scrollTabel;
    private javax.swing.JTable tblSupplier;
    private javax.swing.JTextField txtCari;
    private javax.swing.JTextField txtContactPerson;
    private javax.swing.JTextField txtEmail;
    private javax.swing.JTextField txtKodeSupplier;
    private javax.swing.JTextField txtNamaSupplier;
    private javax.swing.JTextField txtTelepon;
    private javax.swing.JTextArea txtAlamat;
    // End of variables declaration//GEN-END:variables
}
