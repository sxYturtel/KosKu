package com.kosku.web;

import com.kosku.auth.Penghuni;
import com.kosku.auth.User;
import com.kosku.kamar.Kamar;
import com.kosku.tagihan.StatusTagihan;
import com.kosku.tagihan.Tagihan;
import com.kosku.tiket.StatusTiket;
import com.kosku.tiket.Tiket;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

// Beranda berisi ringkasan; isinya beda untuk admin dan penghuni.
@WebServlet("/beranda")
public class BerandaServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User user = wajibLogin(req, resp);
        if (user == null) {
            return;
        }
        if (user instanceof Penghuni p) {
            List<Tagihan> belumBayar = tagihanManager().getTagihanPenghuni(p.getIdUser()).stream()
                    .filter(t -> t.getStatus() == StatusTagihan.BELUM_BAYAR).toList();
            long tiketAktif = tiketManager().getTiketByPenghuni(p).stream()
                    .filter(t -> t.getStatus() == StatusTiket.DIAJUKAN || t.getStatus() == StatusTiket.DIPROSES)
                    .count();
            req.setAttribute("kamarSaya", kamarManager().cariKamarPenghuni(p.getIdUser()));
            req.setAttribute("jumlahBelumBayar", belumBayar.size());
            req.setAttribute("totalBelumBayar", belumBayar.stream().mapToDouble(Tagihan::hitungTotal).sum());
            req.setAttribute("tiketAktif", tiketAktif);
            req.setAttribute("notifBelumDibaca", notifikasiManager().getBelumDibaca(p));
        } else {
            List<Kamar> semuaKamar = kamarManager().getSemuaKamar();
            List<Tiket> tiketBaru = tiketManager().getTiketByStatus(StatusTiket.DIAJUKAN);
            req.setAttribute("totalKamar", semuaKamar.size());
            req.setAttribute("kamarTerisi", semuaKamar.stream().filter(Kamar::isTerisi).count());
            req.setAttribute("kamarKosong", kamarManager().cariKamarKosong().size());
            req.setAttribute("penghuniAktif", userManager().getSemuaPenghuni().stream()
                    .filter(Penghuni::isAktif).count());
            req.setAttribute("jumlahTunggakan", tagihanManager().getTunggakan().size());
            req.setAttribute("menungguVerifikasi", tagihanManager().getMenungguVerifikasi().size());
            req.setAttribute("tiketBaru", tiketBaru.size());
        }
        tampilkan(req, resp, "Beranda", "beranda.jsp");
    }
}
