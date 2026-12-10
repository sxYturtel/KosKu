package com.kosku.tagihan;

public interface PaymentMethod {
    String getNama();

    // keterangan yang disimpan di riwayat pembayaran
    String getDetail();

    // return false kalau data pembayaran tidak valid atau uang kurang
    boolean proses(long jumlah);
}
