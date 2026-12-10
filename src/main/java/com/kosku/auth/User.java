package com.kosku.auth;

import java.util.List;

public abstract class User {
    private String idUser;
    private String nama;
    private String username;
    private String password;
    private String noHp;

    public User(String idUser, String nama, String username, String password, String noHp) {
        this.idUser = idUser;
        this.nama = nama;
        this.username = username;
        this.password = password;
        this.noHp = noHp;
    }

    public boolean login(String username, String password) {
        return this.username.equals(username) && this.password.equals(password);
    }

    public void logout() {
        // di versi web, session dihapus di controller
    }

    public boolean ubahPassword(String lama, String baru) {
        if (!this.password.equals(lama) || baru == null || baru.isBlank()) {
            return false;
        }
        this.password = baru;
        return true;
    }

    public String getIdUser() { return idUser; }
    public String getNama() { return nama; }
    public String getUsername() { return username; }
    public String getNoHp() { return noHp; }

    // package-private, cuma dipakai UserManager buat simpan ke file
    String getPassword() { return password; }

    public abstract String getRole();

    // versi web: balikin daftar menu, nanti ditampilkan halaman sebagai navigasi
    public abstract List<String> tampilkanMenu();

    abstract String toCsv();

    protected String dasarCsv() {
        return String.join(",", getRole(), idUser, bersih(nama), username, password, bersih(noHp));
    }

    private static String bersih(String s) {
        return s == null ? "" : s.replace(",", " ");
    }
}
