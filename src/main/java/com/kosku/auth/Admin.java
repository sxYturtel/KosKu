package com.kosku.auth;

import com.kosku.tagihan.Pembayaran;
import com.kosku.tagihan.StatusTagihan;
import com.kosku.tiket.StatusTiket;
import com.kosku.tiket.Tiket;
import java.util.List;

public class Admin extends User {
    private String kodeAdmin;

    public Admin(String idUser, String nama, String username, String password,
                 String noHp, String kodeAdmin) {
        super(idUser, nama, username, password, noHp);
        this.kodeAdmin = kodeAdmin;
    }

    public String getKodeAdmin() { return kodeAdmin; }

    @Override
    public String getRole() {
        return "ADMIN";
    }

    @Override
    public List<String> tampilkanMenu() {
        return List.of("Beranda", "Data Penghuni", "Data Kamar", "Tagihan",
                "Tiket", "Laporan", "Pengumuman", "Ubah Password", "Logout");
    }

    // menyetujui pembayaran yang sudah dikirim penghuni; disimpan ke file oleh TagihanManager
    public void verifikasiPembayaran(Pembayaran p) {
        if (p != null && p.getTagihan().getStatus() == StatusTagihan.MENUNGGU_VERIFIKASI) {
            p.getTagihan().setStatus(StatusTagihan.LUNAS);
        }
    }

    // menandai tiket selesai; tiket yang masih DIAJUKAN diproses dulu. Disimpan lewat TiketManager.simpan()
    public void tutupTiket(Tiket t) {
        if (t == null) {
            return;
        }
        if (t.getStatus() == StatusTiket.DIAJUKAN) {
            t.updateStatus(StatusTiket.DIPROSES);
        }
        if (t.getStatus() == StatusTiket.DIPROSES) {
            t.updateStatus(StatusTiket.SELESAI);
        }
    }

    @Override
    String toCsv() {
        return dasarCsv() + "," + kodeAdmin;
    }
}
