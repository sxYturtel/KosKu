package com.kosku.tagihan;

// Alur: BELUM_BAYAR -> (penghuni bayar) -> MENUNGGU_VERIFIKASI -> (admin verifikasi) -> LUNAS
// Kalau admin menolak pembayaran, status kembali ke BELUM_BAYAR.
public enum StatusTagihan {
    BELUM_BAYAR("Belum Bayar"),
    MENUNGGU_VERIFIKASI("Menunggu Verifikasi"),
    LUNAS("Lunas");

    private final String label;

    StatusTagihan(String label) {
        this.label = label;
    }

    // teks yang ditampilkan di halaman web
    public String getLabel() {
        return label;
    }
}
