package com.app.starline.model;

/**
 * Model POJO untuk tabel `riwayat_stok` — jejak audit setiap penyesuaian
 * stok manual yang dilakukan lewat StokForm (bukan dari transaksi
 * penjualan/pembelian, yang mengubah stok lewat jalur lain).
 *
 * namaBarang, kodeBarang, dan namaUser adalah kolom hasil JOIN (bukan
 * kolom asli tabel riwayat_stok) — hanya diisi oleh RiwayatStokDAO saat
 * data dibaca untuk ditampilkan, supaya UI tidak perlu query terpisah.
 *
 * @author ekoAryanto
 */
public class RiwayatStok {

    private int id;
    private int barangId;
    private String kodeBarang;
    private String namaBarang;
    private int userId;
    private String namaUser;
    private int stokSebelum;
    private int stokSesudah;
    private int selisih;
    private String alasan;
    private String tanggal;

    public RiwayatStok() {
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getBarangId() { return barangId; }
    public void setBarangId(int barangId) { this.barangId = barangId; }

    public String getKodeBarang() { return kodeBarang; }
    public void setKodeBarang(String kodeBarang) { this.kodeBarang = kodeBarang; }

    public String getNamaBarang() { return namaBarang; }
    public void setNamaBarang(String namaBarang) { this.namaBarang = namaBarang; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getNamaUser() { return namaUser; }
    public void setNamaUser(String namaUser) { this.namaUser = namaUser; }

    public int getStokSebelum() { return stokSebelum; }
    public void setStokSebelum(int stokSebelum) { this.stokSebelum = stokSebelum; }

    public int getStokSesudah() { return stokSesudah; }
    public void setStokSesudah(int stokSesudah) { this.stokSesudah = stokSesudah; }

    public int getSelisih() { return selisih; }
    public void setSelisih(int selisih) { this.selisih = selisih; }

    public String getAlasan() { return alasan; }
    public void setAlasan(String alasan) { this.alasan = alasan; }

    public String getTanggal() { return tanggal; }
    public void setTanggal(String tanggal) { this.tanggal = tanggal; }

    /** Contoh: "+5" untuk penambahan, "-3" untuk pengurangan. */
    public String getSelisihBertanda() {
        return (selisih > 0 ? "+" : "") + selisih;
    }

    @Override
    public String toString() {
        return namaBarang + " : " + stokSebelum + " -> " + stokSesudah;
    }
}
