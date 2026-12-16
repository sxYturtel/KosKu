package com.kosku.laporan;

/**
 * Kontrak data kamar yang dibutuhkan LaporanOkupansi.
 * Class Kamar (fitur Brama) cukup implements interface ini saat integrasi.
 */
public interface DataKamar {
    String getNomor();
    String getTipe();        // "Reguler" atau "VIP"
    boolean isTerisi();      // StatusKamar.TERISI
    boolean isPerbaikan();   // StatusKamar.PERBAIKAN
}
