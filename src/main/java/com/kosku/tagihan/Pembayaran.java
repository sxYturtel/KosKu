package com.kosku.tagihan;

import java.time.LocalDate;

public class Pembayaran {
    private final String idPembayaran;
    private final Tagihan tagihan;
    private final LocalDate tanggalBayar;
    private final String metode;
    private final String detail;

    Pembayaran(String idPembayaran, Tagihan tagihan, LocalDate tanggalBayar,
               String metode, String detail) {
        this.idPembayaran = idPembayaran;
        this.tagihan = tagihan;
        this.tanggalBayar = tanggalBayar;
        this.metode = metode;
        this.detail = detail;
    }

    public String getIdPembayaran() { return idPembayaran; }
    public Tagihan getTagihan() { return tagihan; }
    public LocalDate getTanggalBayar() { return tanggalBayar; }
    public String getMetode() { return metode; }
    public String getDetail() { return detail; }
    public long getJumlah() { return tagihan.getJumlah(); }
}
