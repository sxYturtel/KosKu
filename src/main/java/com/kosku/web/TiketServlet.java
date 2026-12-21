package com.kosku.web;

import com.kosku.auth.Admin;
import com.kosku.auth.Penghuni;
import com.kosku.auth.User;
import com.kosku.tiket.KomplainKerusakan;
import com.kosku.tiket.PermintaanLayanan;
import com.kosku.tiket.StatusTiket;
import com.kosku.tiket.Tiket;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Fitur 4 (Arvin): tiket komplain dan layanan.
 * Penghuni: buat tiket dan lihat riwayat. Admin: daftar tiket + filter status, proses, selesai, tolak.
 */
@WebServlet("/tiket")
public class TiketServlet extends BaseServlet {

    // daftar layanan yang bisa diminta beserta biayanya (rupiah)
    public static final Map<String, Double> HARGA_LAYANAN = new LinkedHashMap<>();
    static {
        HARGA_LAYANAN.put("Kebersihan Kamar", 25_000.0);
        HARGA_LAYANAN.put("Laundry", 30_000.0);
        HARGA_LAYANAN.put("Ganti Sprei", 15_000.0);
        HARGA_LAYANAN.put("Galon Air Minum", 20_000.0);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User user = wajibLogin(req, resp);
        if (user == null) {
            return;
        }
        if (user instanceof Penghuni p) {
            req.setAttribute("daftar", tiketManager().getTiketByPenghuni(p));
            req.setAttribute("hargaLayanan", HARGA_LAYANAN);
            req.setAttribute("besok", LocalDate.now().plusDays(1).toString());
            tampilkan(req, resp, "Tiket Saya", "tiket-penghuni.jsp");
            return;
        }
        String status = teks(req, "status");
        StatusTiket filter = status.isEmpty() ? null : StatusTiket.valueOf(status);
        req.setAttribute("daftar", tiketManager().getTiketByStatus(filter));
        req.setAttribute("semuaStatus", StatusTiket.values());
        req.setAttribute("filterStatus", status);
        tampilkan(req, resp, "Tiket", "tiket-admin.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        User user = wajibLogin(req, resp);
        if (user == null) {
            return;
        }
        try {
            String aksi = teks(req, "aksi");
            if (user instanceof Penghuni p && "buat".equals(aksi)) {
                buatTiket(req, p);
            } else if (user instanceof Admin admin) {
                kelolaTiket(req, admin, aksi);
            } else {
                error(req, "Aksi tidak dikenal");
            }
        } catch (IllegalArgumentException | IllegalStateException e) {
            error(req, e.getMessage());
        }
        arahkan(req, resp, "/tiket");
    }

    private void buatTiket(HttpServletRequest req, Penghuni p) {
        String deskripsi = wajibIsi(req, "deskripsi", "Deskripsi");
        String id = tiketManager().buatIdTiket();
        Tiket t;
        if ("LAYANAN".equals(teks(req, "jenis"))) {
            String layanan = teks(req, "jenisLayanan");
            Double biaya = HARGA_LAYANAN.get(layanan);
            if (biaya == null) {
                throw new IllegalArgumentException("Pilih jenis layanan");
            }
            LocalDate jadwal;
            try {
                jadwal = LocalDate.parse(wajibIsi(req, "jadwal", "Jadwal"));
            } catch (DateTimeParseException e) {
                throw new IllegalArgumentException("Format jadwal tidak valid");
            }
            if (jadwal.isBefore(LocalDate.now())) {
                throw new IllegalArgumentException("Jadwal tidak boleh di masa lalu");
            }
            t = new PermintaanLayanan(id, p, deskripsi, layanan, biaya, jadwal);
        } else {
            t = new KomplainKerusakan(id, p, deskripsi, wajibIsi(req, "lokasi", "Lokasi"),
                    (int) angka(req, "tingkat", "Tingkat kerusakan"));
        }
        tiketManager().buatTiket(t);
        pesan(req, "Tiket " + id + " (" + t.getJenis() + ") berhasil diajukan");
    }

    private void kelolaTiket(HttpServletRequest req, Admin admin, String aksi) {
        Tiket t = tiketManager().cariById(teks(req, "id"));
        if (t == null) {
            throw new IllegalArgumentException("Tiket tidak ditemukan");
        }
        switch (aksi) {
            // prosesTiket() polymorphism: aturan komplain dan layanan berbeda
            case "proses" -> pesan(req, tiketManager().prosesTiket(t.getIdTiket()));
            case "selesai" -> {
                admin.tutupTiket(t);
                tiketManager().simpan();
                pesan(req, "Tiket " + t.getIdTiket() + " selesai");
            }
            case "tolak" -> {
                if (tiketManager().ubahStatus(t.getIdTiket(), StatusTiket.DITOLAK)) {
                    pesan(req, "Tiket " + t.getIdTiket() + " ditolak");
                } else {
                    error(req, "Tiket " + t.getIdTiket() + " tidak bisa ditolak");
                }
            }
            default -> error(req, "Aksi tidak dikenal");
        }
    }
}
