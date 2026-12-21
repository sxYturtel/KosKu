package com.kosku.tagihan;

public class TransferBank implements PaymentMethod {
    public static final double BIAYA_TRANSFER = 2_500;

    private final String namaBank;
    private final String noRekening;
    private final String noReferensi;

    public TransferBank(String namaBank, String noRekening, String noReferensi) {
        this.namaBank = namaBank;
        this.noRekening = noRekening;
        this.noReferensi = noReferensi;
    }

    // simulasi: hanya memeriksa kelengkapan data, tidak terhubung ke bank
    @Override
    public boolean proses(double jumlah) {
        return terisi(namaBank) && terisi(noRekening) && terisi(noReferensi);
    }

    private static boolean terisi(String s) {
        return s != null && !s.isBlank();
    }

    @Override
    public String getNamaMetode() { return "Transfer Bank"; }

    // biaya transfer antarbank, tetap berapa pun nominalnya
    @Override
    public double hitungBiayaAdmin(double jumlah) {
        return BIAYA_TRANSFER;
    }

    public String getNamaBank() { return namaBank; }
    public String getNoRekening() { return noRekening; }

    @Override
    public String getDetail() {
        return namaBank + " " + noRekening + " ref " + noReferensi;
    }
}
