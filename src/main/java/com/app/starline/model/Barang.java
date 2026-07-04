package com.app.starline.model;

import java.math.BigDecimal;

/**
 * Model POJO untuk tabel `barang`.
 */
public class Barang {

    private int id;
    private String kodeBarang;
    private String plu;
    private String barcode;
    private String modis;
    private String namaBarang;
    private int kategoriId;
    private String namaKategori; // hasil JOIN, untuk tampilan tabel
    private int supplierId;
    private String namaSupplier; // hasil JOIN, untuk tampilan tabel
    private BigDecimal hargaBeli;
    private BigDecimal hargaJual;
    private int stok;
    private int stokMinimum;
    private String satuan;
    private String deskripsi;
    private String imageUrl;

    public Barang() {
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getKodeBarang() { return kodeBarang; }
    public void setKodeBarang(String kodeBarang) { this.kodeBarang = kodeBarang; }

    public String getPlu() { return plu; }
    public void setPlu(String plu) { this.plu = plu; }

    public String getBarcode() { return barcode; }
    public void setBarcode(String barcode) { this.barcode = barcode; }

    public String getModis() { return modis; }
    public void setModis(String modis) { this.modis = modis; }

    public String getNamaBarang() { return namaBarang; }
    public void setNamaBarang(String namaBarang) { this.namaBarang = namaBarang; }

    public int getKategoriId() { return kategoriId; }
    public void setKategoriId(int kategoriId) { this.kategoriId = kategoriId; }

    public String getNamaKategori() { return namaKategori; }
    public void setNamaKategori(String namaKategori) { this.namaKategori = namaKategori; }

    public int getSupplierId() { return supplierId; }
    public void setSupplierId(int supplierId) { this.supplierId = supplierId; }

    public String getNamaSupplier() { return namaSupplier; }
    public void setNamaSupplier(String namaSupplier) { this.namaSupplier = namaSupplier; }

    public BigDecimal getHargaBeli() { return hargaBeli; }
    public void setHargaBeli(BigDecimal hargaBeli) { this.hargaBeli = hargaBeli; }

    public BigDecimal getHargaJual() { return hargaJual; }
    public void setHargaJual(BigDecimal hargaJual) { this.hargaJual = hargaJual; }

    public int getStok() { return stok; }
    public void setStok(int stok) { this.stok = stok; }

    public int getStokMinimum() { return stokMinimum; }
    public void setStokMinimum(int stokMinimum) { this.stokMinimum = stokMinimum; }

    public String getSatuan() { return satuan; }
    public void setSatuan(String satuan) { this.satuan = satuan; }

    public String getDeskripsi() { return deskripsi; }
    public void setDeskripsi(String deskripsi) { this.deskripsi = deskripsi; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    /** True jika stok sudah menyentuh atau di bawah batas minimum. */
    public boolean isStokKritis() {
        return stok <= stokMinimum;
    }
}
