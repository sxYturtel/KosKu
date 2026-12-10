package com.kosku.auth;

import java.util.List;

public class Admin extends User {
    private String kodeAdmin;

    public Admin(String idUser, String nama, String username, String password,
                 String noHp, String kodeAdmin) {
        super(idUser, nama, username, password, noHp);
        this.kodeAdmin = kodeAdmin;
    }

    public String getKodeAdmin() { return kodeAdmin; }

    @Override
    public String getRole() {
        return "ADMIN";
    }

    @Override
    public List<String> tampilkanMenu() {
        return List.of("Beranda", "Data Penghuni", "Data Kamar", "Tagihan",
                "Tiket", "Laporan", "Pengumuman", "Ubah Password", "Logout");
    }

    @Override
    String toCsv() {
        return dasarCsv() + "," + kodeAdmin;
    }
}
