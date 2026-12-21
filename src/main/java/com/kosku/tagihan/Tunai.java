package com.kosku.tagihan;

public class Tunai implements PaymentMethod {
    private final long uangDiterima;
    private long kembalian;

    public Tunai(long uangDiterima) {
        this.uangDiterima = uangDiterima;
    }

    @Override
    public boolean proses(long jumlah) {
        if (uangDiterima < jumlah) {
            return false;
        }
        kembalian = uangDiterima - jumlah;
        return true;
    }

    @Override
    public String getNamaMetode() { return "Tunai"; }

    // bayar langsung ke pengelola, tanpa biaya admin
    @Override
    public long hitungBiayaAdmin(long jumlah) {
        return 0;
    }

    public long getKembalian() { return kembalian; }

    @Override
    public String getDetail() {
        return "Diterima Rp" + uangDiterima + " kembalian Rp" + kembalian;
    }
}
