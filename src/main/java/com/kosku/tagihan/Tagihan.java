package com.kosku.tagihan;

import java.time.LocalDate;
import java.time.YearMonth;

public class Tagihan {
    private final String idTagihan;
    private final String idPenghuni;
    private final YearMonth periode;
    private final long jumlah; // dalam rupiah
    private final LocalDate jatuhTempo;
    private boolean lunas;

    Tagihan(String idTagihan, String idPenghuni, YearMonth periode,
            long jumlah, LocalDate jatuhTempo) {
        this.idTagihan = idTagihan;
        this.idPenghuni = idPenghuni;
        this.periode = periode;
        this.jumlah = jumlah;
        this.jatuhTempo = jatuhTempo;
    }

    // status dihitung saat diminta, jadi TERLAMBAT selalu sesuai tanggal hari ini
    public StatusTagihan getStatus() {
        if (lunas) {
            return StatusTagihan.LUNAS;
        }
        return LocalDate.now().isAfter(jatuhTempo)
                ? StatusTagihan.TERLAMBAT : StatusTagihan.BELUM_BAYAR;
    }

    void tandaiLunas() { lunas = true; }

    public String getIdTagihan() { return idTagihan; }
    public String getIdPenghuni() { return idPenghuni; }
    public YearMonth getPeriode() { return periode; }
    public long getJumlah() { return jumlah; }
    public LocalDate getJatuhTempo() { return jatuhTempo; }
}
