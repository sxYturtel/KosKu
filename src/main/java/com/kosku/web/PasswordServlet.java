package com.kosku.web;

import com.kosku.auth.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

// Fitur 1 (Fathul): ubah password, untuk admin dan penghuni.
@WebServlet("/password")
public class PasswordServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (wajibLogin(req, resp) == null) {
            return;
        }
        tampilkan(req, resp, "Ubah Password", "password.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        User user = wajibLogin(req, resp);
        if (user == null) {
            return;
        }
        String lama = req.getParameter("lama");
        String baru = req.getParameter("baru");
        String konfirmasi = req.getParameter("konfirmasi");
        if (baru == null || baru.length() < 6) {
            error(req, "Password baru minimal 6 karakter");
        } else if (baru.contains(",")) {
            error(req, "Password tidak boleh mengandung koma");
        } else if (!baru.equals(konfirmasi)) {
            error(req, "Konfirmasi password tidak sama");
        } else if (!userManager().ubahPassword(user, lama, baru)) {
            error(req, "Password lama salah");
        } else {
            pesan(req, "Password berhasil diubah");
        }
        arahkan(req, resp, "/password");
    }
}
