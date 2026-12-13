package com.kosku.tiket;

import com.kosku.auth.Penghuni;

import java.time.LocalDate;

public class KomplainKerusakan extends Tiket {
    public static final int TINGKAT_MIN = 1;
    public static final int TINGKAT_MAKS = 5;

    private String lokasi;
    private int tingkatKerusakan; // 1 (ringan) sampai 5 (parah)

    public KomplainKerusakan(String idTiket, Penghuni pengaju, String deskripsi,
                             String lokasi, int tingkatKerusakan) {
        super(idTiket, pengaju, deskripsi);
        this.lokasi = validasiLokasi(lokasi);
        this.tingkatKerusakan = validasiTingkat(tingkatKerusakan);
    }

    // dipakai saat data dibaca dari file
    KomplainKerusakan(String idTiket, Penghuni pengaju, String deskripsi,
                      LocalDate tanggalBuat, StatusTiket status,
                      String lokasi, int tingkatKerusakan) {
        super(idTiket, pengaju, deskripsi, tanggalBuat, status);
        this.lokasi = validasiLokasi(lokasi);
        this.tingkatKerusakan = validasiTingkat(tingkatKerusakan);
    }

    public String getLokasi() { return lokasi; }
    public int getTingkatKerusakan() { return tingkatKerusakan; }

    @Override
    public String prosesTiket() {
        if (!mulaiProses()) {
            return pesanTidakBisaDiproses();
        }
        String penanganan;
        if (tingkatKerusakan >= 4) {
            penanganan = "Prioritas TINGGI, teknisi datang maksimal 1x24 jam";
        } else if (tingkatKerusakan >= 2) {
            penanganan = "Prioritas SEDANG, perbaikan maksimal 3 hari";
        } else {
            penanganan = "Prioritas RENDAH, perbaikan dijadwalkan maksimal 7 hari";
        }
        return "Komplain " + idTiket + " di " + lokasi + " sedang diproses. " + penanganan;
    }

    @Override
    public String getJenis() {
        return "Komplain Kerusakan";
    }

    @Override
    public String getDetail() {
        return super.getDetail() + " | Lokasi: " + lokasi + " | Tingkat kerusakan: " + tingkatKerusakan;
    }

    @Override
    String toCsv() {
        return dasarCsv("KOMPLAIN") + "," + enkode(lokasi) + "," + tingkatKerusakan;
    }

    private static String validasiLokasi(String lokasi) {
        if (lokasi == null || lokasi.isBlank()) {
            throw new IllegalArgumentException("Lokasi kerusakan tidak boleh kosong");
        }
        return lokasi.trim();
    }

    private static int validasiTingkat(int tingkat) {
        if (tingkat < TINGKAT_MIN || tingkat > TINGKAT_MAKS) {
            throw new IllegalArgumentException("Tingkat kerusakan harus " + TINGKAT_MIN
                    + " sampai " + TINGKAT_MAKS);
        }
        return tingkat;
    }
}
