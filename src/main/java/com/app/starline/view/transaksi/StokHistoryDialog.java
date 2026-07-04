package com.app.starline.view.transaksi;

import com.app.starline.dao.RiwayatStokDAO;
import com.app.starline.model.RiwayatStok;
import com.app.starline.utils.IconUtil;
import com.app.starline.view.component.TableRenderer;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * StokHistoryDialog — popup modal menampilkan riwayat penyesuaian stok
 * manual (dari StokForm) untuk satu barang: stok sebelum/sesudah, selisih,
 * alasan, siapa yang mengubah, dan kapan.
 *
 * Dialog ini dibangun programatik (bukan lewat Form Editor / Matisse),
 * mengikuti pola BarangFormDialog di project ini — JDialog popup sederhana
 * tidak butuh drag-and-drop.
 *
 * Data hanya baca (read-only) lewat RiwayatStokDAO.getByBarangId(); baris
 * riwayat ditulis otomatis oleh BarangDAO.updateStokDenganRiwayat() saat
 * StokForm menyimpan penyesuaian, jadi dialog ini tidak punya tombol simpan.
 *
 * @author ekoAryanto
 */
public class StokHistoryDialog extends JDialog {

    private JTable tblRiwayat;
    private JLabel lblKosong;

    public StokHistoryDialog(JFrame parent, int barangId, String namaBarang) {
        super(parent, true);
        setTitle("Riwayat Penyesuaian Stok");
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        setResizable(true);
        bangunUi(namaBarang);
        muatRiwayat(barangId);
        setMinimumSize(new Dimension(640, 420));
        pack();
        setLocationRelativeTo(parent);
    }

    public void tampilkan() {
        setVisible(true);
    }

    // ====================================================================
    //  UI
    // ====================================================================
    private void bangunUi(String namaBarang) {
        JPanel pnlRoot = new JPanel(new BorderLayout(0, 0));
        pnlRoot.setBackground(Color.WHITE);

        // ---- Header ----
        JPanel pnlHeader = new JPanel(new BorderLayout());
        pnlHeader.setBackground(new Color(0, 84, 166));
        pnlHeader.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));

        JPanel pnlHeaderKiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        pnlHeaderKiri.setOpaque(false);
        JLabel lblIcon = new JLabel(IconUtil.getWhite("icon-receipt", 20, 20));

        JPanel pnlHeaderTeks = new JPanel();
        pnlHeaderTeks.setOpaque(false);
        pnlHeaderTeks.setLayout(new BoxLayout(pnlHeaderTeks, BoxLayout.Y_AXIS));
        JLabel lblTitle = new JLabel("Riwayat Penyesuaian Stok");
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 15));
        lblTitle.setForeground(Color.WHITE);
        JLabel lblSubtitle = new JLabel(namaBarang);
        lblSubtitle.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblSubtitle.setForeground(new Color(210, 227, 244));
        pnlHeaderTeks.add(lblTitle);
        pnlHeaderTeks.add(lblSubtitle);

        pnlHeaderKiri.add(lblIcon);
        pnlHeaderKiri.add(pnlHeaderTeks);
        pnlHeader.add(pnlHeaderKiri, BorderLayout.WEST);
        pnlRoot.add(pnlHeader, BorderLayout.NORTH);

        // ---- Tabel riwayat ----
        String[] kolom = {"Tanggal", "Stok Sebelum", "Stok Sesudah", "Selisih", "Alasan", "Diubah Oleh"};
        DefaultTableModel model = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        tblRiwayat = new JTable(model);
        tblRiwayat.setRowHeight(28);
        tblRiwayat.setFont(tblRiwayat.getFont().deriveFont(12.5f));
        tblRiwayat.getTableHeader().setReorderingAllowed(false);
        tblRiwayat.setFillsViewportHeight(true);
        TableRenderer.terapkanZebra(tblRiwayat);
        tblRiwayat.getColumnModel().getColumn(1).setCellRenderer(TableRenderer.rataKanan());
        tblRiwayat.getColumnModel().getColumn(2).setCellRenderer(TableRenderer.rataKanan());
        tblRiwayat.getColumnModel().getColumn(3).setCellRenderer(rendererSelisih());
        tblRiwayat.getColumnModel().getColumn(0).setPreferredWidth(120);
        tblRiwayat.getColumnModel().getColumn(4).setPreferredWidth(200);

        JScrollPane scrollTabel = new JScrollPane(tblRiwayat);
        scrollTabel.setBorder(BorderFactory.createEmptyBorder());

        lblKosong = new JLabel("Belum ada riwayat penyesuaian untuk barang ini.", SwingConstants.CENTER);
        lblKosong.setForeground(new Color(108, 117, 125));
        lblKosong.setFont(lblKosong.getFont().deriveFont(13f));
        lblKosong.setVisible(false);

        JPanel pnlTengah = new JPanel(new BorderLayout());
        pnlTengah.setBackground(Color.WHITE);
        pnlTengah.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));
        pnlTengah.add(scrollTabel, BorderLayout.CENTER);
        pnlTengah.add(lblKosong, BorderLayout.SOUTH);
        pnlRoot.add(pnlTengah, BorderLayout.CENTER);

        // ---- Toolbar tombol ----
        JPanel pnlTombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 12));
        pnlTombol.setBackground(new Color(245, 246, 248));
        pnlTombol.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(222, 226, 230)));

        JButton btnTutup = new JButton("Tutup");
        btnTutup.setFocusPainted(false);
        btnTutup.addActionListener(e -> dispose());
        pnlTombol.add(btnTutup);
        pnlRoot.add(pnlTombol, BorderLayout.SOUTH);

        setContentPane(pnlRoot);
    }

    private void muatRiwayat(int barangId) {
        List<RiwayatStok> list = RiwayatStokDAO.getByBarangId(barangId);
        DefaultTableModel model = (DefaultTableModel) tblRiwayat.getModel();
        model.setRowCount(0);
        for (RiwayatStok r : list) {
            model.addRow(new Object[]{
                    r.getTanggal(),
                    r.getStokSebelum(),
                    r.getStokSesudah(),
                    r.getSelisihBertanda(),
                    r.getAlasan(),
                    r.getNamaUser()
            });
        }
        boolean kosong = list.isEmpty();
        lblKosong.setVisible(kosong);
        tblRiwayat.setVisible(!kosong);
    }

    /** Selisih positif (penambahan) hijau, negatif (pengurangan) merah, rata kanan. */
    private DefaultTableCellRenderer rendererSelisih() {
        return new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                             boolean hasFocus, int row, int col) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, col);
                setHorizontalAlignment(SwingConstants.RIGHT);
                String teks = String.valueOf(value);
                if (teks.startsWith("+")) {
                    setForeground(isSelected ? c.getForeground() : TableRenderer.HIJAU_AMAN);
                } else if (teks.startsWith("-")) {
                    setForeground(isSelected ? c.getForeground() : TableRenderer.MERAH_KRITIS);
                }
                setFont(getFont().deriveFont(Font.BOLD));
                return c;
            }
        };
    }
}
