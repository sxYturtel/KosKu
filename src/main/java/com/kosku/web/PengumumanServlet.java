package com.kosku.web;

import com.kosku.auth.Penghuni;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

// Fitur 5 (Bima): admin mengirim pengumuman, pengingat tagihan, dan notifikasi personal.
@WebServlet("/pengumuman")
public class PengumumanServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (wajibAdmin(req, resp) == null) {
            return;
        }
        req.setAttribute("penghuniAktif", userManager().getSemuaPenghuni().stream()
                .filter(Penghuni::isAktif).toList());
        req.setAttribute("jumlahTunggakan", tagihanManager().getTunggakan().size());
        tampilkan(req, resp, "Pengumuman", "pengumuman.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if (wajibAdmin(req, resp) == null) {
            return;
        }
        try {
            switch (teks(req, "aksi")) {
                case "broadcast" -> {
                    int n = notifikasiManager().broadcast(wajibIsi(req, "pesan", "Isi pengumuman"), userManager());
                    pesan(req, "Pengumuman terkirim ke " + n + " penghuni");
                }
                case "pengingat" -> {
                    int n = notifikasiManager().kirimPengingatTagihan(tagihanManager());
                    pesan(req, n == 0 ? "Tidak ada pengingat baru (tidak ada tunggakan, atau sudah dikirim hari ini)"
                            : n + " pengingat tagihan terkirim");
                }
                case "personal" -> {
                    Penghuni p = userManager().getSemuaPenghuni().stream()
                            .filter(x -> x.getIdUser().equals(teks(req, "idPenghuni"))).findFirst().orElse(null);
                    if (p == null) {
                        throw new IllegalArgumentException("Pilih penghuni");
                    }
                    notifikasiManager().kirimNotifikasi(p, wajibIsi(req, "pesan", "Isi pesan"));
                    pesan(req, "Notifikasi terkirim ke " + p.getNama());
                }
                default -> error(req, "Aksi tidak dikenal");
            }
        } catch (IllegalArgumentException e) {
            error(req, e.getMessage());
        } catch (IOException e) {
            error(req, "Gagal menyimpan notifikasi: " + e.getMessage());
        }
        arahkan(req, resp, "/pengumuman");
    }
}
