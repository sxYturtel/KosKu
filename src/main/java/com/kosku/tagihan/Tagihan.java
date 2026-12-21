package com.kosku.tagihan;

import com.kosku.laporan.DataTagihan;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Tagihan sewa satu penghuni untuk satu periode (bulan).
 * Implements DataTagihan supaya bisa langsung dipakai LaporanKeuangan dan NotifikasiManager.
 */
public class Tagihan implements DataTagihan {
    public static final double DENDA_PER_HARI = 10_000;
    public static final int MAKS_HARI_DENDA = 30;

    private final String idTagihan;
    private final String idPenghuni;
    private final String namaPenghuni;
    private final String nomorKamar;
    private final String periode;        // format YYYY-MM, contoh 2026-12
    private final double nominalSewa;      // dari Kamar.hitungHargaSewa()
    private final LocalDate jatuhTempo;
    private StatusTagihan status;
    private LocalDate tanggalBayar;      // diisi saat penghuni membayar, denda berhenti dihitung di tanggal ini

    Tagihan(String idTagihan, String idPenghuni, String namaPenghuni, String nomorKamar,
            String periode, double nominalSewa, LocalDate jatuhTempo) {
        this(idTagihan, idPenghuni, namaPenghuni, nomorKamar, periode, nominalSewa, jatuhTempo,
                StatusTagihan.BELUM_BAYAR, null);
    }

    // dipakai saat data dibaca dari file
    Tagihan(String idTagihan, String idPenghuni, String namaPenghuni, String nomorKamar,
            String periode, double nominalSewa, LocalDate jatuhTempo,
            StatusTagihan status, LocalDate tanggalBayar) {
        this.idTagihan = idTagihan;
        this.idPenghuni = idPenghuni;
        this.namaPenghuni = namaPenghuni;
        this.nomorKamar = nomorKamar;
        this.periode = periode;
        this.nominalSewa = nominalSewa;
        this.jatuhTempo = jatuhTempo;
        this.status = status;
        this.tanggalBayar = tanggalBayar;
    }

    // Rp10.000 per hari lewat jatuh tempo, paling banyak 30 hari
    public double hitungDenda() {
        LocalDate patokan = tanggalBayar != null ? tanggalBayar : LocalDate.now();
        long hariTelat = ChronoUnit.DAYS.between(jatuhTempo, patokan);
        if (hariTelat <= 0) {
            return 0;
        }
        return Math.min(hariTelat, MAKS_HARI_DENDA) * DENDA_PER_HARI;
    }

    public double hitungTotal() {
        return nominalSewa + hitungDenda();
    }

    // terlambat = belum dibayar dan sudah lewat jatuh tempo
    public boolean isTerlambat() {
        return status == StatusTagihan.BELUM_BAYAR && LocalDate.now().isAfter(jatuhTempo);
    }

    public StatusTagihan getStatus() { return status; }

    public void setStatus(StatusTagihan status) {
        if (status != null) {
            this.status = status;
        }
    }

    // dipanggil Pembayaran saat pembayaran berhasil diproses
    void catatPembayaran(LocalDate tanggal) {
        this.tanggalBayar = tanggal;
        this.status = StatusTagihan.MENUNGGU_VERIFIKASI;
    }

    // dipanggil TagihanManager saat admin menolak pembayaran
    void batalkanPembayaran() {
        this.tanggalBayar = null;
        this.status = StatusTagihan.BELUM_BAYAR;
    }

    public String getIdTagihan() { return idTagihan; }
    public String getNomorKamar() { return nomorKamar; }
    public String getPeriode() { return periode; }
    public double getNominalSewa() { return nominalSewa; }

    // ----- DataTagihan (dipakai fitur Laporan & Notifikasi) -----

    @Override
    public String getIdPenghuni() { return idPenghuni; }

    @Override
    public String getNamaPenghuni() { return namaPenghuni; }

    @Override
    public double getTotal() { return hitungTotal(); }

    @Override
    public LocalDate getJatuhTempo() { return jatuhTempo; }

    @Override
    public boolean isLunas() { return status == StatusTagihan.LUNAS; }

    // sesuai kontrak DataTagihan: null kalau belum lunas
    @Override
    public LocalDate getTanggalBayar() {
        return isLunas() ? tanggalBayar : null;
    }

    // tanggal bayar apa adanya (termasuk yang masih menunggu verifikasi), untuk disimpan ke file
    LocalDate getTanggalBayarTercatat() { return tanggalBayar; }
}
