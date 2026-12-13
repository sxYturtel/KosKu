package com.kosku.tiket;

public enum StatusTiket {
    DIAJUKAN("Diajukan"),
    DIPROSES("Diproses"),
    SELESAI("Selesai"),
    DITOLAK("Ditolak");

    private final String label;

    StatusTiket(String label) {
        this.label = label;
    }

    // teks yang ditampilkan di halaman web
    public String getLabel() {
        return label;
    }

    // alur status: Diajukan -> Diproses -> Selesai, dan Ditolak bisa dari Diajukan/Diproses.
    // Selesai dan Ditolak adalah status akhir.
    public boolean bolehBerubahKe(StatusTiket baru) {
        if (baru == null) return false;
        switch (this) {
            case DIAJUKAN:
                return baru == DIPROSES || baru == DITOLAK;
            case DIPROSES:
                return baru == SELESAI || baru == DITOLAK;
            default:
                return false;
        }
    }
}
