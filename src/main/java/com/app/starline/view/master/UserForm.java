/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package com.app.starline.view.master;

import com.app.starline.controller.UserController;
import com.app.starline.dao.UserDAO;
import com.app.starline.model.User;
import com.app.starline.utils.IconUtil;

import java.util.List;
import javax.swing.DefaultComboBoxModel;
import javax.swing.table.DefaultTableModel;

/**
 * UserForm — CRUD manajemen akun pengguna sistem.
 *
 * Layout: pnlForm (kiri) + pnlTabel (kanan).
 * Field: Username, Nama Lengkap, Email, Role (combo), Password (hanya saat tambah baru),
 *        Aktif (checkbox), tombol Reset Password untuk mode edit.
 *
 * @author ekoAryanto
 */
public class UserForm extends javax.swing.JFrame {

    private int idTerpilih = 0;

    public UserForm() {
        initComponents();
        applyIcons();
        wireExtraEvents();
        isiComboRole();
        muatTabel();
        modeTambah();
        setLocationRelativeTo(null);
    }

    private void applyIcons() {
        lblIconHeader.setIcon(IconUtil.getWhite("icon-user", 22, 22));
        lblIconHeader.setText(null);
        btnSimpan.setIcon(IconUtil.getWhite("icon-add", 16, 16));
        btnHapus.setIcon(IconUtil.getWhite("icon-delete", 16, 16));
        btnRefresh.setIcon(IconUtil.get("icon-refresh", 16, 16));
        btnCari.setIcon(IconUtil.get("icon-search", 16, 16));
    }

    private void isiComboRole() {
        DefaultComboBoxModel<String> model = new DefaultComboBoxModel<>(
            new String[]{"KASIR", "STAFF_GUDANG", "SUPERVISOR", "ADMIN"});
        cmbRole.setModel(model);
    }

