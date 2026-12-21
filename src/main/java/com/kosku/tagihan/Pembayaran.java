package com.kosku.tagihan;

import java.text.NumberFormat;
import java.time.LocalDate;
import java.util.Locale;

public class Pembayaran {
    private final String idPembayaran;
    private final Tagihan tagihan;
    private final LocalDate tanggalBayar;
    private final String metode;
    private final double biayaAdmin;
    private final double totalDibayar;     // total tagihan (sewa + denda) + biaya admin
    private String detail;
    private final PaymentMethod metodeBayar; // null kalau data dibaca dari file

    // pembayaran baru; nominal dihitung dari tagihan dan metode yang dipilih
    Pembayaran(String idPembayaran, Tagihan tagihan, LocalDate tanggalBayar, PaymentMethod metodeBayar) {
        this.idPembayaran = idPembayaran;
        this.tagihan = tagihan;
        this.tanggalBayar = tanggalBayar;
        this.metodeBayar = metodeBayar;
        this.metode = metodeBayar.getNamaMetode();
        double totalTagihan = tagihan.hitungTotal();
        this.biayaAdmin = metodeBayar.hitungBiayaAdmin(totalTagihan);
        this.totalDibayar = totalTagihan + biayaAdmin;
        this.detail = "";
    }

    // dipakai saat data dibaca dari file
    Pembayaran(String idPembayaran, Tagihan tagihan, LocalDate tanggalBayar, String metode,
               String detail, double biayaAdmin, double totalDibayar) {
        this.idPembayaran = idPembayaran;
        this.tagihan = tagihan;
        this.tanggalBayar = tanggalBayar;
        this.metode = metode;
        this.detail = detail;
        this.biayaAdmin = biayaAdmin;
        this.totalDibayar = totalDibayar;
        this.metodeBayar = null;
    }

    // jalankan metode bayar; kalau berhasil tagihan berubah jadi MENUNGGU_VERIFIKASI
    public boolean prosesPembayaran() {
        if (metodeBayar == null || tagihan.getStatus() != StatusTagihan.BELUM_BAYAR) {
            return false;
        }
        if (!metodeBayar.proses(totalDibayar)) {
            return false;
        }
        detail = metodeBayar.getDetail();
        tagihan.catatPembayaran(tanggalBayar);
        return true;
    }

    // isi struk dalam bentuk teks; halaman web menampilkannya di dalam <pre> supaya bisa dicetak
    public String cetakStruk() {
        String garis = "----------------------------------------\n";
        return "            STRUK PEMBAYARAN KOSKU\n" + garis
                + baris("No. Pembayaran", idPembayaran)
                + baris("Tanggal", tanggalBayar.toString())
                + baris("Penghuni", tagihan.getNamaPenghuni())
                + baris("Kamar", tagihan.getNomorKamar())
                + baris("Periode", tagihan.getPeriode())
                + garis
                + baris("Sewa", rupiah(tagihan.getNominalSewa()))
                + baris("Denda", rupiah(tagihan.hitungDenda()))
                + baris("Biaya admin", rupiah(biayaAdmin))
                + baris("TOTAL", rupiah(totalDibayar))
                + garis
                + baris("Metode", metode)
                + baris("Keterangan", detail)
                + baris("Status", tagihan.getStatus().getLabel());
    }

    private static String baris(String label, String nilai) {
        return String.format("%-15s: %s%n", label, nilai);
    }

    static String rupiah(double nilai) {
        return "Rp" + NumberFormat.getInstance(Locale.forLanguageTag("id-ID")).format(nilai);
    }

    public Tagihan getTagihan() { return tagihan; }
    public String getIdPembayaran() { return idPembayaran; }
    public LocalDate getTanggalBayar() { return tanggalBayar; }
    public String getMetode() { return metode; }
    public String getDetail() { return detail; }
    public double getBiayaAdmin() { return biayaAdmin; }
    public double getTotalDibayar() { return totalDibayar; }
}
