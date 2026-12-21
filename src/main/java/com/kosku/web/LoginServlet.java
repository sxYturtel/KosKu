package com.kosku.web;

import com.kosku.auth.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

// Pola dasar servlet: GET tampilkan halaman, POST proses form lalu redirect.
@WebServlet("/login")
public class LoginServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (userLogin(req) != null) {
            arahkan(req, resp, "/beranda");
            return;
        }
        tampilkan(req, resp, "Login", "login.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User user = userManager().autentikasi(teks(req, "username"), req.getParameter("password"));
        if (user == null) {
            req.setAttribute("errorLogin", "Username atau password salah");
            tampilkan(req, resp, "Login", "login.jsp");
            return;
        }
        simpanLogin(req, user);
        arahkan(req, resp, "/beranda");
    }
}
