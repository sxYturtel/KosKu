package com.kosku.laporan;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Laporan keuangan per periode.
 * Pemasukan  : tagihan lunas yang tanggal bayarnya jatuh dalam periode.
 * Tunggakan  : tagihan belum lunas yang jatuh temponya dalam periode.
 */
public class LaporanKeuangan extends Laporan {
    private final List<DataTagihan> daftarTagihan;

    public LaporanKeuangan(LocalDate periodeMulai, LocalDate periodeAkhir, List<? extends DataTagihan> daftarTagihan) {
        super("Laporan Keuangan KosKu", periodeMulai, periodeAkhir);
        this.daftarTagihan = new ArrayList<>(daftarTagihan);
    }

    private List<DataTagihan> pemasukanList() {
        return daftarTagihan.stream()
                .filter(t -> t.isLunas() && dalamPeriode(t.getTanggalBayar()))
                .toList();
    }

    private List<DataTagihan> tunggakanList() {
        return daftarTagihan.stream()
                .filter(t -> !t.isLunas() && dalamPeriode(t.getJatuhTempo()))
                .toList();
    }

    public long hitungTotalPemasukan() {
        return pemasukanList().stream().mapToLong(DataTagihan::getTotal).sum();
    }

    public long hitungTotalTunggakan() {
        return tunggakanList().stream().mapToLong(DataTagihan::getTotal).sum();
    }

    @Override
    public String generate() {
        List<DataTagihan> masuk = pemasukanList();
        List<DataTagihan> tunggak = tunggakanList();
        StringBuilder sb = new StringBuilder(kepalaLaporan());

        sb.append("\nA. PEMASUKAN (tagihan lunas)\n");
        if (masuk.isEmpty()) {
            sb.append("   Tidak ada pemasukan pada periode ini.\n");
        }
        int no = 1;
        for (DataTagihan t : masuk) {
            sb.append(String.format("%3d. %-22s %s  %s%n", no++, t.getNamaPenghuni(),
                    FORMAT_TANGGAL.format(t.getTanggalBayar()), rupiah(t.getTotal())));
        }
        sb.append("   Total pemasukan : ").append(rupiah(hitungTotalPemasukan())).append("\n");

        sb.append("\nB. TUNGGAKAN (belum lunas)\n");
        if (tunggak.isEmpty()) {
            sb.append("   Tidak ada tunggakan pada periode ini.\n");
        }
        no = 1;
        for (DataTagihan t : tunggak) {
            sb.append(String.format("%3d. %-22s jatuh tempo %s  %s%n", no++, t.getNamaPenghuni(),
                    FORMAT_TANGGAL.format(t.getJatuhTempo()), rupiah(t.getTotal())));
        }
        sb.append("   Total tunggakan : ").append(rupiah(hitungTotalTunggakan())).append("\n");

        sb.append("\nRINGKASAN\n");
        sb.append("   Pemasukan : ").append(rupiah(hitungTotalPemasukan())).append("\n");
        sb.append("   Tunggakan : ").append(rupiah(hitungTotalTunggakan())).append("\n");
        return sb.toString();
    }

    @Override
    public String getJenis() {
        return "Keuangan";
    }
}
