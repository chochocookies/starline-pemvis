package com.app.starline.controller;

import com.app.starline.dao.DashboardDAO;
import javax.swing.table.DefaultTableModel;

/**
 * Controller untuk DashboardForm.
 * Menjembatani view dengan DashboardDAO supaya DashboardForm tidak
 * memanggil DAO secara langsung (jaga lapisan MVC tetap rapi).
 *
 * Cara pakai di DashboardForm:
 *   DashboardController.Ringkasan r = DashboardController.getRingkasan();
 *   setDataRingkasan(r.totalBarang, r.supplierAktif, r.totalCustomer,
 *                     r.penjualanHariIniFormatted, r.stokKritis);
 *
 *   tblTrxTerakhir.setModel(DashboardController.getTabelTrxTerakhir());
 *   tblAktivitas.setModel(DashboardController.getTabelAktivitas());
 */
public class DashboardController {

    /** Kumpulan data ringkasan 5 summary card di dashboard. */
    public static class Ringkasan {
        public final int totalBarang;
        public final int supplierAktif;
        public final int totalCustomer;
        public final double penjualanHariIni;
        public final int stokKritis;

        public Ringkasan(int totalBarang, int supplierAktif, int totalCustomer,
                          double penjualanHariIni, int stokKritis) {
            this.totalBarang = totalBarang;
            this.supplierAktif = supplierAktif;
            this.totalCustomer = totalCustomer;
            this.penjualanHariIni = penjualanHariIni;
            this.stokKritis = stokKritis;
        }

        /** Format Rupiah siap tampil, contoh: "Rp 3.800.000" */
        public String getPenjualanHariIniFormatted() {
            return "Rp " + String.format("%,.0f", penjualanHariIni);
        }
    }

    /** Ambil seluruh data ringkasan summary card dalam satu pemanggilan. */
    public static Ringkasan getRingkasan() {
        return new Ringkasan(
                DashboardDAO.getTotalBarang(),
                DashboardDAO.getTotalSupplierAktif(),
                DashboardDAO.getTotalCustomer(),
                DashboardDAO.getPenjualanHariIni(),
                DashboardDAO.getJumlahStokKritis()
        );
    }

    public static DefaultTableModel getTabelTrxTerakhir() {
        return DashboardDAO.getTabelTrxTerakhir();
    }

    public static DefaultTableModel getTabelAktivitas() {
        return DashboardDAO.getTabelAktivitas();
    }
}
