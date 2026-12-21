package com.kosku.laporan;

import com.kosku.tagihan.Pembayaran;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Laporan keuangan per periode.
 * Pemasukan  : data Pembayaran yang sudah diverifikasi (tagihannya LUNAS) dengan tanggal bayar dalam periode.
 * Tunggakan  : tagihan belum lunas yang jatuh temponya dalam periode.
 */
public class LaporanKeuangan extends Laporan {
    private final List<Pembayaran> daftarPembayaran;
    private final List<DataTagihan> daftarTagihan;
    private double totalPemasukan;
    private double totalTunggakan;

    public LaporanKeuangan(LocalDate periodeMulai, LocalDate periodeAkhir,
                           List<Pembayaran> daftarPembayaran, List<? extends DataTagihan> daftarTagihan) {
        super("Laporan Keuangan KosKu", periodeMulai, periodeAkhir);
        this.daftarPembayaran = new ArrayList<>(daftarPembayaran);
        this.daftarTagihan = new ArrayList<>(daftarTagihan);
    }

    private List<Pembayaran> pemasukanList() {
        return daftarPembayaran.stream()
                .filter(b -> b.getTagihan().isLunas() && dalamPeriode(b.getTanggalBayar()))
                .toList();
    }

    private List<DataTagihan> tunggakanList() {
        return daftarTagihan.stream()
                .filter(t -> !t.isLunas() && dalamPeriode(t.getJatuhTempo()))
                .toList();
    }

    public double hitungPemasukan() {
        totalPemasukan = pemasukanList().stream().mapToDouble(Pembayaran::getTotalDibayar).sum();
        return totalPemasukan;
    }

    public double hitungTunggakan() {
        totalTunggakan = tunggakanList().stream().mapToDouble(DataTagihan::getTotal).sum();
        return totalTunggakan;
    }

    @Override
    public String generate() {
        List<Pembayaran> masuk = pemasukanList();
        List<DataTagihan> tunggak = tunggakanList();
        hitungPemasukan();
        hitungTunggakan();
        StringBuilder sb = new StringBuilder(kepalaLaporan());

        sb.append("\nA. PEMASUKAN (pembayaran terverifikasi)\n");
        if (masuk.isEmpty()) {
            sb.append("   Tidak ada pemasukan pada periode ini.\n");
        }
        int no = 1;
        for (Pembayaran b : masuk) {
            sb.append(String.format("%3d. %-22s %s  %-13s %s%n", no++, b.getTagihan().getNamaPenghuni(),
                    FORMAT_TANGGAL.format(b.getTanggalBayar()), b.getMetode(), rupiah(b.getTotalDibayar())));
        }
        sb.append("   Total pemasukan : ").append(rupiah(totalPemasukan)).append("\n");

        sb.append("\nB. TUNGGAKAN (belum lunas)\n");
        if (tunggak.isEmpty()) {
            sb.append("   Tidak ada tunggakan pada periode ini.\n");
        }
        no = 1;
        for (DataTagihan t : tunggak) {
            sb.append(String.format("%3d. %-22s jatuh tempo %s  %s%n", no++, t.getNamaPenghuni(),
                    FORMAT_TANGGAL.format(t.getJatuhTempo()), rupiah(t.getTotal())));
        }
        sb.append("   Total tunggakan : ").append(rupiah(totalTunggakan)).append("\n");

        sb.append("\nRINGKASAN\n");
        sb.append("   Pemasukan : ").append(rupiah(totalPemasukan)).append("\n");
        sb.append("   Tunggakan : ").append(rupiah(totalTunggakan)).append("\n");
        return sb.toString();
    }

    @Override
    public String getJenis() {
        return "Keuangan";
    }

    public double getTotalPemasukan() { return totalPemasukan; }
    public double getTotalTunggakan() { return totalTunggakan; }
}
