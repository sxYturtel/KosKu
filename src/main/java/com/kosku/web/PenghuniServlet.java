package com.kosku.web;

import com.kosku.auth.Penghuni;
import com.kosku.kamar.Kamar;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Fitur 1 (Fathul): data penghuni oleh admin, yaitu daftar, cari, tambah, hapus.
@WebServlet("/penghuni")
public class PenghuniServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (wajibAdmin(req, resp) == null) {
            return;
        }
        String q = teks(req, "q");
        List<Penghuni> daftar = q.isEmpty()
                ? userManager().getSemuaPenghuni()
                : userManager().cariPenghuni(q);

        // nomor kamar tiap penghuni, untuk kolom "Kamar"
        Map<String, String> kamarPenghuni = new HashMap<>();
        for (Kamar k : kamarManager().getSemuaKamar()) {
            if (k.getPenghuni() != null) {
                kamarPenghuni.put(k.getPenghuni().getIdUser(), k.getNomorKamar());
            }
        }
        req.setAttribute("daftar", daftar);
        req.setAttribute("q", q);
        req.setAttribute("kamarPenghuni", kamarPenghuni);
        tampilkan(req, resp, "Data Penghuni", "penghuni.jsp");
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
                default -> error(req, "Aksi tidak dikenal");
            }
        } catch (IllegalArgumentException e) {
            error(req, e.getMessage());
        }
        arahkan(req, resp, "/penghuni");
    }

    private void tambah(HttpServletRequest req) {
        String nama = wajibIsi(req, "nama", "Nama");
        String username = wajibIsi(req, "username", "Username");
        String password = wajibIsi(req, "password", "Password");
        String noHp = wajibIsi(req, "noHp", "No. HP");
        if (username.contains(",") || nama.contains(",")) {
            throw new IllegalArgumentException("Nama dan username tidak boleh mengandung koma");
        }
        Penghuni p = new Penghuni(userManager().buatIdPenghuni(), nama, username, password, noHp);
        if (!userManager().registrasiPenghuni(p)) {
            throw new IllegalArgumentException("Username " + username + " sudah dipakai");
        }
        pesan(req, "Penghuni " + nama + " berhasil didaftarkan dengan ID " + p.getIdUser());
    }

    private void hapus(HttpServletRequest req) {
        String id = teks(req, "id");
        if (kamarManager().cariKamarPenghuni(id) != null) {
            throw new IllegalArgumentException("Penghuni masih menempati kamar, lakukan check-out dulu di Data Kamar");
        }
        if (userManager().hapusPenghuni(id)) {
            pesan(req, "Penghuni " + id + " dihapus");
        } else {
            error(req, "Penghuni " + id + " tidak ditemukan");
        }
    }
}
