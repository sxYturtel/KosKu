package com.kosku.laporan;

import java.time.LocalDateTime;

/** Satu notifikasi untuk satu penghuni. Atribut private, diakses lewat method public. */
public class Notifikasi {
    private final String id;
    private final String idPenghuni;
    private final JenisNotifikasi jenis;
    private final String judul;
    private final String pesan;
    private final LocalDateTime waktu;
    private boolean sudahDibaca;

    public Notifikasi(String id, String idPenghuni, JenisNotifikasi jenis, String judul, String pesan,
                      LocalDateTime waktu, boolean sudahDibaca) {
        this.id = id;
        this.idPenghuni = idPenghuni;
        this.jenis = jenis;
        this.judul = judul;
        this.pesan = pesan;
        this.waktu = waktu;
        this.sudahDibaca = sudahDibaca;
    }

    public void tandaiDibaca() { this.sudahDibaca = true; }

    public String getId() { return id; }
    public String getIdPenghuni() { return idPenghuni; }
    public JenisNotifikasi getJenis() { return jenis; }
    public String getJudul() { return judul; }
    public String getPesan() { return pesan; }
    public LocalDateTime getWaktu() { return waktu; }
    public boolean isSudahDibaca() { return sudahDibaca; }

    @Override
    public String toString() {
        return (sudahDibaca ? "[dibaca] " : "[BARU]   ") + jenis.getLabel() + " - " + judul;
    }
}
