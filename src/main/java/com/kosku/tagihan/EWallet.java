package com.kosku.tagihan;

public class EWallet implements PaymentMethod {
    public static final double PERSEN_BIAYA = 0.01;
    public static final long BIAYA_MINIMUM = 1_000;

    private final String provider;
    private final String noAkun;

    public EWallet(String provider, String noAkun) {
        this.provider = provider;
        this.noAkun = noAkun;
    }

    // simulasi: hanya memeriksa format data, tidak terhubung ke layanan e-wallet
    @Override
    public boolean proses(long jumlah) {
        return provider != null && !provider.isBlank()
                && noAkun != null && noAkun.matches("08\\d{8,11}");
    }

    @Override
    public String getNamaMetode() { return "E-Wallet"; }

    // 1% dari jumlah, paling sedikit Rp1.000
    @Override
    public long hitungBiayaAdmin(long jumlah) {
        return Math.max(BIAYA_MINIMUM, Math.round(jumlah * PERSEN_BIAYA));
    }

    public String getProvider() { return provider; }
    public String getNoAkun() { return noAkun; }

    @Override
    public String getDetail() {
        return provider + " " + noAkun;
    }
}
