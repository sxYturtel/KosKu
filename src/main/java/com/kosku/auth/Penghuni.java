package com.kosku.auth;

import java.time.LocalDate;
import java.util.List;

public class Penghuni extends User {
    private LocalDate tanggalMasuk;
    private LocalDate tanggalKeluar;
    private boolean statusAktif;

    // dipakai saat admin mendaftarkan penghuni baru
    public Penghuni(String idUser, String nama, String username, String password, String noHp) {
        super(idUser, nama, username, password, noHp);
        this.tanggalMasuk = LocalDate.now();
        this.tanggalKeluar = null;
        this.statusAktif = true;
    }

    // dipakai saat data dibaca dari file
    Penghuni(String idUser, String nama, String username, String password, String noHp,
             LocalDate tanggalMasuk, LocalDate tanggalKeluar, boolean statusAktif) {
        super(idUser, nama, username, password, noHp);
        this.tanggalMasuk = tanggalMasuk;
        this.tanggalKeluar = tanggalKeluar;
        this.statusAktif = statusAktif;
    }

    public LocalDate getTanggalMasuk() { return tanggalMasuk; }
    public LocalDate getTanggalKeluar() { return tanggalKeluar; }

    public void checkOut() {
        this.tanggalKeluar = LocalDate.now();
        this.statusAktif = false;
    }

    public boolean isAktif() {
        return statusAktif;
    }

    @Override
    public String getRole() {
        return "PENGHUNI";
    }

    @Override
    public List<String> tampilkanMenu() {
        return List.of("Beranda", "Tagihan Saya", "Riwayat Pembayaran",
                "Ajukan Tiket", "Notifikasi", "Ubah Password", "Logout");
    }

    @Override
    String toCsv() {
        return dasarCsv() + "," + tanggalMasuk + ","
                + (tanggalKeluar == null ? "" : tanggalKeluar) + "," + statusAktif;
    }
}
