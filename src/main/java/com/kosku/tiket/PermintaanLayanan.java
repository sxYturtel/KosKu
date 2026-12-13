package com.kosku.tiket;

import com.kosku.auth.Penghuni;

import java.time.LocalDate;
import java.util.Locale;

public class PermintaanLayanan extends Tiket {
    private String jenisLayanan; // misalnya kebersihan atau laundry
    private double biaya;
    private LocalDate jadwal;

    public PermintaanLayanan(String idTiket, Penghuni pengaju, String deskripsi,
                             String jenisLayanan, double biaya, LocalDate jadwal) {
        super(idTiket, pengaju, deskripsi);
        this.jenisLayanan = validasiJenis(jenisLayanan);
        this.biaya = validasiBiaya(biaya);
        this.jadwal = validasiJadwal(jadwal);
    }

    // dipakai saat data dibaca dari file
    PermintaanLayanan(String idTiket, Penghuni pengaju, String deskripsi,
                      LocalDate tanggalBuat, StatusTiket status,
                      String jenisLayanan, double biaya, LocalDate jadwal) {
        super(idTiket, pengaju, deskripsi, tanggalBuat, status);
        this.jenisLayanan = validasiJenis(jenisLayanan);
        this.biaya = validasiBiaya(biaya);
        this.jadwal = validasiJadwal(jadwal);
    }

    public String getJenisLayanan() { return jenisLayanan; }
    public double getBiaya() { return biaya; }
    public LocalDate getJadwal() { return jadwal; }

    @Override
    public String prosesTiket() {
        if (!mulaiProses()) {
            return pesanTidakBisaDiproses();
        }
        String infoBiaya = biaya == 0
                ? "tanpa biaya"
                : String.format(Locale.US, "biaya Rp%,.0f", biaya);
        return "Permintaan layanan " + jenisLayanan + " (" + idTiket + ") disetujui, dijadwalkan "
                + jadwal + ", " + infoBiaya;
    }

    @Override
    public String getJenis() {
        return "Permintaan Layanan";
    }

    @Override
    public String getDetail() {
        return super.getDetail() + " | Layanan: " + jenisLayanan
                + " | Biaya: " + String.format(Locale.US, "%,.0f", biaya)
                + " | Jadwal: " + jadwal;
    }

    @Override
    String toCsv() {
        return dasarCsv("LAYANAN") + "," + enkode(jenisLayanan) + "," + biaya + "," + jadwal;
    }

    private static String validasiJenis(String jenis) {
        if (jenis == null || jenis.isBlank()) {
            throw new IllegalArgumentException("Jenis layanan tidak boleh kosong");
        }
        return jenis.trim();
    }

    private static double validasiBiaya(double biaya) {
        if (biaya < 0) {
            throw new IllegalArgumentException("Biaya layanan tidak boleh negatif");
        }
        return biaya;
    }

    private static LocalDate validasiJadwal(LocalDate jadwal) {
        if (jadwal == null) {
            throw new IllegalArgumentException("Jadwal layanan tidak boleh kosong");
        }
        return jadwal;
    }
}
