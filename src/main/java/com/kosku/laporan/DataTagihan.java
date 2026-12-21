package com.kosku.laporan;

import java.time.LocalDate;

/**
 * Kontrak data tagihan yang dibutuhkan fitur Laporan dan Notifikasi.
 * Class Tagihan (fitur Raissa) cukup implements interface ini saat integrasi,
 * sehingga fitur Bima tidak bergantung langsung pada class Tagihan.
 */
public interface DataTagihan {
    String getIdPenghuni();
    String getNamaPenghuni();
    double getTotal();                 // total tagihan termasuk denda (Rupiah)
    LocalDate getJatuhTempo();
    boolean isLunas();
    LocalDate getTanggalBayar();     // null jika belum lunas
}
