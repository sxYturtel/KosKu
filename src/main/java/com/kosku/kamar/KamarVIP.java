package com.kosku.kamar;

public class KamarVIP extends Kamar {
    private boolean adaAC;
    private boolean kamarMandiDalam;
    private double biayaFasilitas;

    public KamarVIP(String nomorKamar, int lantai, double hargaDasar, StatusKamar status,
                    boolean adaAC, boolean kamarMandiDalam, double biayaFasilitas) {
        super(nomorKamar, lantai, hargaDasar, status);
        this.adaAC = adaAC;
        this.kamarMandiDalam = kamarMandiDalam;
        this.biayaFasilitas = biayaFasilitas;
    }

    public boolean isAdaAC() { return adaAC; }
    public boolean isKamarMandiDalam() { return kamarMandiDalam; }
    public double getBiayaFasilitas() { return biayaFasilitas; }

    @Override
    public double hitungHargaSewa() {
        return getHargaDasar() + biayaFasilitas;
    }

    @Override
    public String getFasilitas() {
        StringBuilder sb = new StringBuilder("Kasur Springbed, Lemari, Meja, Wi-Fi");
        if (adaAC) sb.append(", AC");
        if (kamarMandiDalam) sb.append(", Kamar Mandi Dalam");
        return sb.toString();
    }

    @Override
    public String getTipeKamar() {
        return "VIP";
    }
}
