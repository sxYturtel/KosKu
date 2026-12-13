package com.kosku.tagihan;

public class TransferBank implements PaymentMethod {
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
    public boolean proses(long jumlah) {
        return terisi(namaBank) && terisi(noRekening) && terisi(noReferensi);
    }

    private static boolean terisi(String s) {
        return s != null && !s.isBlank();
    }

    @Override
    public String getNama() { return "Transfer Bank"; }

    @Override
    public String getDetail() {
        return namaBank + " " + noRekening + " ref " + noReferensi;
    }
}
