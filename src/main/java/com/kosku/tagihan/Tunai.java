package com.kosku.tagihan;

public class Tunai implements PaymentMethod {
    private final double uangDiterima;
    private double kembalian;

    public Tunai(double uangDiterima) {
        this.uangDiterima = uangDiterima;
    }

    @Override
    public boolean proses(double jumlah) {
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
    public double hitungBiayaAdmin(double jumlah) {
        return 0;
    }

    public double getKembalian() { return kembalian; }

    @Override
    public String getDetail() {
        return "Diterima " + Pembayaran.rupiah(uangDiterima) + " kembalian " + Pembayaran.rupiah(kembalian);
    }
}
