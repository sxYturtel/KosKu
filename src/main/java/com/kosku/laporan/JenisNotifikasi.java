package com.kosku.laporan;

/** Jenis notifikasi yang dikirim ke penghuni. */
public enum JenisNotifikasi {
    PENGINGAT_TAGIHAN("Pengingat Tagihan"),
    PENGUMUMAN("Pengumuman");

    private final String label;

    JenisNotifikasi(String label) { this.label = label; }

    public String getLabel() { return label; }
}
