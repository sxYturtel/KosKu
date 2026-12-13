package com.kosku.tagihan;

public class EWallet implements PaymentMethod {
    private final String provider;
    private final String noHp;

    public EWallet(String provider, String noHp) {
        this.provider = provider;
        this.noHp = noHp;
    }

    // simulasi: hanya memeriksa format data, tidak terhubung ke layanan e-wallet
    @Override
    public boolean proses(long jumlah) {
        return provider != null && !provider.isBlank()
                && noHp != null && noHp.matches("08\\d{8,11}");
    }

    @Override
    public String getNama() { return "E-Wallet"; }

    @Override
    public String getDetail() {
        return provider + " " + noHp;
    }
}
