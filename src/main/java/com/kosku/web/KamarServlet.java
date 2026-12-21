package com.kosku.web;

import com.kosku.auth.Penghuni;
import com.kosku.kamar.Kamar;
import com.kosku.kamar.KamarManager;
import com.kosku.kamar.KamarReguler;
import com.kosku.kamar.KamarVIP;
import com.kosku.kamar.StatusKamar;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

// Fitur 2 (Brama): daftar kamar + filter, tambah/hapus, penempatan penghuni, check-out, ubah status.
@WebServlet("/kamar")
public class KamarServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (wajibAdmin(req, resp) == null) {
            return;
        }
        KamarManager km = kamarManager();
        String tipe = teks(req, "tipe");
        String status = teks(req, "status");
        List<Kamar> daftar = km.filterByTipe(tipe).stream()
                .filter(k -> status.isEmpty() || k.getStatus().name().equals(status))
                .toList();

        // penghuni aktif yang belum punya kamar, untuk form penempatan
        List<Penghuni> tanpaKamar = userManager().getSemuaPenghuni().stream()
                .filter(p -> p.isAktif() && km.cariKamarPenghuni(p.getIdUser()) == null)
                .toList();

        req.setAttribute("daftar", daftar);
        req.setAttribute("kamarKosong", km.cariKamarKosong());
        req.setAttribute("tanpaKamar", tanpaKamar);
        req.setAttribute("semuaStatus", StatusKamar.values());
        req.setAttribute("filterTipe", tipe);
        req.setAttribute("filterStatus", status);
        tampilkan(req, resp, "Data Kamar", "kamar.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if (wajibAdmin(req, resp) == null) {
            return;
        }
        try {
            switch (teks(req, "aksi")) {
                case "tambah" -> tambah(req);
                case "hapus" -> hapus(req);
                case "assign" -> assign(req);
                case "checkout" -> checkOut(req);
                case "status" -> ubahStatus(req);
                default -> error(req, "Aksi tidak dikenal");
            }
        } catch (IllegalArgumentException e) {
            error(req, e.getMessage());
        }
        arahkan(req, resp, "/kamar");
    }

    private void tambah(HttpServletRequest req) {
        String nomor = wajibIsi(req, "nomor", "Nomor kamar");
        int lantai = (int) angka(req, "lantai", "Lantai");
        long harga = angka(req, "harga", "Harga dasar");
        if (harga <= 0) {
            throw new IllegalArgumentException("Harga dasar harus lebih dari 0");
        }
        if (kamarManager().cariByNomor(nomor) != null) {
            throw new IllegalArgumentException("Kamar " + nomor + " sudah ada");
        }
        Kamar k;
        if ("VIP".equals(teks(req, "tipe"))) {
            long biaya = teks(req, "biayaFasilitas").isEmpty() ? 0 : angka(req, "biayaFasilitas", "Biaya fasilitas");
            k = new KamarVIP(nomor, lantai, harga, StatusKamar.TERSEDIA,
                    req.getParameter("ac") != null, req.getParameter("kmDalam") != null, biaya);
        } else {
            k = new KamarReguler(nomor, lantai, harga, StatusKamar.TERSEDIA, req.getParameter("kipas") != null);
        }
        kamarManager().tambahKamar(k);
        pesan(req, "Kamar " + nomor + " (" + k.getTipe() + ") ditambahkan");
    }

    private void hapus(HttpServletRequest req) {
        String nomor = teks(req, "nomor");
        if (kamarManager().hapusKamar(nomor)) {
            pesan(req, "Kamar " + nomor + " dihapus");
        } else {
            error(req, "Kamar " + nomor + " tidak bisa dihapus (masih terisi atau tidak ditemukan)");
        }
    }

    private void assign(HttpServletRequest req) {
        Kamar k = kamarManager().cariByNomor(teks(req, "nomor"));
        Penghuni p = userManager().getSemuaPenghuni().stream()
                .filter(x -> x.getIdUser().equals(teks(req, "idPenghuni"))).findFirst().orElse(null);
        if (k == null || p == null) {
            throw new IllegalArgumentException("Pilih kamar dan penghuni");
        }
        if (kamarManager().assignPenghuni(k, p)) {
            pesan(req, p.getNama() + " ditempatkan di kamar " + k.getNomorKamar());
        } else {
            error(req, "Penempatan gagal: kamar tidak tersedia atau penghuni sudah punya kamar");
        }
    }

    private void checkOut(HttpServletRequest req) {
        Kamar k = kamarManager().cariByNomor(teks(req, "nomor"));
        if (k == null || k.getPenghuni() == null) {
            throw new IllegalArgumentException("Kamar tidak ditemukan atau sedang kosong");
        }
        String nama = k.getPenghuni().getNama();
        kamarManager().checkOut(k);
        pesan(req, nama + " sudah check-out dari kamar " + k.getNomorKamar());
    }

    private void ubahStatus(HttpServletRequest req) {
        String nomor = teks(req, "nomor");
        StatusKamar baru;
        try {
            baru = StatusKamar.valueOf(teks(req, "status"));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Status tidak dikenal");
        }
        if (kamarManager().ubahStatus(nomor, baru)) {
            pesan(req, "Status kamar " + nomor + " jadi " + baru);
        } else {
            error(req, "Status kamar " + nomor + " tidak bisa diubah ke " + baru
                    + " (kamar terisi harus check-out dulu, status TERISI hanya lewat penempatan)");
        }
    }
}
