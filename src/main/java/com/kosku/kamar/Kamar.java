package com.kosku.kamar;

import com.kosku.auth.Penghuni;

public abstract class Kamar {
    private String nomorKamar;
    private int lantai;
    private double hargaDasar;
    private StatusKamar status;
    private Penghuni penghuni;

    public Kamar(String nomorKamar, int lantai, double hargaDasar, StatusKamar status) {
        this.nomorKamar = nomorKamar;
        this.lantai = lantai;
        this.hargaDasar = hargaDasar;
        this.status = status != null ? status : StatusKamar.TERSEDIA;
        this.penghuni = null;
    }

    public String getNomorKamar() { return nomorKamar; }
    public int getLantai() { return lantai; }
    public double getHargaDasar() { return hargaDasar; }
    public StatusKamar getStatus() { return status; }
    public void setStatus(StatusKamar s) { this.status = s; }

    public Penghuni getPenghuni() { return penghuni; }
    public void setPenghuni(Penghuni penghuni) { this.penghuni = penghuni; }

    public boolean isTersedia() {
        return this.status == StatusKamar.TERSEDIA && this.penghuni == null;
    }

    public abstract double hitungHargaSewa();
    public abstract String getFasilitas();
    public abstract String getTipeKamar();
}
