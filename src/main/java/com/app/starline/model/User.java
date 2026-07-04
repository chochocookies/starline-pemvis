package com.app.starline.model;

/**
 * Model POJO untuk tabel `users`.
 * Dipakai sebagai representasi data user yang sedang login (opsional —
 * UserDAO saat ini mengembalikan Object[] langsung untuk query ringan).
 */
public class User {

    private int id;
    private String username;
    private String password; // hash SHA-256, jangan simpan plain text
    private String namaLengkap;
    private String email;
    private String role; // ADMIN, KASIR, STAFF_GUDANG, SUPERVISOR
    private boolean aktif;

    public User() {
    }

    public User(int id, String username, String namaLengkap, String role) {
        this.id = id;
        this.username = username;
        this.namaLengkap = namaLengkap;
        this.role = role;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getNamaLengkap() { return namaLengkap; }
    public void setNamaLengkap(String namaLengkap) { this.namaLengkap = namaLengkap; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public boolean isAktif() { return aktif; }
    public void setAktif(boolean aktif) { this.aktif = aktif; }

    @Override
    public String toString() {
        return "User{id=" + id + ", username='" + username + "', namaLengkap='" + namaLengkap
                + "', role='" + role + "'}";
    }
}
