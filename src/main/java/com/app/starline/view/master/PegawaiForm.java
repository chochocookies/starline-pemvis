/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package com.app.starline.view.master;

import com.app.starline.controller.PegawaiController;
import com.app.starline.dao.PegawaiDAO;
import com.app.starline.utils.IconUtil;

import java.util.List;
import javax.swing.DefaultComboBoxModel;
import javax.swing.table.DefaultTableModel;

/**
 * PegawaiForm — CRUD master data Pegawai (karyawan).
 *
 * Layout: pnlForm (kiri) + pnlTabel (kanan).
 * Field: NIK (auto-generate), Nama, Jabatan, Telepon, Email,
 *        Alamat, Tanggal Masuk, Status (combo: Aktif/Cuti/Resign).
 *
 * @author ekoAryanto
 */
public class PegawaiForm extends javax.swing.JFrame {

    private int idTerpilih = 0;

    public PegawaiForm() {
        initComponents();
        applyIcons();
        wireExtraEvents();
        isiComboStatus();
        muatTabel();
        modeTambah();
        setLocationRelativeTo(null);
    }

    private void applyIcons() {
        lblIconHeader.setIcon(IconUtil.getWhite("icon-pegawai", 22, 22));
        lblIconHeader.setText(null);
        btnSimpan.setIcon(IconUtil.getWhite("icon-add", 16, 16));
        btnHapus.setIcon(IconUtil.getWhite("icon-delete", 16, 16));
        btnRefresh.setIcon(IconUtil.get("icon-refresh", 16, 16));
        btnCari.setIcon(IconUtil.get("icon-search", 16, 16));
    }

    private void isiComboStatus() {
        cmbStatus.setModel(new DefaultComboBoxModel<>(new String[]{"Aktif","Cuti","Resign"}));
    }

