package com.kosku.auth;

import java.time.LocalDate;
import java.util.List;

public class Penghuni extends User {
    private LocalDate tanggalMasuk;
    private LocalDate tanggalKeluar;
    private int durasiBulan;
    private boolean statusAktif;

    // dipakai saat admin mendaftarkan penghuni baru (default mulai hari ini, 12 bulan)
    public Penghuni(String idUser, String nama, String username, String password, String noHp) {
        this(idUser, nama, username, password, noHp, LocalDate.now(), null, 12, true);
    }

    // dipakai saat admin mendaftarkan penghuni baru dengan tanggal masuk & durasi kontrak khusus
    public Penghuni(String idUser, String nama, String username, String password, String noHp,
                    LocalDate tanggalMasuk, int durasiBulan) {
        this(idUser, nama, username, password, noHp,
                tanggalMasuk != null ? tanggalMasuk : LocalDate.now(),
                null, Math.max(1, durasiBulan), true);
    }

    // dipakai saat data dibaca dari file CSV lama
    Penghuni(String idUser, String nama, String username, String password, String noHp,
             LocalDate tanggalMasuk, LocalDate tanggalKeluar, boolean statusAktif) {
        this(idUser, nama, username, password, noHp, tanggalMasuk, tanggalKeluar, 12, statusAktif);
    }

    // dipakai saat data dibaca dari database MySQL
    Penghuni(String idUser, String nama, String username, String password, String noHp,
             LocalDate tanggalMasuk, LocalDate tanggalKeluar, int durasiBulan, boolean statusAktif) {
        super(idUser, nama, username, password, noHp);
        this.tanggalMasuk = tanggalMasuk != null ? tanggalMasuk : LocalDate.now();
        this.tanggalKeluar = tanggalKeluar;
        this.durasiBulan = Math.max(1, durasiBulan);
        this.statusAktif = statusAktif;
    }

    public LocalDate getTanggalMasuk() { return tanggalMasuk; }
    public LocalDate getTanggalKeluar() { return tanggalKeluar; }
    public int getDurasiBulan() { return durasiBulan; }
    public LocalDate getTanggalBerakhir() { return tanggalMasuk.plusMonths(durasiBulan); }

    public void setDurasiBulan(int durasiBulan) {
        if (durasiBulan >= 1) {
            this.durasiBulan = durasiBulan;
        }
    }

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
