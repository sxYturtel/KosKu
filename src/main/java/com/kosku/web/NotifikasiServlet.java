package com.kosku.web;

import com.kosku.auth.Penghuni;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

// Fitur 5 (Bima): penghuni melihat notifikasi dan menandai sudah dibaca.
@WebServlet("/notifikasi")
public class NotifikasiServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Penghuni p = wajibPenghuni(req, resp);
        if (p == null) {
            return;
        }
        req.setAttribute("daftar", notifikasiManager().getNotifikasi(p));
        req.setAttribute("belumDibaca", notifikasiManager().getBelumDibaca(p));
        tampilkan(req, resp, "Notifikasi", "notifikasi.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Penghuni p = wajibPenghuni(req, resp);
        if (p == null) {
            return;
        }
        try {
            if ("semua".equals(teks(req, "aksi"))) {
                notifikasiManager().tandaiSemuaDibaca(p.getIdUser());
            } else {
                notifikasiManager().tandaiDibaca(teks(req, "id"), p.getIdUser());
            }
        } catch (IOException e) {
            error(req, "Gagal menyimpan: " + e.getMessage());
        }
        arahkan(req, resp, "/notifikasi");
    }
}