    private void wireExtraEvents() {
        tblUser.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;
            int row = tblUser.getSelectedRow();
            if (row < 0) return;
            int id = (int) tblUser.getValueAt(row, 0);
            User u = UserDAO.getById(id);
            if (u == null) return;
            idTerpilih = u.getId();
            txtUsername.setText(u.getUsername());
            txtNamaLengkap.setText(u.getNamaLengkap());
            txtEmail.setText(u.getEmail() != null ? u.getEmail() : "");
            cmbRole.setSelectedItem(u.getRole());
            chkAktif.setSelected(u.isAktif());
            modeEdit();
        });

        txtCari.addActionListener(evt -> btnCariActionPerformed(evt));

        // Live search: tabel terfilter otomatis setiap kali user mengetik.
        // Password TIDAK ikut dicari/ditampilkan — lihat UserDAO.search().
        com.app.starline.utils.LiveSearchUtil.attach(txtCari, keyword ->
                muatTabelDenganData(UserController.search(keyword)));
    }

    private void muatTabel() {
        muatTabelDenganData(UserController.getAll());
    }

    private void muatTabelDenganData(List<User> data) {
        DefaultTableModel model = new DefaultTableModel(
            new Object[]{"ID","Username","Nama Lengkap","Role","Status"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        for (User u : data)
            model.addRow(new Object[]{u.getId(), u.getUsername(),
                u.getNamaLengkap(), u.getRole(), u.isAktif() ? "Aktif" : "Nonaktif"});
        tblUser.setModel(model);
        tblUser.getColumnModel().getColumn(0).setMaxWidth(45);
        tblUser.getColumnModel().getColumn(4).setPreferredWidth(70);
        lblTotal.setText("Total: " + data.size() + " user");
    }

    private void modeTambah() {
        idTerpilih = 0;
        txtUsername.setText("");
        txtNamaLengkap.setText("");
        txtEmail.setText("");
        txtPassword.setText("");
        cmbRole.setSelectedIndex(0);
        chkAktif.setSelected(true);
        lblFormTitle.setText("Tambah User Baru");
        lblPasswordInfo.setText("Password *");
        txtPassword.setEnabled(true);
        btnResetPassword.setEnabled(false);
        btnSimpan.setText("Simpan");
        btnHapus.setEnabled(false);
        lblStatus.setVisible(false);
        tblUser.clearSelection();
        txtUsername.requestFocus();
    }

    private void modeEdit() {
        lblFormTitle.setText("Edit User");
        lblPasswordInfo.setText("Password (kosongkan jika tidak diganti)");
        txtPassword.setText("");
        txtPassword.setEnabled(false); // password diubah via Reset Password
        btnResetPassword.setEnabled(true);
        btnSimpan.setText("Update");
        btnHapus.setEnabled(true);
        lblStatus.setVisible(false);
    }

    private void btnSimpanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSimpanActionPerformed
        User u = new User();
        u.setId(idTerpilih);
        u.setUsername(txtUsername.getText().trim());
        u.setNamaLengkap(txtNamaLengkap.getText().trim());
        u.setEmail(txtEmail.getText().trim());
        u.setRole((String) cmbRole.getSelectedItem());
        u.setAktif(chkAktif.isSelected());
        String pw = new String(txtPassword.getPassword()).trim();

        UserController.Result h = UserController.simpan(u, pw);
        lblStatus.setForeground(h.success ? new java.awt.Color(25,135,84) : new java.awt.Color(204,51,51));
        lblStatus.setText(h.message); lblStatus.setVisible(true);
        if (h.success) { muatTabel(); modeTambah(); }
    }//GEN-LAST:event_btnSimpanActionPerformed

    private void btnHapusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHapusActionPerformed
        if (idTerpilih <= 0) return;
        int ok = javax.swing.JOptionPane.showConfirmDialog(this,
            "Hapus user \"" + txtUsername.getText() + "\"?\nAksi ini tidak dapat dibatalkan.",
            "Konfirmasi", javax.swing.JOptionPane.YES_NO_OPTION, javax.swing.JOptionPane.WARNING_MESSAGE);
        if (ok != javax.swing.JOptionPane.YES_OPTION) return;
        UserController.Result h = UserController.hapus(idTerpilih);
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
        muatTabelDenganData(UserController.search(txtCari.getText()));
    }//GEN-LAST:event_btnCariActionPerformed

    private void btnResetPasswordActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnResetPasswordActionPerformed
        if (idTerpilih <= 0) return;
        String pwBaru = javax.swing.JOptionPane.showInputDialog(this,
            "Masukkan password baru untuk user \"" + txtUsername.getText() + "\":",
            "Reset Password", javax.swing.JOptionPane.PLAIN_MESSAGE);
        if (pwBaru == null || pwBaru.trim().isEmpty()) return;
        UserController.Result h = UserController.resetPassword(idTerpilih, pwBaru.trim());
        lblStatus.setForeground(h.success ? new java.awt.Color(25,135,84) : new java.awt.Color(204,51,51));
        lblStatus.setText(h.message); lblStatus.setVisible(true);
    }//GEN-LAST:event_btnResetPasswordActionPerformed

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlHeader = new javax.swing.JPanel();
        lblIconHeader = new javax.swing.JLabel();
        lblFormTitleHeader = new javax.swing.JLabel();
        pnlBody = new javax.swing.JPanel();
        pnlForm = new javax.swing.JPanel();
        lblFormTitle = new javax.swing.JLabel();
        lblUsername = new javax.swing.JLabel();
        txtUsername = new javax.swing.JTextField();
        lblNamaLengkap = new javax.swing.JLabel();
        txtNamaLengkap = new javax.swing.JTextField();
        lblEmail = new javax.swing.JLabel();
        txtEmail = new javax.swing.JTextField();
        lblRole = new javax.swing.JLabel();
        cmbRole = new javax.swing.JComboBox<>();
        lblPasswordInfo = new javax.swing.JLabel();
        txtPassword = new javax.swing.JPasswordField();
        btnResetPassword = new javax.swing.JButton();
        chkAktif = new javax.swing.JCheckBox();
        lblStatus = new javax.swing.JLabel();
        pnlTombol = new javax.swing.JPanel();
        btnSimpan = new javax.swing.JButton();
        btnHapus = new javax.swing.JButton();
        btnBatal = new javax.swing.JButton();
        pnlTabel = new javax.swing.JPanel();
        pnlTabelHeader = new javax.swing.JPanel();
        lblDaftarUser = new javax.swing.JLabel();
        lblTotal = new javax.swing.JLabel();
        btnRefresh = new javax.swing.JButton();
        pnlCari = new javax.swing.JPanel();
        txtCari = new javax.swing.JTextField();
        btnCari = new javax.swing.JButton();
        scrollTabel = new javax.swing.JScrollPane();
        tblUser = new javax.swing.JTable();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Starline - Manajemen User");
        setMinimumSize(new java.awt.Dimension(1000, 600));

        pnlHeader.setBackground(new java.awt.Color(0, 84, 166));
        pnlHeader.setPreferredSize(new java.awt.Dimension(1000, 56));

        lblIconHeader.setText("●");
        lblIconHeader.setForeground(new java.awt.Color(255, 255, 255));
        lblIconHeader.setPreferredSize(new java.awt.Dimension(24, 24));

        lblFormTitleHeader.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 16));
        lblFormTitleHeader.setForeground(new java.awt.Color(255, 255, 255));
        lblFormTitleHeader.setText("Manajemen User Sistem");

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
        pnlForm.setPreferredSize(new java.awt.Dimension(310, 500));

        lblFormTitle.setFont(new java.awt.Font("SansSerif", 1, 14));
        lblFormTitle.setText("Tambah User Baru");
        lblFormTitle.setPreferredSize(new java.awt.Dimension(270, 20));

        lblUsername.setText("Username *");
        txtUsername.setPreferredSize(new java.awt.Dimension(270, 30));

        lblNamaLengkap.setText("Nama Lengkap *");
        txtNamaLengkap.setPreferredSize(new java.awt.Dimension(270, 30));

        lblEmail.setText("Email");
        txtEmail.setPreferredSize(new java.awt.Dimension(270, 30));

        lblRole.setText("Role *");
        cmbRole.setModel(new javax.swing.DefaultComboBoxModel<>(
            new String[]{"KASIR","STAFF_GUDANG","SUPERVISOR","ADMIN"}));
        cmbRole.setPreferredSize(new java.awt.Dimension(270, 30));

        lblPasswordInfo.setText("Password *");
        txtPassword.setPreferredSize(new java.awt.Dimension(270, 30));

        btnResetPassword.setText("Reset Password...");
        btnResetPassword.setFocusPainted(false);
        btnResetPassword.setEnabled(false);
        btnResetPassword.setPreferredSize(new java.awt.Dimension(270, 30));
        btnResetPassword.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnResetPasswordActionPerformed(evt);
            }
        });

        chkAktif.setBackground(new java.awt.Color(255, 255, 255));
        chkAktif.setSelected(true);
        chkAktif.setText("Aktif");

        lblStatus.setForeground(new java.awt.Color(204, 51, 51));
        lblStatus.setText(" ");
        lblStatus.setVisible(false);
        lblStatus.setPreferredSize(new java.awt.Dimension(270, 18));

        pnlTombol.setBackground(new java.awt.Color(255, 255, 255));
        pnlTombol.setPreferredSize(new java.awt.Dimension(270, 36));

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
                    .addComponent(lblFormTitle, javax.swing.GroupLayout.DEFAULT_SIZE, 270, Short.MAX_VALUE)
                    .addComponent(lblUsername)
                    .addComponent(txtUsername, javax.swing.GroupLayout.DEFAULT_SIZE, 270, Short.MAX_VALUE)
                    .addComponent(lblNamaLengkap)
                    .addComponent(txtNamaLengkap, javax.swing.GroupLayout.DEFAULT_SIZE, 270, Short.MAX_VALUE)
                    .addComponent(lblEmail)
                    .addComponent(txtEmail, javax.swing.GroupLayout.DEFAULT_SIZE, 270, Short.MAX_VALUE)
                    .addComponent(lblRole)
                    .addComponent(cmbRole, javax.swing.GroupLayout.DEFAULT_SIZE, 270, Short.MAX_VALUE)
                    .addComponent(lblPasswordInfo)
                    .addComponent(txtPassword, javax.swing.GroupLayout.DEFAULT_SIZE, 270, Short.MAX_VALUE)
                    .addComponent(btnResetPassword, javax.swing.GroupLayout.DEFAULT_SIZE, 270, Short.MAX_VALUE)
                    .addComponent(chkAktif)
                    .addComponent(lblStatus, javax.swing.GroupLayout.DEFAULT_SIZE, 270, Short.MAX_VALUE)
                    .addComponent(pnlTombol, javax.swing.GroupLayout.DEFAULT_SIZE, 270, Short.MAX_VALUE))
                .addContainerGap())
        );
        pnlFormLayout.setVerticalGroup(
            pnlFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFormLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblFormTitle, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(14, 14, 14)
                .addComponent(lblUsername)
                .addGap(4, 4, 4)
                .addComponent(txtUsername, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(lblNamaLengkap)
                .addGap(4, 4, 4)
                .addComponent(txtNamaLengkap, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(lblEmail)
                .addGap(4, 4, 4)
                .addComponent(txtEmail, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(lblRole)
                .addGap(4, 4, 4)
                .addComponent(cmbRole, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(lblPasswordInfo)
                .addGap(4, 4, 4)
                .addComponent(txtPassword, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(btnResetPassword, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(chkAktif)
                .addGap(10, 10, 10)
                .addComponent(lblStatus, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(pnlTombol, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        pnlTabel.setBackground(new java.awt.Color(255, 255, 255));
        pnlTabel.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(222, 226, 230)));

        pnlTabelHeader.setBackground(new java.awt.Color(255, 255, 255));

        lblDaftarUser.setFont(new java.awt.Font("SansSerif", 1, 14));
        lblDaftarUser.setText("Daftar User");

        lblTotal.setForeground(new java.awt.Color(108, 117, 125));
        lblTotal.setText("Total: 0 user");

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
                .addComponent(lblDaftarUser)
                .addGap(12, 12, 12)
                .addComponent(lblTotal)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnRefresh))
        );
        pnlTabelHeaderLayout.setVerticalGroup(
            pnlTabelHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
            .addComponent(lblDaftarUser)
            .addComponent(lblTotal)
            .addComponent(btnRefresh, 0, 30, Short.MAX_VALUE)
        );

        pnlCari.setBackground(new java.awt.Color(255, 255, 255));

        txtCari.setToolTipText("Cari username, nama lengkap, email, atau role...");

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

        tblUser.setModel(new javax.swing.table.DefaultTableModel(
            new Object[][]{},
            new String[]{"ID","Username","Nama Lengkap","Role","Status"}
        ));
        tblUser.setRowHeight(28);
        tblUser.setSelectionBackground(new java.awt.Color(207, 226, 255));
        scrollTabel.setViewportView(tblUser);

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
        java.awt.EventQueue.invokeLater(() -> new UserForm().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBatal;
    private javax.swing.JButton btnCari;
    private javax.swing.JButton btnHapus;
    private javax.swing.JButton btnRefresh;
    private javax.swing.JButton btnResetPassword;
    private javax.swing.JButton btnSimpan;
    private javax.swing.JCheckBox chkAktif;
    private javax.swing.JComboBox<String> cmbRole;
    private javax.swing.JLabel lblDaftarUser;
    private javax.swing.JLabel lblEmail;
    private javax.swing.JLabel lblFormTitle;
    private javax.swing.JLabel lblFormTitleHeader;
    private javax.swing.JLabel lblIconHeader;
    private javax.swing.JLabel lblNamaLengkap;
    private javax.swing.JLabel lblPasswordInfo;
    private javax.swing.JLabel lblRole;
    private javax.swing.JLabel lblStatus;
    private javax.swing.JLabel lblTotal;
    private javax.swing.JLabel lblUsername;
    private javax.swing.JPanel pnlBody;
    private javax.swing.JPanel pnlCari;
    private javax.swing.JPanel pnlForm;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JPanel pnlTabel;
    private javax.swing.JPanel pnlTabelHeader;
    private javax.swing.JPanel pnlTombol;
    private javax.swing.JScrollPane scrollTabel;
    private javax.swing.JTable tblUser;
    private javax.swing.JPasswordField txtPassword;
    private javax.swing.JTextField txtCari;
    private javax.swing.JTextField txtEmail;
    private javax.swing.JTextField txtNamaLengkap;
    private javax.swing.JTextField txtUsername;
    // End of variables declaration//GEN-END:variables
}
