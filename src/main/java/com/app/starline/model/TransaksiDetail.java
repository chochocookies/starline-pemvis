package com.app.starline.model;

import java.math.BigDecimal;

/**
 * Model untuk satu baris item di keranjang transaksi (belum disimpan ke DB).
 * Dipakai sebagai row data tabel keranjang pada PenjualanForm.
 */
public class TransaksiDetail {

    private int barangId;
    private String kodeBarang;
    private String namaBarang;
    private int stokTersedia;
    private BigDecimal hargaSatuan;
    private int qty;
    private BigDecimal diskon;
    private String satuan;

    public TransaksiDetail() {
        this.diskon = BigDecimal.ZERO;
    }

    public int getBarangId() { return barangId; }
    public void setBarangId(int barangId) { this.barangId = barangId; }

    public String getKodeBarang() { return kodeBarang; }
    public void setKodeBarang(String kodeBarang) { this.kodeBarang = kodeBarang; }

    public String getNamaBarang() { return namaBarang; }
    public void setNamaBarang(String namaBarang) { this.namaBarang = namaBarang; }

    public int getStokTersedia() { return stokTersedia; }
    public void setStokTersedia(int stokTersedia) { this.stokTersedia = stokTersedia; }

    public BigDecimal getHargaSatuan() { return hargaSatuan; }
    public void setHargaSatuan(BigDecimal hargaSatuan) { this.hargaSatuan = hargaSatuan; }

    public int getQty() { return qty; }
    public void setQty(int qty) { this.qty = qty; }

    public BigDecimal getDiskon() { return diskon; }
    public void setDiskon(BigDecimal diskon) { this.diskon = diskon; }

    public String getSatuan() { return satuan; }
    public void setSatuan(String satuan) { this.satuan = satuan; }

    /** subtotal = (hargaSatuan * qty) - diskon */
    public BigDecimal getSubtotal() {
        BigDecimal total = hargaSatuan.multiply(BigDecimal.valueOf(qty));
        return total.subtract(diskon != null ? diskon : BigDecimal.ZERO);
    }
}
