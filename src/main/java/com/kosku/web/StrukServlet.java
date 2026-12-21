package com.kosku.web;

import com.kosku.auth.Penghuni;
import com.kosku.auth.User;
import com.kosku.tagihan.Pembayaran;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

// Struk pembayaran sebagai halaman web yang bisa dicetak (proposal bagian 1.2, cetakStruk()).
@WebServlet("/struk")
public class StrukServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User user = wajibLogin(req, resp);
        if (user == null) {
            return;
        }
        Pembayaran bayar = tagihanManager().cariPembayaran(teks(req, "id"));
        // penghuni hanya boleh melihat struk miliknya sendiri
        if (bayar == null || (user instanceof Penghuni p
                && !bayar.getTagihan().getIdPenghuni().equals(p.getIdUser()))) {
            error(req, "Struk tidak ditemukan");
            arahkan(req, resp, "/tagihan");
            return;
        }
        req.setAttribute("struk", bayar.cetakStruk());
        req.setAttribute("idPembayaran", bayar.getIdPembayaran());
        tampilkan(req, resp, "Struk " + bayar.getIdPembayaran(), "struk.jsp");
    }
}
