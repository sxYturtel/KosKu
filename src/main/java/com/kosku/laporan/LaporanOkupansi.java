package com.kosku.laporan;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Laporan okupansi (hunian) kamar. Persentase hunian dihitung dari kamar terisi
 * terhadap kamar yang dapat disewa (kamar dalam perbaikan tidak dihitung).
 * Kondisi kamar diambil sesuai saat laporan dibuat.
 */
public class LaporanOkupansi extends Laporan {
    private final List<DataKamar> daftarKamar;

    public LaporanOkupansi(LocalDate periodeMulai, LocalDate periodeAkhir, List<? extends DataKamar> daftarKamar) {
        super("Laporan Okupansi KosKu", periodeMulai, periodeAkhir);
        this.daftarKamar = new ArrayList<>(daftarKamar);
    }

    public int hitungTotalKamar() { return daftarKamar.size(); }

    public int hitungKamarTerisi() {
        return (int) daftarKamar.stream().filter(DataKamar::isTerisi).count();
    }

    public int hitungKamarPerbaikan() {
        return (int) daftarKamar.stream().filter(DataKamar::isPerbaikan).count();
    }

    public int hitungKamarKosong() {
        return hitungTotalKamar() - hitungKamarTerisi() - hitungKamarPerbaikan();
    }

    public double hitungPersentaseHunian() {
        int dapatDisewa = hitungTotalKamar() - hitungKamarPerbaikan();
        return dapatDisewa == 0 ? 0.0 : hitungKamarTerisi() * 100.0 / dapatDisewa;
    }

    private String barisTipe(String tipe) {
        long total = daftarKamar.stream().filter(k -> k.getTipe().equalsIgnoreCase(tipe)).count();
        long terisi = daftarKamar.stream()
                .filter(k -> k.getTipe().equalsIgnoreCase(tipe) && k.isTerisi()).count();
        return String.format("   %-8s : %d kamar, %d terisi%n", tipe, total, terisi);
    }

    @Override
    public String generate() {
        StringBuilder sb = new StringBuilder(kepalaLaporan());
        sb.append("\nRINGKASAN KAMAR\n");
        sb.append("   Total kamar      : ").append(hitungTotalKamar()).append("\n");
        sb.append("   Terisi           : ").append(hitungKamarTerisi()).append("\n");
        sb.append("   Kosong           : ").append(hitungKamarKosong()).append("\n");
        sb.append("   Dalam perbaikan  : ").append(hitungKamarPerbaikan()).append("\n");
        sb.append(String.format("   Persentase hunian: %.1f%%%n", hitungPersentaseHunian()));
        sb.append("\nPER TIPE KAMAR\n");
        sb.append(barisTipe("Reguler")).append(barisTipe("VIP"));
        sb.append("\nDAFTAR KAMAR\n");
        for (DataKamar k : daftarKamar) {
            String status = k.isPerbaikan() ? "Perbaikan" : (k.isTerisi() ? "Terisi" : "Tersedia");
            sb.append(String.format("   %-6s %-8s %s%n", k.getNomor(), k.getTipe(), status));
        }
        return sb.toString();
    }

    @Override
    public String getJenis() {
        return "Okupansi";
    }
}
