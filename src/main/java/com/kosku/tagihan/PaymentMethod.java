package com.kosku.tagihan;

/**
 * Metode pembayaran. Tunai, TransferBank, dan EWallet mengimplementasikan interface ini,
 * jadi TagihanManager cukup memanggil method yang sama tanpa tahu metode aslinya (polymorphism).
 * Semua nominal dalam rupiah.
 */
public interface PaymentMethod {
    // return false kalau data pembayaran tidak valid atau uang kurang
    boolean proses(double jumlah);

    String getNamaMetode();

    // biaya tambahan yang dibebankan ke penghuni, berbeda tiap metode
    double hitungBiayaAdmin(double jumlah);

    // keterangan yang disimpan di riwayat pembayaran dan struk
    String getDetail();
}