    private void wireExtraEvents() {
        tblPegawai.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;
            int row = tblPegawai.getSelectedRow();
            if (row < 0) return;
            int id = (int) tblPegawai.getValueAt(row, 0);
            Object[] p = PegawaiDAO.getById(id);
            if (p == null) return;
            idTerpilih = id;
            txtNik.setText(p[1] != null ? p[1].toString() : "");
            txtNama.setText(p[2] != null ? p[2].toString() : "");
            txtJabatan.setText(p[3] != null ? p[3].toString() : "");
            txtTelepon.setText(p[4] != null ? p[4].toString() : "");
            txtEmail.setText(p[5] != null ? p[5].toString() : "");
            txtAlamat.setText(p[6] != null ? p[6].toString() : "");
            txtTglMasuk.setText(p[7] != null ? p[7].toString() : "");
            cmbStatus.setSelectedItem(p[8] != null ? p[8].toString() : "Aktif");
            modeEdit();
        });

        txtCari.addActionListener(evt -> btnCariActionPerformed(evt));

        // Live search: tabel terfilter otomatis setiap kali user mengetik.
        com.app.starline.utils.LiveSearchUtil.attach(txtCari, keyword ->
                muatTabelDenganData(PegawaiController.search(keyword)));
    }

    private void muatTabel() {
        muatTabelDenganData(PegawaiController.getAll());
    }

    private void muatTabelDenganData(List<Object[]> data) {
        DefaultTableModel model = new DefaultTableModel(
            new Object[]{"ID","NIK","Nama","Jabatan","Telepon","Status"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        for (Object[] p : data)
            model.addRow(new Object[]{p[0],p[1],p[2],p[3],p[4],p[8]});
        tblPegawai.setModel(model);
        tblPegawai.getColumnModel().getColumn(0).setMaxWidth(45);
        tblPegawai.getColumnModel().getColumn(1).setPreferredWidth(80);
        tblPegawai.getColumnModel().getColumn(5).setPreferredWidth(70);
        lblTotal.setText("Total: " + data.size() + " pegawai");
    }

    private void modeTambah() {
        idTerpilih = 0;
        txtNik.setText(PegawaiController.generateNik());
        txtNama.setText("");
        txtJabatan.setText("");
        txtTelepon.setText("");
        txtEmail.setText("");
        txtAlamat.setText("");
        txtTglMasuk.setText("");
        cmbStatus.setSelectedIndex(0);
        lblFormTitle.setText("Tambah Pegawai Baru");
        btnSimpan.setText("Simpan");
        btnHapus.setEnabled(false);
        lblStatus.setVisible(false);
        tblPegawai.clearSelection();
        txtNama.requestFocus();
    }

    private void modeEdit() {
        lblFormTitle.setText("Edit Pegawai");
        btnSimpan.setText("Update");
        btnHapus.setEnabled(true);
        lblStatus.setVisible(false);
    }

    private void btnSimpanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSimpanActionPerformed
        PegawaiController.Result h = PegawaiController.simpan(
            idTerpilih,
            txtNik.getText().trim(),
            txtNama.getText().trim(),
            txtJabatan.getText().trim(),
            txtTelepon.getText().trim(),
            txtEmail.getText().trim(),
            txtAlamat.getText().trim(),
            txtTglMasuk.getText().trim(),
            (String) cmbStatus.getSelectedItem()
        );
        lblStatus.setForeground(h.success ? new java.awt.Color(25,135,84) : new java.awt.Color(204,51,51));
        lblStatus.setText(h.message); lblStatus.setVisible(true);
        if (h.success) { muatTabel(); modeTambah(); }
    }//GEN-LAST:event_btnSimpanActionPerformed

    private void btnHapusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHapusActionPerformed
        if (idTerpilih <= 0) return;
        int ok = javax.swing.JOptionPane.showConfirmDialog(this,
            "Hapus pegawai \"" + txtNama.getText() + "\"?",
            "Konfirmasi", javax.swing.JOptionPane.YES_NO_OPTION, javax.swing.JOptionPane.WARNING_MESSAGE);
        if (ok != javax.swing.JOptionPane.YES_OPTION) return;
        PegawaiController.Result h = PegawaiController.hapus(idTerpilih);
        lblStatus.setForeground(h.success ? new java.awt.Color(25,135,84) : new java.awt.Color(204,51,51));
        lblStatus.setText(h.message); lblStatus.setVisible(true);
        if (h.success) { muatTabel(); modeTambah(); }
    }//GEN-LAST:event_btnHapusActionPerformed

    private void btnBatalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBatalActionPerformed
        modeTambah();
    }//GEN-LAST:event_btnBatalActionPerformed

    private void btnRefreshActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefreshActionPerformed
        txtCari.setText("");
        muatTabel(); modeTambah();
    }//GEN-LAST:event_btnRefreshActionPerformed

    private void btnCariActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCariActionPerformed
        muatTabelDenganData(PegawaiController.search(txtCari.getText()));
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
        lblNik = new javax.swing.JLabel();
        txtNik = new javax.swing.JTextField();
        lblNama = new javax.swing.JLabel();
        txtNama = new javax.swing.JTextField();
        lblJabatan = new javax.swing.JLabel();
        txtJabatan = new javax.swing.JTextField();
        lblTelepon = new javax.swing.JLabel();
        txtTelepon = new javax.swing.JTextField();
        lblEmail = new javax.swing.JLabel();
        txtEmail = new javax.swing.JTextField();
        lblAlamat = new javax.swing.JLabel();
        scrollAlamat = new javax.swing.JScrollPane();
        txtAlamat = new javax.swing.JTextArea();
        lblTglMasuk = new javax.swing.JLabel();
        txtTglMasuk = new javax.swing.JTextField();
        lblStatusPegawai = new javax.swing.JLabel();
        cmbStatus = new javax.swing.JComboBox<>();
        lblStatus = new javax.swing.JLabel();
        pnlTombol = new javax.swing.JPanel();
        btnSimpan = new javax.swing.JButton();
        btnHapus = new javax.swing.JButton();
        btnBatal = new javax.swing.JButton();
        pnlTabel = new javax.swing.JPanel();
        pnlTabelHeader = new javax.swing.JPanel();
        lblDaftarPegawai = new javax.swing.JLabel();
        lblTotal = new javax.swing.JLabel();
        btnRefresh = new javax.swing.JButton();
        pnlCari = new javax.swing.JPanel();
        txtCari = new javax.swing.JTextField();
        btnCari = new javax.swing.JButton();
        scrollTabel = new javax.swing.JScrollPane();
        tblPegawai = new javax.swing.JTable();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Starline - Data Pegawai");
        setMinimumSize(new java.awt.Dimension(1000, 600));

        pnlHeader.setBackground(new java.awt.Color(0, 84, 166));
        pnlHeader.setPreferredSize(new java.awt.Dimension(1000, 56));

        lblIconHeader.setText("●");
        lblIconHeader.setForeground(new java.awt.Color(255, 255, 255));
        lblIconHeader.setPreferredSize(new java.awt.Dimension(24, 24));

        lblFormTitleHeader.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 16));
        lblFormTitleHeader.setForeground(new java.awt.Color(255, 255, 255));
        lblFormTitleHeader.setText("Manajemen Data Pegawai");

        javax.swing.GroupLayout pnlHeaderLayout = new javax.swing.GroupLayout(pnlHeader);
        pnlHeader.setLayout(pnlHeaderLayout);
        pnlHeaderLayout.setHorizontalGroup(
            pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHeaderLayout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addComponent(lblIconHeader, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(lblFormTitleHeader)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        pnlHeaderLayout.setVerticalGroup(
            pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
            .addComponent(lblIconHeader, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
            .addComponent(lblFormTitleHeader)
        );

        pnlBody.setBackground(new java.awt.Color(245, 246, 248));

        pnlForm.setBackground(new java.awt.Color(255, 255, 255));
        pnlForm.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(222, 226, 230)));
        pnlForm.setPreferredSize(new java.awt.Dimension(320, 540));

        lblFormTitle.setFont(new java.awt.Font("SansSerif", 1, 14));
        lblFormTitle.setText("Tambah Pegawai Baru");
        lblFormTitle.setPreferredSize(new java.awt.Dimension(280, 20));

        lblNik.setText("NIK *");
        txtNik.setPreferredSize(new java.awt.Dimension(280, 30));

        lblNama.setText("Nama Pegawai *");
        txtNama.setPreferredSize(new java.awt.Dimension(280, 30));

        lblJabatan.setText("Jabatan");
        txtJabatan.setPreferredSize(new java.awt.Dimension(280, 30));

        lblTelepon.setText("Telepon");
        txtTelepon.setPreferredSize(new java.awt.Dimension(280, 30));

        lblEmail.setText("Email");
        txtEmail.setPreferredSize(new java.awt.Dimension(280, 30));

        lblAlamat.setText("Alamat");
        txtAlamat.setColumns(20);
        txtAlamat.setRows(3);
        txtAlamat.setLineWrap(true);
        txtAlamat.setWrapStyleWord(true);
        scrollAlamat.setViewportView(txtAlamat);
        scrollAlamat.setPreferredSize(new java.awt.Dimension(280, 75));

        lblTglMasuk.setText("Tanggal Masuk (yyyy-MM-dd)");
        txtTglMasuk.setPreferredSize(new java.awt.Dimension(280, 30));
        txtTglMasuk.setToolTipText("Format: yyyy-MM-dd, contoh: 2024-01-15");

        lblStatusPegawai.setText("Status");
        cmbStatus.setModel(new javax.swing.DefaultComboBoxModel<>(new String[]{"Aktif","Cuti","Resign"}));
        cmbStatus.setPreferredSize(new java.awt.Dimension(280, 30));

        lblStatus.setForeground(new java.awt.Color(204, 51, 51));
        lblStatus.setText(" ");
        lblStatus.setVisible(false);
        lblStatus.setPreferredSize(new java.awt.Dimension(280, 18));

        pnlTombol.setBackground(new java.awt.Color(255, 255, 255));
        pnlTombol.setPreferredSize(new java.awt.Dimension(280, 36));

        btnSimpan.setBackground(new java.awt.Color(0, 84, 166));
        btnSimpan.setForeground(new java.awt.Color(255, 255, 255));
        btnSimpan.setText("Simpan");
        btnSimpan.setFocusPainted(false);
        btnSimpan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) { btnSimpanActionPerformed(evt); }
        });

        btnHapus.setBackground(new java.awt.Color(220, 53, 69));
        btnHapus.setForeground(new java.awt.Color(255, 255, 255));
        btnHapus.setText("Hapus");
        btnHapus.setFocusPainted(false);
        btnHapus.setEnabled(false);
        btnHapus.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) { btnHapusActionPerformed(evt); }
        });

        btnBatal.setText("Batal");
        btnBatal.setFocusPainted(false);
        btnBatal.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) { btnBatalActionPerformed(evt); }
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
                    .addComponent(lblFormTitle, javax.swing.GroupLayout.DEFAULT_SIZE, 280, Short.MAX_VALUE)
                    .addComponent(lblNik)
                    .addComponent(txtNik, javax.swing.GroupLayout.DEFAULT_SIZE, 280, Short.MAX_VALUE)
                    .addComponent(lblNama)
                    .addComponent(txtNama, javax.swing.GroupLayout.DEFAULT_SIZE, 280, Short.MAX_VALUE)
                    .addComponent(lblJabatan)
                    .addComponent(txtJabatan, javax.swing.GroupLayout.DEFAULT_SIZE, 280, Short.MAX_VALUE)
                    .addComponent(lblTelepon)
                    .addComponent(txtTelepon, javax.swing.GroupLayout.DEFAULT_SIZE, 280, Short.MAX_VALUE)
                    .addComponent(lblEmail)
                    .addComponent(txtEmail, javax.swing.GroupLayout.DEFAULT_SIZE, 280, Short.MAX_VALUE)
                    .addComponent(lblAlamat)
                    .addComponent(scrollAlamat, javax.swing.GroupLayout.DEFAULT_SIZE, 280, Short.MAX_VALUE)
                    .addComponent(lblTglMasuk)
                    .addComponent(txtTglMasuk, javax.swing.GroupLayout.DEFAULT_SIZE, 280, Short.MAX_VALUE)
                    .addComponent(lblStatusPegawai)
                    .addComponent(cmbStatus, javax.swing.GroupLayout.DEFAULT_SIZE, 280, Short.MAX_VALUE)
                    .addComponent(lblStatus, javax.swing.GroupLayout.DEFAULT_SIZE, 280, Short.MAX_VALUE)
                    .addComponent(pnlTombol, javax.swing.GroupLayout.DEFAULT_SIZE, 280, Short.MAX_VALUE))
                .addContainerGap())
        );
        pnlFormLayout.setVerticalGroup(
            pnlFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFormLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblFormTitle, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(14, 14, 14)
                .addComponent(lblNik)
                .addGap(4, 4, 4)
                .addComponent(txtNik, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(lblNama)
                .addGap(4, 4, 4)
                .addComponent(txtNama, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(lblJabatan)
                .addGap(4, 4, 4)
                .addComponent(txtJabatan, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(lblTelepon)
                .addGap(4, 4, 4)
                .addComponent(txtTelepon, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(lblEmail)
                .addGap(4, 4, 4)
                .addComponent(txtEmail, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(lblAlamat)
                .addGap(4, 4, 4)
                .addComponent(scrollAlamat, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(lblTglMasuk)
                .addGap(4, 4, 4)
                .addComponent(txtTglMasuk, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(lblStatusPegawai)
                .addGap(4, 4, 4)
                .addComponent(cmbStatus, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(lblStatus, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(pnlTombol, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        pnlTabel.setBackground(new java.awt.Color(255, 255, 255));
        pnlTabel.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(222, 226, 230)));

        pnlTabelHeader.setBackground(new java.awt.Color(255, 255, 255));

        lblDaftarPegawai.setFont(new java.awt.Font("SansSerif", 1, 14));
        lblDaftarPegawai.setText("Daftar Pegawai");

        lblTotal.setForeground(new java.awt.Color(108, 117, 125));
        lblTotal.setText("Total: 0 pegawai");

        btnRefresh.setText("Refresh");
        btnRefresh.setFocusPainted(false);
        btnRefresh.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) { btnRefreshActionPerformed(evt); }
        });

        javax.swing.GroupLayout pnlTabelHeaderLayout = new javax.swing.GroupLayout(pnlTabelHeader);
        pnlTabelHeader.setLayout(pnlTabelHeaderLayout);
        pnlTabelHeaderLayout.setHorizontalGroup(
            pnlTabelHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTabelHeaderLayout.createSequentialGroup()
                .addComponent(lblDaftarPegawai)
                .addGap(12, 12, 12)
                .addComponent(lblTotal)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnRefresh))
        );
        pnlTabelHeaderLayout.setVerticalGroup(
            pnlTabelHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
            .addComponent(lblDaftarPegawai)
            .addComponent(lblTotal)
            .addComponent(btnRefresh, 0, 30, Short.MAX_VALUE)
        );

        pnlCari.setBackground(new java.awt.Color(255, 255, 255));

        txtCari.setToolTipText("Cari NIK, nama, jabatan, atau telepon...");

        btnCari.setText("Cari");
        btnCari.setFocusPainted(false);
        btnCari.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) { btnCariActionPerformed(evt); }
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

        tblPegawai.setModel(new javax.swing.table.DefaultTableModel(
            new Object[][]{},
            new String[]{"ID","NIK","Nama","Jabatan","Telepon","Status"}
        ));
        tblPegawai.setRowHeight(28);
        tblPegawai.setSelectionBackground(new java.awt.Color(207, 226, 255));
        scrollTabel.setViewportView(tblPegawai);

        javax.swing.GroupLayout pnlTabelLayout = new javax.swing.GroupLayout(pnlTabel);
        pnlTabel.setLayout(pnlTabelLayout);
        pnlTabelLayout.setHorizontalGroup(
            pnlTabelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTabelLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlTabelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(pnlTabelHeader, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(pnlCari, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(scrollTabel, 0, 480, Short.MAX_VALUE))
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
                .addComponent(scrollTabel, 0, 440, Short.MAX_VALUE)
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
        java.awt.EventQueue.invokeLater(() -> new PegawaiForm().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBatal;
    private javax.swing.JButton btnCari;
    private javax.swing.JButton btnHapus;
    private javax.swing.JButton btnRefresh;
    private javax.swing.JButton btnSimpan;
    private javax.swing.JComboBox<String> cmbStatus;
    private javax.swing.JLabel lblAlamat;
    private javax.swing.JLabel lblDaftarPegawai;
    private javax.swing.JLabel lblEmail;
    private javax.swing.JLabel lblFormTitle;
    private javax.swing.JLabel lblFormTitleHeader;
    private javax.swing.JLabel lblIconHeader;
    private javax.swing.JLabel lblJabatan;
    private javax.swing.JLabel lblNama;
    private javax.swing.JLabel lblNik;
    private javax.swing.JLabel lblStatus;
    private javax.swing.JLabel lblStatusPegawai;
    private javax.swing.JLabel lblTglMasuk;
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
    private javax.swing.JTable tblPegawai;
    private javax.swing.JTextArea txtAlamat;
    private javax.swing.JTextField txtCari;
    private javax.swing.JTextField txtEmail;
    private javax.swing.JTextField txtJabatan;
    private javax.swing.JTextField txtNama;
    private javax.swing.JTextField txtNik;
    private javax.swing.JTextField txtTelepon;
    private javax.swing.JTextField txtTglMasuk;
    // End of variables declaration//GEN-END:variables
}
