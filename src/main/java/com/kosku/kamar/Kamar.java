package com.kosku.kamar;

import com.kosku.auth.Penghuni;
import com.kosku.laporan.DataKamar;

// implements DataKamar supaya bisa langsung dipakai LaporanOkupansi
public abstract class Kamar implements DataKamar {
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

    // ----- DataKamar (dipakai fitur Laporan) -----

    @Override
    public String getNomor() { return nomorKamar; }

    @Override
    public String getTipe() { return "VIP".equals(getTipeKamar()) ? "VIP" : "Reguler"; }

    @Override
    public boolean isTerisi() { return status == StatusKamar.TERISI; }

    @Override
    public boolean isPerbaikan() { return status == StatusKamar.PERBAIKAN; }

    public abstract double hitungHargaSewa();
    public abstract String getFasilitas();
    public abstract String getTipeKamar();
}
