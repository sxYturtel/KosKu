package com.kosku.kamar;

public class KamarReguler extends Kamar {
    private boolean kipasAngin;

    public KamarReguler(String nomorKamar, int lantai, double hargaDasar, StatusKamar status, boolean kipasAngin) {
        super(nomorKamar, lantai, hargaDasar, status);
        this.kipasAngin = kipasAngin;
    }

    public boolean isKipasAngin() {
        return kipasAngin;
    }

    @Override
    public double hitungHargaSewa() {
        return getHargaDasar();
    }

    @Override
    public String getFasilitas() {
        return kipasAngin
                ? "Kasur, Lemari, Meja Belajar, Kipas Angin"
                : "Kasur, Lemari, Meja Belajar";
    }

    @Override
    public String getTipeKamar() {
        return "REGULER";
    }
}
